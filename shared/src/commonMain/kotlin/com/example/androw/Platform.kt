package com.example.androw

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
