package com.example.androw.data.db

import androidx.room.TypeConverter
import com.example.androw.domain.model.AssetStatus
import com.example.androw.domain.model.PaperSize
import com.example.androw.domain.model.PrintJobStatus
import com.example.androw.domain.model.SessionAssetType
import com.example.androw.domain.model.SessionStatus
import com.example.androw.domain.model.SyncJobStatus
import com.example.androw.domain.model.UploadStatus

/**
 * Room cannot persist enums directly, so each enum column needs a converter.
 * Values are stored as their [Enum.name]; using the name (not ordinal) means a
 * future re-ordering of enum constants cannot silently shift stored values.
 */
class EnumConverters {

    @TypeConverter
    fun fromSessionStatus(value: SessionStatus?): String? = value?.name

    @TypeConverter
    fun toSessionStatus(value: String?): SessionStatus? = value?.let(SessionStatus::valueOf)

    @TypeConverter
    fun fromUploadStatus(value: UploadStatus?): String? = value?.name

    @TypeConverter
    fun toUploadStatus(value: String?): UploadStatus? = value?.let(UploadStatus::valueOf)

    @TypeConverter
    fun fromAssetStatus(value: AssetStatus?): String? = value?.name

    @TypeConverter
    fun toAssetStatus(value: String?): AssetStatus? = value?.let(AssetStatus::valueOf)

    @TypeConverter
    fun fromAssetType(value: SessionAssetType?): String? = value?.name

    @TypeConverter
    fun toAssetType(value: String?): SessionAssetType? = value?.let(SessionAssetType::valueOf)

    @TypeConverter
    fun fromPrintJobStatus(value: PrintJobStatus?): String? = value?.name

    @TypeConverter
    fun toPrintJobStatus(value: String?): PrintJobStatus? = value?.let(PrintJobStatus::valueOf)

    @TypeConverter
    fun fromPaperSize(value: PaperSize?): String? = value?.name

    @TypeConverter
    fun toPaperSize(value: String?): PaperSize? = value?.let(PaperSize::valueOf)

    @TypeConverter
    fun fromSyncJobStatus(value: SyncJobStatus?): String? = value?.name

    @TypeConverter
    fun toSyncJobStatus(value: String?): SyncJobStatus? = value?.let(SyncJobStatus::valueOf)
}
