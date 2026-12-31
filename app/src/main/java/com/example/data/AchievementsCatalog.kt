package com.example.data

object AchievementsCatalog {
    val all: List<AchievementDef> = listOf(
        // Flight & Points (16)
        AchievementDef("runs_5", "First Crash", "Complete 5 cavern flights.", AchievementCategory.FLIGHT, rewardBlood = 1, rewardXp = 5, tier = BadgeTier.BRONZE),
        AchievementDef("first_flight", "First Flap", "Complete 15 cavern flights.", AchievementCategory.FLIGHT, rewardCoins = 10, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("runs_30", "Frequent Flyer", "Complete 30 cavern flights.", AchievementCategory.FLIGHT, rewardCoins = 10, rewardXp = 15, tier = BadgeTier.BRONZE),
        AchievementDef("runs_10", "Night Regular", "Complete 60 cavern flights.", AchievementCategory.FLIGHT, rewardCoins = 15, rewardXp = 25, tier = BadgeTier.BRONZE),
        AchievementDef("runs_25", "Storm Veteran", "Complete 150 cavern flights.", AchievementCategory.FLIGHT, rewardBoost = BoostType.SHIELD, rewardXp = 45, tier = BadgeTier.SILVER),
        AchievementDef("runs_100", "Cavern Phantom", "Complete 350 cavern flights.", AchievementCategory.FLIGHT, rewardCoins = 60, rewardXp = 75, tier = BadgeTier.GOLD),
        AchievementDef("runs_200", "Eternal Flier", "Complete 700 cavern flights.", AchievementCategory.FLIGHT, rewardBlood = 45, rewardXp = 110, tier = BadgeTier.CRYSTAL),
        AchievementDef("runs_1000", "Undying Bat", "Complete 1,200 cavern flights.", AchievementCategory.FLIGHT, rewardCoins = 100, rewardXp = 145, tier = BadgeTier.CRYSTAL),
        AchievementDef("score_150", "Cave Scout", "Score 750 points in a single run.", AchievementCategory.FLIGHT, rewardBlood = 1, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("score_500", "Deep Echo", "Score 2,200 points in a single run.", AchievementCategory.FLIGHT, rewardCoins = 20, rewardXp = 25, tier = BadgeTier.BRONZE),
        AchievementDef("score_1000", "Midnight Ace", "Score 4,500 points in a single run.", AchievementCategory.FLIGHT, rewardBlood = 12, rewardXp = 45, tier = BadgeTier.SILVER),
        AchievementDef("score_2000", "Lunar Legend", "Score 9,000 points in a single run.", AchievementCategory.FLIGHT, rewardBoost = BoostType.DOUBLE_X2, rewardXp = 70, tier = BadgeTier.GOLD),
        AchievementDef("score_8000", "Abyss Monarch", "Score 15,000 points in a single run.", AchievementCategory.FLIGHT, rewardCoins = 75, rewardXp = 95, tier = BadgeTier.GOLD),
        AchievementDef("score_12000", "Immortal Wing", "Score 25,000 points in a single run.", AchievementCategory.FLIGHT, rewardBlood = 50, rewardXp = 120, tier = BadgeTier.CRYSTAL),
        AchievementDef("score_35000", "Night Sovereign", "Score 35,000 points in a single run.", AchievementCategory.FLIGHT, rewardCoins = 100, rewardXp = 135, tier = BadgeTier.CRYSTAL),
        AchievementDef("score_50000", "Mythic Echo", "Score 50,000 points in a single run.", AchievementCategory.FLIGHT, rewardBoost = BoostType.DOUBLE_X2, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Game Over & Resilience (12)
        AchievementDef("go_1", "Lights Out", "Reach Game Over 1 time.", AchievementCategory.GAME_OVER, rewardBlood = 1, rewardXp = 5, tier = BadgeTier.BRONZE),
        AchievementDef("go_10", "Tough Fall", "Reach Game Over 10 times.", AchievementCategory.GAME_OVER, rewardCoins = 10, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("go_25", "Stalactite Kiss", "Reach Game Over 25 times.", AchievementCategory.GAME_OVER, rewardCoins = 15, rewardXp = 15, tier = BadgeTier.BRONZE),
        AchievementDef("go_50", "Rise Again", "Reach Game Over 50 times.", AchievementCategory.GAME_OVER, rewardBlood = 5, rewardXp = 25, tier = BadgeTier.SILVER),
        AchievementDef("go_100", "Hundred Falls", "Reach Game Over 100 times.", AchievementCategory.GAME_OVER, rewardCoins = 30, rewardXp = 35, tier = BadgeTier.SILVER),
        AchievementDef("go_200", "Never Quit", "Reach Game Over 200 times.", AchievementCategory.GAME_OVER, rewardBoost = BoostType.HEART, rewardXp = 55, tier = BadgeTier.GOLD),
        AchievementDef("go_300", "Iron Wings", "Reach Game Over 300 times.", AchievementCategory.GAME_OVER, rewardCoins = 50, rewardXp = 70, tier = BadgeTier.GOLD),
        AchievementDef("go_450", "Nine Lives+", "Reach Game Over 450 times.", AchievementCategory.GAME_OVER, rewardBlood = 25, rewardXp = 85, tier = BadgeTier.GOLD),
        AchievementDef("go_600", "Stubborn Soul", "Reach Game Over 600 times.", AchievementCategory.GAME_OVER, rewardBoost = BoostType.SHIELD, rewardXp = 100, tier = BadgeTier.GOLD),
        AchievementDef("go_800", "Relentless", "Reach Game Over 800 times.", AchievementCategory.GAME_OVER, rewardCoins = 80, rewardXp = 115, tier = BadgeTier.CRYSTAL),
        AchievementDef("go_1000", "Phoenix Bat", "Reach Game Over 1,000 times.", AchievementCategory.GAME_OVER, rewardBlood = 40, rewardXp = 130, tier = BadgeTier.CRYSTAL),
        AchievementDef("go_1500", "Endless Retry", "Reach Game Over 1,500 times.", AchievementCategory.GAME_OVER, rewardCoins = 100, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Blood Hunter (13)
        AchievementDef("blood_run_5", "First Taste", "Collect 25 Blood drops in one run.", AchievementCategory.BLOOD, rewardBlood = 2, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("blood_run_15", "Crimson Trail", "Collect 55 Blood drops in one run.", AchievementCategory.BLOOD, rewardCoins = 20, rewardXp = 25, tier = BadgeTier.BRONZE),
        AchievementDef("blood_run_30", "Vampire Feast", "Collect 100 Blood drops in one run.", AchievementCategory.BLOOD, rewardBoost = BoostType.HEART, rewardXp = 50, tier = BadgeTier.SILVER),
        AchievementDef("blood_run_100", "Sanguine Frenzy", "Collect 150 Blood drops in one run.", AchievementCategory.BLOOD, rewardBlood = 25, rewardXp = 90, tier = BadgeTier.GOLD),
        AchievementDef("blood_run_220", "Blood Storm", "Collect 220 Blood drops in one run.", AchievementCategory.BLOOD, rewardCoins = 90, rewardXp = 140, tier = BadgeTier.CRYSTAL),
        AchievementDef("blood_total_100", "Fresh Vial", "Gather 120 total Blood.", AchievementCategory.BLOOD, rewardCoins = 10, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("blood_total_50", "Blood Keeper", "Gather 500 total Blood.", AchievementCategory.BLOOD, rewardBlood = 5, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("blood_total_1000s", "Night Goblet", "Gather 1,000 total Blood.", AchievementCategory.BLOOD, rewardBlood = 12, rewardXp = 35, tier = BadgeTier.SILVER),
        AchievementDef("blood_total_250", "Crimson Vault", "Gather 2,000 total Blood.", AchievementCategory.BLOOD, rewardCoins = 35, rewardXp = 50, tier = BadgeTier.SILVER),
        AchievementDef("blood_total_1000", "Blood Sovereign", "Gather 6,500 total Blood.", AchievementCategory.BLOOD, rewardBlood = 35, rewardXp = 80, tier = BadgeTier.GOLD),
        AchievementDef("blood_total_10k", "Eternal Chalice", "Gather 10,000 total Blood.", AchievementCategory.BLOOD, rewardBoost = BoostType.MAGNET, rewardXp = 105, tier = BadgeTier.GOLD),
        AchievementDef("blood_total_6000", "Crimson Emperor", "Gather 15,000 total Blood.", AchievementCategory.BLOOD, rewardCoins = 85, rewardXp = 125, tier = BadgeTier.CRYSTAL),
        AchievementDef("blood_total_25k", "Red Dynasty", "Gather 25,000 total Blood.", AchievementCategory.BLOOD, rewardBlood = 50, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Bat Friends (11)
        AchievementDef("friend_1", "Not Alone", "Rescue 12 total Bat Friends.", AchievementCategory.FRIENDS, rewardBlood = 3, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("friend_total_30s", "Scout Trio", "Rescue 30 total Bat Friends.", AchievementCategory.FRIENDS, rewardCoins = 15, rewardXp = 15, tier = BadgeTier.BRONZE),
        AchievementDef("friend_run_3", "Mini Flock", "Rescue 12 Bat Friends in one run.", AchievementCategory.FRIENDS, rewardBoost = BoostType.MAGNET, rewardXp = 35, tier = BadgeTier.SILVER),
        AchievementDef("friend_run_10", "Swarm Captain", "Rescue 20 Bat Friends in one run.", AchievementCategory.FRIENDS, rewardCoins = 55, rewardXp = 75, tier = BadgeTier.GOLD),
        AchievementDef("friend_run_28", "Wing Tempest", "Rescue 28 Bat Friends in one run.", AchievementCategory.FRIENDS, rewardBlood = 35, rewardXp = 130, tier = BadgeTier.CRYSTAL),
        AchievementDef("friend_total_5", "Winged Crew", "Rescue 50 total Bat Friends.", AchievementCategory.FRIENDS, rewardBlood = 8, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("friend_total_15", "Colony Leader", "Rescue 120 total Bat Friends.", AchievementCategory.FRIENDS, rewardCoins = 40, rewardXp = 40, tier = BadgeTier.SILVER),
        AchievementDef("friend_total_30", "Bat Guardian", "Rescue 260 total Bat Friends.", AchievementCategory.FRIENDS, rewardBlood = 22, rewardXp = 70, tier = BadgeTier.GOLD),
        AchievementDef("friend_total_300", "Lord of the Colony", "Rescue 550 total Bat Friends.", AchievementCategory.FRIENDS, rewardBoost = BoostType.DOUBLE_X2, rewardXp = 95, tier = BadgeTier.GOLD),
        AchievementDef("friend_total_900", "Swarm Monarch", "Rescue 900 total Bat Friends.", AchievementCategory.FRIENDS, rewardCoins = 90, rewardXp = 125, tier = BadgeTier.CRYSTAL),
        AchievementDef("friend_total_1500", "Eternal Flock", "Rescue 1,500 total Bat Friends.", AchievementCategory.FRIENDS, rewardBlood = 50, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Upside Down (10)
        AchievementDef("invert_1", "Turn the Tide", "Cross 15 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardBlood = 3, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("invert_total_40", "Flipper", "Cross 40 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardCoins = 15, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("invert_run_3", "Gravity Rebel", "Survive 14 gravity flips in one run.", AchievementCategory.UPSIDE_DOWN, rewardCoins = 25, rewardXp = 35, tier = BadgeTier.SILVER),
        AchievementDef("invert_run_12", "Ceiling Acrobat", "Survive 24 gravity flips in one run.", AchievementCategory.UPSIDE_DOWN, rewardBoost = BoostType.SHIELD, rewardXp = 75, tier = BadgeTier.GOLD),
        AchievementDef("invert_run_36", "Void Spinner", "Survive 36 gravity flips in one run.", AchievementCategory.UPSIDE_DOWN, rewardBlood = 40, rewardXp = 135, tier = BadgeTier.CRYSTAL),
        AchievementDef("invert_total_10", "Ceiling Walker", "Cross 85 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardBlood = 12, rewardXp = 35, tier = BadgeTier.SILVER),
        AchievementDef("invert_total_120", "Inverted Mind", "Cross 120 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardBoost = BoostType.HEART, rewardXp = 50, tier = BadgeTier.SILVER),
        AchievementDef("invert_total_25", "Upside Down Master", "Cross 200 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardCoins = 65, rewardXp = 80, tier = BadgeTier.GOLD),
        AchievementDef("invert_total_150", "Mirror Realm Sage", "Cross 420 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardBlood = 45, rewardXp = 115, tier = BadgeTier.CRYSTAL),
        AchievementDef("invert_total_750", "Gravity Breaker", "Cross 750 Upside Down portals total.", AchievementCategory.UPSIDE_DOWN, rewardCoins = 100, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Storm & Dragon (12)
        AchievementDef("combo_5", "Smooth Glide", "Reach an 18x Blood combo streak.", AchievementCategory.STORM, rewardBlood = 4, rewardXp = 15, tier = BadgeTier.BRONZE),
        AchievementDef("combo_25", "Echo Streak", "Reach a 25x Blood combo streak.", AchievementCategory.STORM, rewardCoins = 30, rewardXp = 30, tier = BadgeTier.SILVER),
        AchievementDef("combo_10", "Unstoppable Wing", "Reach a 32x Blood combo streak.", AchievementCategory.STORM, rewardBoost = BoostType.MAGNET, rewardXp = 45, tier = BadgeTier.SILVER),
        AchievementDef("combo_30", "Phantom Rhythm", "Reach a 50x Blood combo streak.", AchievementCategory.STORM, rewardCoins = 60, rewardXp = 80, tier = BadgeTier.GOLD),
        AchievementDef("combo_60", "Crimson Pulse", "Reach a 60x Blood combo streak.", AchievementCategory.STORM, rewardCoins = 70, rewardXp = 105, tier = BadgeTier.GOLD),
        AchievementDef("combo_75", "Flawless Vein", "Reach a 75x Blood combo streak.", AchievementCategory.STORM, rewardBlood = 50, rewardXp = 145, tier = BadgeTier.CRYSTAL),
        AchievementDef("dragon_total_5s", "Smoke Runner", "Survive 5 Cave Dragon encounters.", AchievementCategory.STORM, rewardCoins = 10, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("dragon_1", "Dragon Dodger", "Survive 15 Cave Dragon encounters.", AchievementCategory.STORM, rewardBlood = 8, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("dragon_total_5", "Wyrm Taunter", "Survive 45 Cave Dragon encounters.", AchievementCategory.STORM, rewardBoost = BoostType.HEART, rewardXp = 40, tier = BadgeTier.SILVER),
        AchievementDef("dragon_total_40", "Dragon Nemesis", "Survive 110 Cave Dragon encounters.", AchievementCategory.STORM, rewardBlood = 35, rewardXp = 85, tier = BadgeTier.GOLD),
        AchievementDef("dragon_total_200", "Wyrm Slayer", "Survive 200 Cave Dragon encounters.", AchievementCategory.STORM, rewardCoins = 85, rewardXp = 120, tier = BadgeTier.CRYSTAL),
        AchievementDef("dragon_total_350", "Drake Legend", "Survive 350 Cave Dragon encounters.", AchievementCategory.STORM, rewardBlood = 50, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Distance (8)
        AchievementDef("distance_5k", "Cave Trek", "Fly 5,000 meters through the abyss.", AchievementCategory.ARENA, rewardCoins = 10, rewardXp = 10, tier = BadgeTier.BRONZE),
        AchievementDef("distance_15k", "Deep Tunnel", "Fly 15,000 meters through the abyss.", AchievementCategory.ARENA, rewardCoins = 15, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("distance_5000", "Endless Night", "Fly 30,000 meters through the abyss.", AchievementCategory.ARENA, rewardCoins = 35, rewardXp = 40, tier = BadgeTier.SILVER),
        AchievementDef("distance_60k", "Hollow Wanderer", "Fly 60,000 meters through the abyss.", AchievementCategory.ARENA, rewardBoost = BoostType.SHIELD, rewardXp = 65, tier = BadgeTier.GOLD),
        AchievementDef("distance_15000", "Eternal Echo", "Fly 90,000 meters through the abyss.", AchievementCategory.ARENA, rewardBlood = 30, rewardXp = 85, tier = BadgeTier.GOLD),
        AchievementDef("distance_140k", "Abyss Runner", "Fly 140,000 meters through the abyss.", AchievementCategory.ARENA, rewardCoins = 75, rewardXp = 105, tier = BadgeTier.GOLD),
        AchievementDef("distance_80000", "Infinite Abyss", "Fly 220,000 meters through the abyss.", AchievementCategory.ARENA, rewardCoins = 95, rewardXp = 130, tier = BadgeTier.CRYSTAL),
        AchievementDef("distance_400k", "Starless Voyager", "Fly 400,000 meters through the abyss.", AchievementCategory.ARENA, rewardBlood = 50, rewardXp = 150, tier = BadgeTier.CRYSTAL),

        // Skins & Wardrobe (18)
        AchievementDef("skin_crimson", "Crimson Coat", "Unlock the Blood Fang bat skin.", AchievementCategory.SKINS, rewardBlood = 5, rewardXp = 15, tier = BadgeTier.BRONZE),
        AchievementDef("skin_moonglow", "Mist Walker", "Unlock the Mist Cyan bat skin.", AchievementCategory.SKINS, rewardCoins = 15, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("skin_violet", "Shroom Glow", "Unlock the Shroom Glow bat skin.", AchievementCategory.SKINS, rewardBoost = BoostType.MAGNET, rewardXp = 25, tier = BadgeTier.BRONZE),
        AchievementDef("skin_storm", "Stormborn", "Unlock the Gold Ember bat skin.", AchievementCategory.SKINS, rewardCoins = 25, rewardXp = 40, tier = BadgeTier.SILVER),
        AchievementDef("skin_frost", "Frost Phantom", "Unlock the Ice Phantom bat skin.", AchievementCategory.SKINS, rewardBlood = 10, rewardXp = 45, tier = BadgeTier.SILVER),
        AchievementDef("skin_moss", "Jade Keeper", "Unlock the Cave Jade bat skin.", AchievementCategory.SKINS, rewardBoost = BoostType.HEART, rewardXp = 50, tier = BadgeTier.SILVER),
        AchievementDef("skin_eclipse", "Eclipse Bearer", "Unlock the Eclipse Ink bat skin.", AchievementCategory.SKINS, rewardBoost = BoostType.SHIELD, rewardXp = 70, tier = BadgeTier.GOLD),
        AchievementDef("skin_scarlet", "Crimson Dusk", "Unlock the Crimson Dusk bat skin.", AchievementCategory.SKINS, rewardCoins = 40, rewardXp = 80, tier = BadgeTier.GOLD),
        AchievementDef("skin_silver", "Arctic Mist", "Unlock the Arctic Mist bat skin.", AchievementCategory.SKINS, rewardBlood = 20, rewardXp = 85, tier = BadgeTier.GOLD),
        AchievementDef("skin_thunder", "Storm Bolt", "Unlock the Storm Bolt bat skin.", AchievementCategory.SKINS, rewardCoins = 55, rewardXp = 95, tier = BadgeTier.GOLD),
        AchievementDef("skin_toxic", "Venom Wing", "Unlock the Venom Wing bat skin.", AchievementCategory.SKINS, rewardBlood = 30, rewardXp = 115, tier = BadgeTier.CRYSTAL),
        AchievementDef("skin_amethyst", "Royal Astral", "Unlock the Royal Astral bat skin.", AchievementCategory.SKINS, rewardCoins = 75, rewardXp = 130, tier = BadgeTier.CRYSTAL),
        AchievementDef("skin_solar", "Solar Ascendant", "Unlock the Solar Drake bat skin.", AchievementCategory.SKINS, rewardBlood = 50, rewardXp = 150, tier = BadgeTier.CRYSTAL),
        AchievementDef("skins_owned_3", "Wing Collector", "Unlock 3 bat skins.", AchievementCategory.SKINS, rewardCoins = 15, rewardXp = 20, tier = BadgeTier.BRONZE),
        AchievementDef("skins_owned_5", "Cave Tailor", "Unlock 5 bat skins.", AchievementCategory.SKINS, rewardCoins = 30, rewardXp = 45, tier = BadgeTier.SILVER),
        AchievementDef("skins_owned_8", "Shadow Closet", "Unlock 8 bat skins.", AchievementCategory.SKINS, rewardCoins = 60, rewardXp = 85, tier = BadgeTier.GOLD),
        AchievementDef("skins_owned_11", "Style Sovereign", "Unlock 11 bat skins.", AchievementCategory.SKINS, rewardCoins = 80, rewardXp = 120, tier = BadgeTier.CRYSTAL),
        AchievementDef("skins_owned_14", "Complete Vault", "Unlock all 14 bat skins.", AchievementCategory.SKINS, rewardCoins = 100, rewardXp = 150, tier = BadgeTier.CRYSTAL),
    )

    val byId: Map<String, AchievementDef> = all.associateBy { it.id }

    fun evaluateNewUnlocks(
        existingIds: Set<String>,
        profileAfterRun: UserProfile,
        runScore: Long,
        runBlood: Long,
        runBatFriends: Long,
        runCombo: Long,
        runInversions: Long,
    ): List<AchievementDef> {
        val unlocked = mutableListOf<AchievementDef>()
        fun check(id: String, condition: Boolean) {
            if (condition && id !in existingIds) {
                byId[id]?.let { unlocked.add(it) }
            }
        }

        val ownedSkinsCount = (profileAfterRun.unlockedSkins + BatSkin.OBSIDIAN.name).distinct().size
        val runs = profileAfterRun.totalRuns

        // Flight & Points
        check("runs_5", runs >= 5)
        check("first_flight", runs >= 15)
        check("runs_30", runs >= 30)
        check("runs_10", runs >= 60)
        check("runs_25", runs >= 150)
        check("runs_100", runs >= 350)
        check("runs_200", runs >= 700)
        check("runs_1000", runs >= 1200)
        check("score_150", runScore >= 750 || profileAfterRun.highScore >= 750)
        check("score_500", runScore >= 2200 || profileAfterRun.highScore >= 2200)
        check("score_1000", runScore >= 4500 || profileAfterRun.highScore >= 4500)
        check("score_2000", runScore >= 9000 || profileAfterRun.highScore >= 9000)
        check("score_8000", runScore >= 15000 || profileAfterRun.highScore >= 15000)
        check("score_12000", runScore >= 25000 || profileAfterRun.highScore >= 25000)
        check("score_35000", runScore >= 35000 || profileAfterRun.highScore >= 35000)
        check("score_50000", runScore >= 50000 || profileAfterRun.highScore >= 50000)

        // Game Over & Resilience
        check("go_1", runs >= 1)
        check("go_10", runs >= 10)
        check("go_25", runs >= 25)
        check("go_50", runs >= 50)
        check("go_100", runs >= 100)
        check("go_200", runs >= 200)
        check("go_300", runs >= 300)
        check("go_450", runs >= 450)
        check("go_600", runs >= 600)
        check("go_800", runs >= 800)
        check("go_1000", runs >= 1000)
        check("go_1500", runs >= 1500)

        // Blood Hunter
        check("blood_run_5", runBlood >= 25)
        check("blood_run_15", runBlood >= 55)
        check("blood_run_30", runBlood >= 100)
        check("blood_run_100", runBlood >= 150)
        check("blood_run_220", runBlood >= 220)
        check("blood_total_100", profileAfterRun.totalBlood >= 120)
        check("blood_total_50", profileAfterRun.totalBlood >= 500)
        check("blood_total_1000s", profileAfterRun.totalBlood >= 1000)
        check("blood_total_250", profileAfterRun.totalBlood >= 2000)
        check("blood_total_1000", profileAfterRun.totalBlood >= 6500)
        check("blood_total_10k", profileAfterRun.totalBlood >= 10000)
        check("blood_total_6000", profileAfterRun.totalBlood >= 15000)
        check("blood_total_25k", profileAfterRun.totalBlood >= 25000)

        // Bat Friends
        check("friend_1", profileAfterRun.totalBatFriends >= 12)
        check("friend_total_30s", profileAfterRun.totalBatFriends >= 30)
        check("friend_run_3", runBatFriends >= 12)
        check("friend_run_10", runBatFriends >= 20)
        check("friend_run_28", runBatFriends >= 28)
        check("friend_total_5", profileAfterRun.totalBatFriends >= 50)
        check("friend_total_15", profileAfterRun.totalBatFriends >= 120)
        check("friend_total_30", profileAfterRun.totalBatFriends >= 260)
        check("friend_total_300", profileAfterRun.totalBatFriends >= 550)
        check("friend_total_900", profileAfterRun.totalBatFriends >= 900)
        check("friend_total_1500", profileAfterRun.totalBatFriends >= 1500)

        // Upside Down
        check("invert_1", profileAfterRun.inversionsSurvived >= 15)
        check("invert_total_40", profileAfterRun.inversionsSurvived >= 40)
        check("invert_run_3", runInversions >= 14)
        check("invert_run_12", runInversions >= 24)
        check("invert_run_36", runInversions >= 36)
        check("invert_total_10", profileAfterRun.inversionsSurvived >= 85)
        check("invert_total_120", profileAfterRun.inversionsSurvived >= 120)
        check("invert_total_25", profileAfterRun.inversionsSurvived >= 200)
        check("invert_total_150", profileAfterRun.inversionsSurvived >= 420)
        check("invert_total_750", profileAfterRun.inversionsSurvived >= 750)

        // Storm & Dragon
        check("combo_5", runCombo >= 18 || profileAfterRun.bestCombo >= 18)
        check("combo_25", runCombo >= 25 || profileAfterRun.bestCombo >= 25)
        check("combo_10", runCombo >= 32 || profileAfterRun.bestCombo >= 32)
        check("combo_30", runCombo >= 50 || profileAfterRun.bestCombo >= 50)
        check("combo_60", runCombo >= 60 || profileAfterRun.bestCombo >= 60)
        check("combo_75", runCombo >= 75 || profileAfterRun.bestCombo >= 75)
        check("dragon_total_5s", profileAfterRun.dragonsSurvived >= 5)
        check("dragon_1", profileAfterRun.dragonsSurvived >= 15)
        check("dragon_total_5", profileAfterRun.dragonsSurvived >= 45)
        check("dragon_total_40", profileAfterRun.dragonsSurvived >= 110)
        check("dragon_total_200", profileAfterRun.dragonsSurvived >= 200)
        check("dragon_total_350", profileAfterRun.dragonsSurvived >= 350)

        // Distance
        check("distance_5k", profileAfterRun.totalDistance >= 5000)
        check("distance_15k", profileAfterRun.totalDistance >= 15000)
        check("distance_5000", profileAfterRun.totalDistance >= 30000)
        check("distance_60k", profileAfterRun.totalDistance >= 60000)
        check("distance_15000", profileAfterRun.totalDistance >= 90000)
        check("distance_140k", profileAfterRun.totalDistance >= 140000)
        check("distance_80000", profileAfterRun.totalDistance >= 220000)
        check("distance_400k", profileAfterRun.totalDistance >= 400000)

        // Skins & Wardrobe
        check("skin_crimson", profileAfterRun.isSkinUnlocked(BatSkin.CRIMSON))
        check("skin_moonglow", profileAfterRun.isSkinUnlocked(BatSkin.MOONGLOW))
        check("skin_violet", profileAfterRun.isSkinUnlocked(BatSkin.VIOLET))
        check("skin_storm", profileAfterRun.isSkinUnlocked(BatSkin.STORM))
        check("skin_frost", profileAfterRun.isSkinUnlocked(BatSkin.FROST))
        check("skin_moss", profileAfterRun.isSkinUnlocked(BatSkin.MOSS))
        check("skin_eclipse", profileAfterRun.isSkinUnlocked(BatSkin.ECLIPSE))
        check("skin_scarlet", profileAfterRun.isSkinUnlocked(BatSkin.SCARLET))
        check("skin_silver", profileAfterRun.isSkinUnlocked(BatSkin.SILVER))
        check("skin_thunder", profileAfterRun.isSkinUnlocked(BatSkin.THUNDER))
        check("skin_toxic", profileAfterRun.isSkinUnlocked(BatSkin.TOXIC))
        check("skin_amethyst", profileAfterRun.isSkinUnlocked(BatSkin.AMETHYST))
        check("skin_solar", profileAfterRun.isSkinUnlocked(BatSkin.SOLAR))
        check("skins_owned_3", ownedSkinsCount >= 3)
        check("skins_owned_5", ownedSkinsCount >= 5)
        check("skins_owned_8", ownedSkinsCount >= 8)
        check("skins_owned_11", ownedSkinsCount >= 11)
        check("skins_owned_14", ownedSkinsCount >= 14)

        return unlocked
    }
}
