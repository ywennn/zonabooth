package com.example.androw.domain.model

/**
 * Represents a frame template that can be applied to captured photos.
 */
data class Frame(
    val id: String,
    val name: String,
    val version: Int = 1,
    val width: Int,
    val height: Int,
    val dpi: Int,
    val backgroundPath: String? = null,
    val isActive: Boolean = true,
)

/**
 * A slot within a frame where a photo will be placed.
 */
data class FrameSlot(
    val id: String,
    val frameId: String,
    val index: Int,
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int,
    val rotation: Float = 0f,
    val scale: Float = 1f,
)
