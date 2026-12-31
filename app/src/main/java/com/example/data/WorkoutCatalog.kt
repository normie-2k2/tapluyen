package com.example.data

object WorkoutCatalog {
    val builtInSeeds: List<WorkoutItem> = listOf(
        WorkoutItem(
            code = "seed_morning",
            title = "Khởi động sáng",
            category = WorkoutCategory.FULL_BODY,
            durationMinutes = 7,
            calories = 55,
            exercises = listOf(
                "Xoay vai",
                "Jumping Jacks",
                "Squat",
                "Chống đẩy",
                "Plank",
                "Giãn lưng"
            ),
            sets = 2,
            totalReps = 24,
            workSeconds = 40,
            restSeconds = 15,
            betweenWorkoutRestSeconds = 45,
            muscleGroups = listOf("Vai", "Chân", "Bụng"),
            builtIn = true,
            inPrivateLibrary = true,
            inTodayPlan = true
        ),
        WorkoutItem(
            code = "seed_hiit",
            title = "HIIT 12 phút",
            category = WorkoutCategory.CARDIO,
            durationMinutes = 12,
            calories = 145,
            exercises = listOf(
                "Nâng cao đùi",
                "Jump Squat",
                "Mountain Climbers",
                "Burpees",
                "Jumping Jacks",
                "Plank chạm vai"
            ),
            sets = 3,
            totalReps = 45,
            workSeconds = 45,
            restSeconds = 15,
            betweenWorkoutRestSeconds = 60,
            muscleGroups = listOf("Chân", "Bụng", "Vai"),
            builtIn = true,
            inPrivateLibrary = true,
            inTodayPlan = true
        ),
        WorkoutItem(
            code = "seed_core",
            title = "Cơ bụng 10 phút",
            category = WorkoutCategory.CORE,
            durationMinutes = 10,
            calories = 90,
            exercises = listOf(
                "Crunch",
                "Bicycle Crunch",
                "Leg Raise",
                "Russian Twist",
                "Side Plank",
                "Dead Bug"
            ),
            sets = 3,
            totalReps = 45,
            workSeconds = 45,
            restSeconds = 15,
            betweenWorkoutRestSeconds = 60,
            muscleGroups = listOf("Bụng"),
            builtIn = true,
            inPrivateLibrary = true,
            inTodayPlan = false
        ),
        WorkoutItem(
            code = "seed_strength",
            title = "Sức mạnh toàn thân",
            category = WorkoutCategory.FULL_BODY,
            durationMinutes = 15,
            calories = 135,
            exercises = listOf(
                "Push-up",
                "Lunge",
                "Glute Bridge",
                "Diamond Push-up",
                "Sumo Squat",
                "Superman",
                "Forearm Plank"
            ),
            sets = 3,
            totalReps = 36,
            workSeconds = 45,
            restSeconds = 20,
            betweenWorkoutRestSeconds = 60,
            muscleGroups = listOf("Ngực", "Chân", "Lưng", "Mông"),
            builtIn = true,
            inPrivateLibrary = false,
            inTodayPlan = false
        ),
        WorkoutItem(
            code = "seed_cardio_home",
            title = "Cardio tại nhà",
            category = WorkoutCategory.CARDIO,
            durationMinutes = 14,
            calories = 160,
            exercises = listOf(
                "Đi bộ nhanh",
                "Butt Kicks",
                "Side Steps",
                "Shadow Boxing",
                "Jump Rope",
                "Thả lỏng"
            ),
            sets = 3,
            totalReps = 45,
            workSeconds = 45,
            restSeconds = 15,
            betweenWorkoutRestSeconds = 60,
            muscleGroups = listOf("Chân", "Tay"),
            builtIn = true,
            inPrivateLibrary = false,
            inTodayPlan = false
        ),
        WorkoutItem(
            code = "seed_upper",
            title = "Thân trên nhanh",
            category = WorkoutCategory.FULL_BODY,
            durationMinutes = 10,
            calories = 85,
            exercises = listOf(
                "Arm Circles",
                "Wide Push-up",
                "Tricep Dips",
                "Shoulder Tap",
                "Pike Push-up"
            ),
            sets = 3,
            totalReps = 36,
            workSeconds = 40,
            restSeconds = 20,
            betweenWorkoutRestSeconds = 60,
            muscleGroups = listOf("Ngực", "Vai", "Tay"),
            builtIn = true,
            inPrivateLibrary = false,
            inTodayPlan = false
        ),
        WorkoutItem(
            code = "seed_lower",
            title = "Chân & mông",
            category = WorkoutCategory.FULL_BODY,
            durationMinutes = 12,
            calories = 110,
            exercises = listOf(
                "Bodyweight Squat",
                "Reverse Lunge",
                "Glute Bridge",
                "Calf Raise",
                "Wall Sit"
            ),
            sets = 4,
            totalReps = 48,
            workSeconds = 45,
            restSeconds = 20,
            betweenWorkoutRestSeconds = 60,
            muscleGroups = listOf("Chân", "Mông"),
            builtIn = true,
            inPrivateLibrary = false,
            inTodayPlan = false
        ),
        WorkoutItem(
            code = "seed_stretch",
            title = "Giãn cơ tối",
            category = WorkoutCategory.STRETCH,
            durationMinutes = 8,
            calories = 35,
            exercises = listOf(
                "Giãn cổ vai",
                "Cat - Cow",
                "Child's Pose",
                "Giãn gân kheo",
                "Vặn mình"
            ),
            sets = 2,
            totalReps = 20,
            workSeconds = 50,
            restSeconds = 10,
            betweenWorkoutRestSeconds = 30,
            muscleGroups = listOf("Lưng", "Vai", "Chân"),
            builtIn = true,
            inPrivateLibrary = true,
            inTodayPlan = false
        )
    )
}
