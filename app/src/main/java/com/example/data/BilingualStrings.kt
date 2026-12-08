package com.example.data

object BilingualStrings {
    val gameTitle = BiText("HAJI JAWAN KALHORO", "حاجي جوان ڪلهوڙو")
    val gameSubtitle = BiText("The Sindhi Village Adventures", "سنڌي ڳوٺ جون ساهسي ڪهاڻيون")
    val tagline = BiText(
        "A VILLAGE. A STORY. NINE ADVENTURES.",
        "هڪ ڳوٺ. هڪ ڪهاڻي. نَوَ ساهسي سفر."
    )
    val chooseLanguageTitle = BiText("Choose Your Language", "پنهنجي ٻولي چونڊيو")
    val playInSindhi = "سنڌي ۾ کيڏيو"
    val playInEnglish = "Play in English"

    val startGame = BiText("Start Adventure", "راند شروع ڪريو")
    val continueGame = BiText("Continue Adventure", "راند جاري رکو")
    val selectLevel = BiText("Nine Levels", "نَوَ مرحلا")
    val villageGuide = BiText("Village & Cast", "ڳوٺ ۽ ڪردار")
    val settings = BiText("Settings", "سيٽنگون")
    val language = BiText("Language", "ٻولي")
    val back = BiText("Back", "واپس")
    val close = BiText("Close", "بند ڪريو")
    val resume = BiText("Resume", "جاري رکو")
    val restartLevel = BiText("Restart Level", "مرحلو ٻيهر شروع ڪريو")
    val mainMenu = BiText("Main Menu", "مکيه مينيو")
    val paused = BiText("Game Paused", "راند بيٺل آهي")

    val levelLabel = BiText("Level", "مرحلو")
    val locked = BiText("Locked", "بند")
    val completed = BiText("Completed", "مڪمل")
    val unlocked = BiText("Playable", "کليل")
    val unlockHint = BiText(
        "Complete the previous level to unlock",
        "کولڻ لاءِ اڳيون مرحلو مڪمل ڪريو"
    )
    val progressLabel = BiText("Village Journey", "ڳوٺ جو سفر")
    val levelsCleared = BiText("Levels Completed", "مڪمل مرحلا")
    val rewardLabel = BiText("Unlock", "انعام")

    // Settings
    val soundMaster = BiText("Master Audio", "مجموعي آواز")
    val musicVol = BiText("Village Music & Ambience", "ڳوٺ جو موسيقي ۽ ماحول")
    val sfxVol = BiText("Sound Effects", "آواز جا اثر")
    val voiceVol = BiText("Character Voices", "ڪردارن جا آواز")
    val graphicsQuality = BiText("3D Graphics Quality", "ٿري ڊي گرافڪس جو معيار")
    val qualityLow = BiText("Battery Saver", "هلڪو")
    val qualityMed = BiText("Balanced", "وچولو")
    val qualityHigh = BiText("Ultra Detail", "اعليٰ")
    val dayNight = BiText("Dynamic Day & Night", "ڏينهن ۽ رات جو چڪر")
    val weather = BiText("Weather Atmosphere", "موسم جو حال")
    val weatherClear = BiText("Sunny", "اس")
    val weatherBreeze = BiText("Dust Breeze", "هوا ۽ مٽي")
    val weatherRain = BiText("Monsoon", "برسات")
    val subtitles = BiText("Dialogue Subtitles", "ڳالهه ٻولهه جي لکت")
    val voiceFallback = BiText("Fallback Voice Tones", "متبادل آواز جي سهولت")
    val resetProgress = BiText("Reset Saved Progress", "محفوظ ڪيل راند صاف ڪريو")
    val resetConfirmTitle = BiText("Reset All Progress?", "سڀ ترقي ختم ڪجي؟")
    val resetConfirmBody = BiText(
        "This locks levels 2–9 and clears your saved village score.",
        "ان سان مرحلا 2 کان 9 ٻيهر بند ٿي ويندا ۽ اسڪور صاف ٿيندو."
    )
    val confirm = BiText("Reset", "صاف ڪريو")
    val cancel = BiText("Cancel", "رد ڪريو")
    val voiceNoticeSd = BiText(
        "Using authentic Larkana Sindhi voice subtitles with TTS/audio fallback",
        "لاڙڪاڻي جي اصلي سنڌي لکت ۽ آواز سسٽم فعال آهي"
    )

    // HUD & Controls
    val health = BiText("HP", "صحت")
    val stamina = BiText("ST", "طاقت")
    val objectives = BiText("Mission", "مقصد")
    val inventory = BiText("Bag", "ٿيلهو")
    val run = BiText("RUN", "ڊوڙ")
    val jump = BiText("JUMP", "ٽپ")
    val punch = BiText("PUNCH", "مُڪ")
    val kick = BiText("KICK", "لت")
    val block = BiText("BLOCK", "بچاءُ")
    val interact = BiText("ACT", "عمل")
    val dismount = BiText("EXIT", "لهو")
    val boost = BiText("BOOST", "تيز")
    val brake = BiText("BRAKE", "بريڪ")
    val horn = BiText("HORN", "هارن")
    val next = BiText("Next", "اڳتي")
    val replayVoice = BiText("Replay", "ٻيهر ٻڌو")
    val dragToLook = BiText("Drag sky to rotate camera", "ڪيمرا گهمائڻ لاءِ اسڪرين سُرڪايو")

    // Inventory items
    val itemWheat = BiText("Wheat", "ڪڻڪ")
    val itemSeeds = BiText("Seeds", "ٻج")
    val itemWater = BiText("Water", "پاڻي")
    val itemFeed = BiText("Goat Feed", "ٻڪرين جو چارو")
    val itemMilk = BiText("Fresh Milk", "تازو کير")
    val itemMedkit = BiText("First Aid", "دوائون")

    // Level complete / defeat / celebration
    val levelComplete = BiText("Level Completed!", "مرحلو مڪمل ٿيو!")
    val nextLevel = BiText("Next Level", "اڳيون مرحلو")
    val scoreEarned = BiText("Hero Points", "هيرو پوائنٽس")
    val ahmedDownTitle = BiText("Ahmed Needs Rest", "احمد زخمي ٿي پيو")
    val ahmedDownBody = BiText(
        "Villagers helped you recover. Try the mission again!",
        "ڳوٺاڻن توهان کي سنڀالي ورتو. ٻيهر ڪوشش ڪريو!"
    )
    val retry = BiText("Retry Mission", "ٻيهر ڪوشش ڪريو")

    val heroTitleTop = BiText("AHMED KALHORO", "احمد ڪلهوڙو")
    val heroTitleMain = BiText(
        "THE HERO OF HAJI JAWAN KALHORO",
        "حاجي جوان ڪلهوڙو جو هيرو"
    )
    val heroCelebrationMsg = BiText(
        "From golden wheat fields and Baag Wapari's goat farm to defending the streets alongside Ali, Aamir, and Ashan — the entire village celebrates your courage tonight!",
        "سونھري ڪڻڪ جي ٻنين ۽ باغ واپاريءَ جي ٻڪرين کان وٺي علي، عامر ۽ احسان سان گڏ ڳوٺ جي حفاظت تائين — اڄ سڄو ڳوٺ توهان جي همت جو جشن ملهائي رهيو آهي!"
    )
    val playFreeExplore = BiText("Replay Any Level", "ڪو به مرحلو ٻيهر کيڏو")

    // Library
    val libraryTitle = BiText("Ahmed Kalhoro Library", "احمد ڪلهوڙو لائبريري")
    val librarySubtitle = BiText("Select a book to read", "پڙهڻ لاءِ ڪتاب چونڊيو")
    val pageLabel = BiText("Page", "صفحو")

    // Guide tabs
    val tabCharacters = BiText("Characters", "ڪردار")
    val tabLocations = BiText("Locations", "اهم جڳهيون")
    val tabControls = BiText("Controls", "ڪنٽرول")
    val hearVoice = BiText("Hear Line", "آواز ٻڌو")

    val loadingWorld = BiText(
        "Building 3D village of Haji Jawan Kalhoro...",
        "حاجي جوان ڪلهوڙو جو ٿري ڊي ڳوٺ تيار ٿي رهيو آهي..."
    )

    val controlsMobile = BiText(
        "• Left Joystick: Move Ahmed / Steer Bike, Horse & Tractor\n• Drag Screen: Rotate 3rd-person camera around Ahmed\n• ACT Button: Talk, farm, feed goats, read books, ride vehicles, treat patients\n• RUN / JUMP: Sprint across lanes and jump canal rocks\n• PUNCH / KICK / BLOCK: Hand-to-hand combat",
        "• کاٻو جوائسٽڪ: احمد کي هلايو / موٽر سائيڪل، گهوڙو ۽ ٽريڪٽر هلايو\n• اسڪرين سُرڪايو: ڪيمرا چوڌاري گهمايو\n• عمل بٽڻ: ڳالهايو، پوکي ڪريو، ٻڪرين کي کارايو، ڪتاب پڙهو، سواري ڪريو\n• ڊوڙ / ٽپ: تيز ڊوڙو ۽ ٽپ ڏيو\n• مُڪ / لت / بچاءُ: هٿون هٿ ويڙهه ڪريو"
    )
    val controlsDesktop = BiText(
        "• W A S D / Arrows: Move & steer vehicles\n• Shift: Run / Boost   • Space: Jump / Brake\n• Mouse Drag: Orbit camera\n• E: Interact / Mount & Dismount\n• F: Punch   • K: Kick   • B: Block",
        "• W A S D / تير: هلڻ ۽ سواري هلائڻ\n• Shift: ڊوڙڻ / تيز   • Space: ٽپ / بريڪ\n• مائوس ڇڪڻ: ڪيمرا گهمائڻ\n• E: عمل / چڙهڻ ۽ لهڻ\n• F: مُڪ   • K: لت   • B: بچاءُ"
    )

    fun timeOfDay(hour: Float, lang: AppLanguage): String = when {
        hour in 5.5f..11.5f -> if (lang == AppLanguage.SINDHI) "صبح" else "Morning"
        hour in 11.5f..16.5f -> if (lang == AppLanguage.SINDHI) "منجهند" else "Afternoon"
        hour in 16.5f..19.5f -> if (lang == AppLanguage.SINDHI) "شام" else "Sunset"
        else -> if (lang == AppLanguage.SINDHI) "رات" else "Night"
    }
}
