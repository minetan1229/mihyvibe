package com.minetan1229.mihyvibe.domain

object TimerFormatter {
    fun formatMinutesSeconds(totalSeconds: Long): String {
        val safeSeconds = totalSeconds.coerceAtLeast(0L)
        val minutes = safeSeconds / 60L
        val seconds = safeSeconds % 60L
        val paddedSeconds = if (seconds < 10L) "0$seconds" else "$seconds"
        return "$minutes:$paddedSeconds"
    }
}
