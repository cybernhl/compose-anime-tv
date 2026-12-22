package com.seiko.tv.anime

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform