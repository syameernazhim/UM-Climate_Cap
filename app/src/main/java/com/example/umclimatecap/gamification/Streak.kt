package com.example.umclimatecap.gamification

data class Streak(
    val current: Int = 0,
    val longest: Int = 0,
    val lastDay: Long? = null
)

fun recordActivity(streak: Streak, today: Long): Streak {
    val last = streak.lastDay
    if (last == today) return streak
    val newCurrent = if (last == today - 1) streak.current + 1 else 1
    return Streak(newCurrent, maxOf(streak.longest, newCurrent), today)
}

//  Malaysia timezone (UTC+8)
fun todayInMalaysia(): Long {
    val offsetMillis = 8 * 60 * 60 * 1000L
    return (System.currentTimeMillis() + offsetMillis) / (24 * 60 * 60 * 1000L)
}