package io.github.parkjiminnnn.actionfit_test

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
