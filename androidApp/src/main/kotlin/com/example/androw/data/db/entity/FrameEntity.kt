package com.example.androw.data.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted frame template (SRS FR-047, FR-048).
 *
 * `version` is stored on the session too, so editing a frame later never changes
 * the result of a session that already used an older version.
 */
@Entity(tableName = "frames")
data class FrameEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "version")
    val version: Int,
    @ColumnInfo(name = "width")
    val width: Int,
    @ColumnInfo(name = "height")
    val height: Int,
    @ColumnInfo(name = "dpi")
    val dpi: Int,
    @ColumnInfo(name = "background_path")
    val backgroundPath: String?,
    @ColumnInfo(name = "is_active")
    val isActive: Boolean,
)

/**
 * One photo slot inside a frame: where a captured photo is drawn.
 */
@Entity(
    tableName = "frame_slots",
    primaryKeys = ["id"],
)
data class FrameSlotEntity(
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "frame_id")
    val frameId: String,
    @ColumnInfo(name = "slot_index")
    val index: Int,
    @ColumnInfo(name = "x")
    val x: Int,
    @ColumnInfo(name = "y")
    val y: Int,
    @ColumnInfo(name = "width")
    val width: Int,
    @ColumnInfo(name = "height")
    val height: Int,
    @ColumnInfo(name = "rotation")
    val rotation: Float,
    @ColumnInfo(name = "scale")
    val scale: Float,
)
