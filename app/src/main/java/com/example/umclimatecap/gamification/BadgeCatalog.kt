package com.example.umclimatecap.gamification

object BadgeCatalog {
    val badges = listOf(
        Badge("first_steps", "First Steps", "bronze", "Complete 1 micro-learning lesson"),
        Badge("novice_recycler", "Novice Recycler", "bronze", "Score 60% or more on the Waste Management quiz"),
        Badge("quiz_whiz", "Quiz Whiz", "silver", "Score 80% or more on 5 different quizzes"),
        Badge("climate_scholar", "Climate Scholar", "gold", "Complete all learning modules"),
        Badge("flood_ready", "Flood Ready", "silver", "Complete the flash flood drill"),
        Badge("haze_ready", "Haze Ready", "silver", "Complete the haze safety drill"),
        Badge("prepared_citizen", "Prepared Citizen", "gold", "Complete all emergency drills"),
        Badge("curious_mind", "Curious Mind", "bronze", "Send 5 messages to the AI Tutor"),
        Badge("voice_of_campus", "Voice of the Campus", "bronze", "Complete 1 KAP survey"),
        Badge("streak_3", "On a Roll (3 days)", "bronze", "Log in 3 days in a row"),
        Badge("streak_7", "On a Roll (7 days)", "silver", "Log in 7 days in a row"),
        Badge("streak_30", "On a Roll (30 days)", "gold", "Log in 30 days in a row"),
        Badge("eco_ambassador", "Eco Ambassador", "gold", "Earn 6 or more other badges")
    )
}