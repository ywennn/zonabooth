package com.example.androw.di

import android.content.Context
import androidx.room.Room
import com.example.androw.data.db.AppDatabase
import com.example.androw.data.file.SessionStorage
import com.example.androw.data.image.BitmapPhotoCompositor
import com.example.androw.data.remote.SupabaseRemoteSyncDataSource
import com.example.androw.data.repository.FrameRepositoryImpl
import com.example.androw.data.repository.PrintJobRepositoryImpl
import com.example.androw.data.repository.SessionRepositoryImpl
import com.example.androw.data.repository.SyncQueueImpl
import com.example.androw.data.store.SettingsRepositoryImpl
import com.example.androw.domain.hardware.CameraController
import com.example.androw.domain.hardware.FakeCameraController
import com.example.androw.domain.hardware.FakePrinterController
import com.example.androw.domain.hardware.PrinterController
import com.example.androw.domain.render.PhotoCompositor
import com.example.androw.domain.repository.FrameRepository
import com.example.androw.domain.repository.PrintJobRepository
import com.example.androw.domain.repository.RemoteSyncDataSource
import com.example.androw.domain.repository.SessionRepository
import com.example.androw.domain.repository.SettingsRepository
import com.example.androw.domain.repository.SyncQueue
import com.example.androw.domain.session.SessionManager
import com.example.androw.domain.usecase.CaptureShotsUseCase
import com.example.androw.domain.usecase.CreateSessionUseCase
import com.example.androw.domain.usecase.DrainPrintQueueUseCase
import com.example.androw.domain.usecase.DrainSyncQueueUseCase
import com.example.androw.domain.usecase.EnqueueUploadUseCase
import com.example.androw.domain.usecase.LoadActiveFrameUseCase
import com.example.androw.domain.usecase.PrintAssetUseCase
import com.example.androw.domain.usecase.RecordCapturedPhotoUseCase
import com.example.androw.domain.usecase.RenderSessionUseCase
import com.example.androw.domain.usecase.TestPrintUseCase
import com.example.androw.domain.usecase.AuthenticateOperatorUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Hand-rolled dependency container (service locator).
 *
 * Chosen over Hilt on purpose: this project is a two-module KMP build where the
 * data layer sits in `:androidApp`. Adding kapt/KSP-based DI would introduce a
 * second annotation processor and extra Gradle configuration risk on a low-RAM
 * build machine, for no benefit at this size. Everything here is a plain lazy
 * singleton; swapping in Hilt later only touches this file and the call sites.
 *
 * All dependencies are created lazily so app start-up does not open the database
 * until something actually needs it.
 */
object AppContainer {

    private lateinit var appContext: Context

    /** Must be called once from Application.onCreate(). */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val database: AppDatabase by lazy {
        Room.databaseBuilder(appContext, AppDatabase::class.java, AppDatabase.NAME)
            // Explicit additive migrations: queued uploads must survive an app
            // update (SRS FR-263). Never add fallbackToDestructiveMigration here.
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    val sessionRepository: SessionRepository by lazy {
        SessionRepositoryImpl(database.sessionDao())
    }

    val printJobRepository: PrintJobRepository by lazy {
        PrintJobRepositoryImpl(database.printJobDao())
    }

    val syncQueue: SyncQueue by lazy {
        SyncQueueImpl(database.syncJobDao())
    }

    val frameRepository: FrameRepository by lazy {
        FrameRepositoryImpl(database.frameDao())
    }

    /** Bitmap/Canvas compositor; the domain depends only on the interface. */
    val compositor: PhotoCompositor by lazy {
        BitmapPhotoCompositor()
    }

    val renderSessionUseCase: RenderSessionUseCase by lazy {
        RenderSessionUseCase(compositor, sessionRepository, sessionManager)
    }

    val loadActiveFrameUseCase: LoadActiveFrameUseCase by lazy {
        LoadActiveFrameUseCase(frameRepository)
    }

    val authenticateOperatorUseCase: AuthenticateOperatorUseCase by lazy {
        AuthenticateOperatorUseCase(settingsRepository)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(appContext)
    }

    val sessionStorage: SessionStorage by lazy {
        SessionStorage(appContext)
    }

    val sessionManager: SessionManager by lazy {
        SessionManager(sessionRepository)
    }

    /**
     * Active camera adapter. For the presentation milestone this is the Fake:
     * the real CameraX / DSLR adapters are not yet wired (ARCHITECTURE_SESSION
     * §12 step 5), and a real DSLR integration is blocked pending model
     * verification (AGENTS.md). Selection by DeviceConfig arrives with the
     * camera integration step.
     */
    val cameraController: CameraController by lazy {
        FakeCameraController()
    }

    /**
     * Active printer adapter. Fake until a printer model is verified on real
     * hardware: AGENTS.md forbids claiming a real integration works without a
     * physical print test, and the SRS addendum has not fixed the model yet
     * (ARCHITECTURE_SESSION §11.2/§11.3). Swapping the implementation is a
     * one-line change here because the domain depends only on the interface.
     */
    val printerController: PrinterController by lazy {
        FakePrinterController()
    }

    val printAssetUseCase: PrintAssetUseCase by lazy {
        PrintAssetUseCase(printerController, printJobRepository)
    }

    /**
     * Processes the persisted print queue (FR-033/FR-034). Separate from
     * [printAssetUseCase], which only creates a job from an operator action.
     */
    val drainPrintQueueUseCase: DrainPrintQueueUseCase by lazy {
        DrainPrintQueueUseCase(printerController, printJobRepository, sessionRepository)
    }

    /** Operator diagnostic print (FR-031); never queued as a visitor job. */
    val testPrintUseCase: TestPrintUseCase by lazy {
        TestPrintUseCase(printerController)
    }

    val enqueueUploadUseCase: EnqueueUploadUseCase by lazy {
        EnqueueUploadUseCase(syncQueue, sessionRepository)
    }

    /**
     * Remote backend adapter (Supabase, Tahap 8). Keys come from local.properties
     * via BuildConfig and are empty when not configured, in which case every call
     * fails cleanly and the outbox keeps its jobs as PENDING — the booth stays
     * fully usable offline (SRS §5.2, §5.3).
     */
    val remoteSyncDataSource: RemoteSyncDataSource by lazy {
        SupabaseRemoteSyncDataSource()
    }

    val drainSyncQueueUseCase: DrainSyncQueueUseCase by lazy {
        DrainSyncQueueUseCase(syncQueue, sessionRepository, remoteSyncDataSource)
    }

    val createSessionUseCase: CreateSessionUseCase by lazy {
        CreateSessionUseCase(sessionManager, sessionRepository)
    }

    val captureShotsUseCase: CaptureShotsUseCase by lazy {
        CaptureShotsUseCase(cameraController)
    }

    val recordCapturedPhotoUseCase: RecordCapturedPhotoUseCase by lazy {
        RecordCapturedPhotoUseCase(sessionRepository)
    }

    /**
     * Application-scoped CoroutineScope used by UI-layer components (e.g. the
     * photobooth ViewModel) that need to launch long-running work. Kept here so
     * the ViewModel stays constructor-injected and therefore testable with a
     * TestScope. Uses SupervisorJob so one failed task does not cancel siblings.
     */
    val appScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
}
