package com.example.androw.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.androw.data.db.entity.FrameEntity
import com.example.androw.data.db.entity.FrameSlotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FrameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFrame(frame: FrameEntity)

    @Query("SELECT * FROM frames WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FrameEntity?

    /** Visitors may pick only the single active frame (SRS FR-090). */
    @Query("SELECT * FROM frames WHERE is_active = 1 LIMIT 1")
    suspend fun activeFrame(): FrameEntity?

    @Query("SELECT * FROM frames WHERE is_active = 1 LIMIT 1")
    fun observeActive(): Flow<FrameEntity?>

    @Query("SELECT * FROM frames ORDER BY name ASC")
    fun observeAll(): Flow<List<FrameEntity>>

    /** Activates one frame and deactivates every other frame atomically. */
    @Query("UPDATE frames SET is_active = 0")
    suspend fun deactivateAll()

    @Query("UPDATE frames SET is_active = 1 WHERE id = :id")
    suspend fun activate(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSlot(slot: FrameSlotEntity)

    @Query("SELECT * FROM frame_slots WHERE frame_id = :frameId ORDER BY slot_index ASC")
    suspend fun slotsFor(frameId: String): List<FrameSlotEntity>

    @Query("DELETE FROM frame_slots WHERE frame_id = :frameId")
    suspend fun deleteSlots(frameId: String)

    @Query("DELETE FROM frames WHERE id = :id")
    suspend fun deleteById(id: String)
}
