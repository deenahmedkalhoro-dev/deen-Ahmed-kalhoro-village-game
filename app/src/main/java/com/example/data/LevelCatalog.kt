package com.example.data

object LevelCatalog {

    val levels: List<LevelDefinition> = listOf(
        LevelDefinition(
            number = 1,
            title = BiText("Welcome to Haji Jawan Kalhoro", "حاجي جوان ڪلهوڙو ۾ ڀليڪار"),
            subtitle = BiText("Meet your friends & walk the village", "دوستن سان ملو ۽ ڳوٺ گهمو"),
            description = BiText(
                "Step into the shoes of Ahmed Kalhoro at sunrise. Practice walking and running through the main lane, meet Ali, Aamir, and Ashan, and visit the village square.",
                "صبح جي روشنيءَ ۾ احمد ڪلهوڙو بڻجي پنهنجي ڳوٺ ۾ قدم رکو. هلڻ ۽ ڊوڙڻ سکو، علي، عامر ۽ احسان سان ملو، ۽ ڳوٺ جو چوڪ گهمو."
            ),
            locationFocus = BiText("Village Square & Main Lane", "ڳوٺ جو چوڪ ۽ مکيه گهٽي"),
            iconKey = "home",
            unlockReward = BiText("Unlocks Level 2", "مرحلو 2 کلندو")
        ),
        LevelDefinition(
            number = 2,
            title = BiText("Village Exploration", "ڳوٺ جي سير ۽ ڳولا"),
            subtitle = BiText("Houses & Ahmed Kalhoro Library", "گهر ۽ احمد ڪلهوڙو لائبريري"),
            description = BiText(
                "Visit Nazeer's courtyard house, Azeez's brick residence, and Umar's home to help with small errands. Discover the Ahmed Kalhoro Library and read a heritage book.",
                "نذير، عزيز ۽ عمر جي گهرن تي وڃي حال احوال وٺو ۽ ننڍا ڪم مڪمل ڪريو. احمد ڪلهوڙو لائبريري ڳولي هڪ سنڌي ڪتاب پڙهو."
            ),
            locationFocus = BiText("Houses & Library", "گهر ۽ لائبريري"),
            iconKey = "library",
            unlockReward = BiText("Library Books Unlocked", "لائبريري ڪتاب کلندا")
        ),
        LevelDefinition(
            number = 3,
            title = BiText("Baag Wapari's Goat Farm", "باغ واپاريءَ جو ٻڪرين وارو واڙو"),
            subtitle = BiText("Feed, water & rescue a lost goat", "چارو، پاڻي ۽ گم ٿيل ٻڪري ڳولهيو"),
            description = BiText(
                "Head to Baag Wapari's lively goat farm. Feed the hungry goats, fill their water troughs, collect fresh milk, and track down a missing kid near the irrigation canal.",
                "باغ واپاريءَ جي واڙي تي وڃو. بکين ٻڪرين کي چارو ڏيو، پاڻيءَ جو حوض ڀريو، تازو کير گڏ ڪريو، ۽ واهه وٽان گم ٿيل ٻڪري واپس آڻيو."
            ),
            locationFocus = BiText("Baag Wapari's Goat Farm", "باغ واپاريءَ جو واڙو"),
            iconKey = "pets",
            unlockReward = BiText("Fresh Milk & Care Badge", "جانورن جي خدمت جو اعزاز")
        ),
        LevelDefinition(
            number = 4,
            title = BiText("Agriculture Adventure", "زراعت ۽ پوکيءَ جو سفر"),
            subtitle = BiText("Plant, water, harvest & tractor haul", "پوکي، پاڻي، لابارو ۽ ٽريڪٽر"),
            description = BiText(
                "Aamir calls from the fields — harvest time has arrived! Plant wheat seeds, irrigate the dry plots, harvest golden wheat, and drive the village tractor to deliver the grain.",
                "عامر ٻنيءَ مان سڏي رهيو آهي — فصل تيار آهي! ڪڻڪ جو ٻج پوکيو، ٻنيءَ کي پاڻي ڏيو، فصل لڻو، ۽ ٽريڪٽر هلائي اناج دڪان تائين پهچايو."
            ),
            locationFocus = BiText("Wheat Fields & Canal", "ڪڻڪ جون ٻنيون ۽ واهه"),
            iconKey = "agriculture",
            unlockReward = BiText("Tractor Access", "ٽريڪٽر هلائڻ جي سهولت")
        ),
        LevelDefinition(
            number = 5,
            title = BiText("Bike Adventure", "موٽر سائيڪل جو ساهسي سفر"),
            subtitle = BiText("Unlock Ashan's red motorcycle", "احسان جي موٽر سائيڪل هلايو"),
            description = BiText(
                "Join Ashan for a ride! Mount the motorcycle, weave past dusty road cones, hit all 5 village checkpoints, and ride out to the distant rice and wheat fields.",
                "احسان سان گڏ موٽر سائيڪل تي گهمڻ هلو! موٽر سائيڪل تي چڙهو، رڪاوٽن کان بچندي سڀ 5 چيڪ پوائنٽس پار ڪريو ۽ پري وارين ٻنين تائين وڃو."
            ),
            locationFocus = BiText("Village Ring Road", "ڳوٺ جا رستا ۽ ٻنيون"),
            iconKey = "bike",
            unlockReward = BiText("Motorcycle Unlocked", "موٽر سائيڪل کلي ويندي")
        ),
        LevelDefinition(
            number = 6,
            title = BiText("Horse Riding", "گهوڙي سواري"),
            subtitle = BiText("Ride across the Sindh countryside", "ٻهراڙيءَ ۾ گهوڙو ڊوڙايو"),
            description = BiText(
                "Saddle the swift Sindhi stallion beside the canal palm grove. Gallop through countryside checkpoints, then rescue a stranded injured villager and carry him to safety.",
                "واهه وٽ بيٺل تيز سنڌي گهوڙي تي سوار ٿيو. کليل ميدانن مان گذرو، پوءِ زخمي ڳوٺاڻي کي کڻي محفوظ هنڌ تي پهچايو."
            ),
            locationFocus = BiText("Countryside & Palm Grove", "کليل ميدان ۽ کجين جو باغ"),
            iconKey = "horse",
            unlockReward = BiText("Sindhi Horse Unlocked", "گهوڙو هميشه لاءِ کلندو")
        ),
        LevelDefinition(
            number = 7,
            title = BiText("Village Fight", "ڳوٺ جي حفاظت لاءِ ويڙهه"),
            subtitle = BiText("Defend Haji Jawan Kalhoro", "حاجي جوان ڪلهوڙو کي بچايو"),
            description = BiText(
                "Troublemakers have entered the village bazaar trying to raid the grain store! Team up with Ali and Aamir, use punches, kicks, and blocks, and drive the raiders out.",
                "شرارتي ماڻهو ڳوٺ جي دڪان مان اناج لُٽڻ آيا آهن! علي ۽ عامر سان گڏ بيهي مُڪن، لتن ۽ بچاءُ سان ڳوٺاڻن جي حفاظت ڪريو."
            ),
            locationFocus = BiText("Village Bazaar & Square", "ڳوٺ جو بازار ۽ چوڪ"),
            iconKey = "fight",
            unlockReward = BiText("Defender of Sindh Crest", "ڳوٺ جي محافظ جو تمغو")
        ),
        LevelDefinition(
            number = 8,
            title = BiText("Hospital Emergency", "اسپتال جي هنگامي مدد"),
            subtitle = BiText("Save patients with the doctor", "ڊاڪٽر سان گڏ مريضن کي بچايو"),
            description = BiText(
                "An urgent call comes from the Village Hospital! Pick up medical supplies, transport an injured farmer via motorcycle to the hospital ward, and assist Dr. Saleem with patients.",
                "ڳوٺ جي اسپتال مان تڪڙو پيغام آيو آهي! دوائون کڻو، زخمي هاريءَ کي موٽر سائيڪل تي اسپتال پهچايو، ۽ ڊاڪٽر سليم سان مريضن جي سنڀال ڪريو."
            ),
            locationFocus = BiText("Village Hospital", "ڳوٺ جي اسپتال"),
            iconKey = "hospital",
            unlockReward = BiText("Emergency Hero Badge", "انسانيت جي خدمت جو اعزاز")
        ),
        LevelDefinition(
            number = 9,
            title = BiText("The Hero of Haji Jawan Kalhoro", "حاجي جوان ڪلهوڙو جو هيرو"),
            subtitle = BiText("The grand finale adventure", "آخري وڏو ساهسي امتحان"),
            description = BiText(
                "Unite the whole village for the grand harvest festival! Harvest wheat, feed the goats, defeat the returning bandit leader, deliver medicine to the hospital, and gather with Ali, Aamir, and Ashan for the celebration!",
                "وڏي جشن لاءِ سڄي ڳوٺ جي مدد ڪريو! فصل لڻو، ٻڪرين کي چارو ڏيو، ڌاڙيلن جي سردار کي شڪست ڏيو، اسپتال دوائون پهچايو، ۽ علي، عامر ۽ احسان سان گڏ جشن ملهايو!"
            ),
            locationFocus = BiText("Entire Village", "سڄو ڳوٺ حاجي جوان ڪلهوڙو"),
            iconKey = "trophy",
            unlockReward = BiText("Grand Village Celebration", "وڏو ڳوٺاڻو جشن")
        )
    )

    val characters: List<CharacterProfile> = listOf(
        CharacterProfile(
            id = "ahmed",
            name = BiText("Ahmed Kalhoro", "احمد ڪلهوڙو"),
            role = BiText("Main Hero (Playable)", "مکيه هيرو (توهان)"),
            bio = BiText(
                "A brave, kind-hearted young man of Haji Jawan Kalhoro wearing traditional shalwar kameez with an Ajrak sash. Farmer, rider, scholar, and protector of his people.",
                "حاجي جوان ڪلهوڙو جو بهادر ۽ همدرد نوجوان، اجرڪ پاتل هاري، سوار، علم جو شوقين ۽ پنهنجي ڳوٺ جو محافظ."
            ),
            sampleLine = BiText(
                "Ali, let's go walk around the village.",
                "علي، هل ته ڳوٺ گهمڻ هلون."
            ),
            accentHex = 0xFFF2B84B,
            voicePitch = 0.96f,
            voiceRate = 0.94f
        ),
        CharacterProfile(
            id = "ali",
            name = BiText("Ali", "علي"),
            role = BiText("Best Friend & Scout", "ويجهو دوست ۽ ساٿي"),
            bio = BiText(
                "Ahmed's loyal childhood friend who knows every alley, courtyard, and elder in the village. Always stands beside Ahmed in trouble.",
                "احمد جو سچو ننڍپڻ جو دوست، جيڪو ڳوٺ جي هر گهٽي ۽ اوطاق کان واقف آهي ۽ هر مشڪل ۾ ساٿ ڏئي ٿو."
            ),
            sampleLine = BiText(
                "Yes Ahmed, let's go!",
                "ها احمد، هلون ٿا."
            ),
            accentHex = 0xFF5BC5CB,
            voicePitch = 1.06f,
            voiceRate = 0.98f
        ),
        CharacterProfile(
            id = "aamir",
            name = BiText("Aamir", "عامر"),
            role = BiText("Master Farmer", "محنتي هاري ۽ دوست"),
            bio = BiText(
                "Steward of the golden wheat and rice fields by the canal. Teaches irrigation, tractor transport, and guards the village harvest.",
                "واهه جي ڪناري سونهري ڪڻڪ ۽ چانورن جي ٻنين جو ماهر هاري، جيڪو آبپاشي، لاباري ۽ ٽريڪٽر هلائڻ ۾ رهنمائي ڪري ٿو."
            ),
            sampleLine = BiText(
                "Ahmed, the crop in the field is ready!",
                "احمد، ٻنيءَ ۾ فصل تيار ٿي ويو آهي."
            ),
            accentHex = 0xFF4EA858,
            voicePitch = 0.88f,
            voiceRate = 0.90f
        ),
        CharacterProfile(
            id = "ashan",
            name = BiText("Ashan", "احسان"),
            role = BiText("Rider & Mechanic", "سواريءَ جو شوقين دوست"),
            bio = BiText(
                "Energetic motorcycle rider and caretaker of the red village bike and canal horses. Always ready for an exciting ride across the countryside.",
                "موٽر سائيڪل ۽ گهوڙي سواريءَ جو پرجوش دوست، جيڪو هميشه ٻهراڙيءَ جي سفر لاءِ تيار رهي ٿو."
            ),
            sampleLine = BiText(
                "Today we're going for a motorcycle ride!",
                "اڄ موٽر سائيڪل تي گهمڻ هلون ٿا!"
            ),
            accentHex = 0xFFD63B48,
            voicePitch = 1.14f,
            voiceRate = 1.04f
        )
    )

    val landmarks: List<LandmarkInfo> = listOf(
        LandmarkInfo(
            id = "nazeer_house",
            name = BiText("Nazeer's House", "نذير جو گهر"),
            description = BiText(
                "Traditional Sindhi mud-plaster courtyard house with woven charpoys, shade neem tree, and clay water pots.",
                "روايتي سنڌي اڱڻ وارو گهر، جتي کٽون، نم جو وڻ ۽ مٽيءَ جا مٽ رکيل آهن."
            ),
            worldX = -28f, worldZ = -18f, colorHex = 0xFFD99B52
        ),
        LandmarkInfo(
            id = "azeez_house",
            name = BiText("Azeez's House", "عزيز جو گهر"),
            description = BiText(
                "Detailed baked-brick residence with carved wooden balcony, terracotta trim, and welcoming otaq.",
                "پڪين سرن جو سهڻو گهر، ڪاٺ جي بالڪوني ۽ مهمان نوازيءَ واري اوطاق سميت."
            ),
            worldX = 28f, worldZ = -20f, colorHex = 0xFFC45C36
        ),
        LandmarkInfo(
            id = "umar_house",
            name = BiText("Umar's House", "عمر جو گهر"),
            description = BiText(
                "Cozy village family home nestled beside the narrow western lanes and village bazaar stalls.",
                "اولهه واري سوڙهي گهٽي ۽ بازار جي دڪانن ويجھو خوبصورت گهر."
            ),
            worldX = -32f, worldZ = 16f, colorHex = 0xFFE3B76B
        ),
        LandmarkInfo(
            id = "library",
            name = BiText("Ahmed Kalhoro Library", "احمد ڪلهوڙو لائبريري"),
            description = BiText(
                "A proud center of knowledge with arched veranda, wooden bookshelves, reading tables, and interactive Sindhi books.",
                "علم ۽ ادب جو روشن مرڪز، ڪتابن جي المارين، ميزن، ڪرسين ۽ پڙهڻ لائق سنڌي ڪتابن سان."
            ),
            worldX = 0f, worldZ = -34f, colorHex = 0xFF3E7CB1
        ),
        LandmarkInfo(
            id = "hospital",
            name = BiText("Village Hospital", "ڳوٺ جي اسپتال"),
            description = BiText(
                "Bright whitewashed clinic staffed by Dr. Saleem, complete with beds, emergency entrance, and medical cabinets.",
                "سفيد عمارت واري اسپتال، جتي ڊاڪٽر سليم، مريضن جا بسترا ۽ هنگامي علاج جون سهولتون آهن."
            ),
            worldX = 34f, worldZ = 18f, colorHex = 0xFF3FB984
        ),
        LandmarkInfo(
            id = "goat_farm",
            name = BiText("Baag Wapari's Goat Farm", "باغ واپاريءَ جو ٻڪرين وارو واڙو"),
            description = BiText(
                "Fenced timber pen filled with lively animated Kamori goats, hay racks, water troughs, and milking shelter.",
                "ڪاٺ جي لوڙهي وارو واڙو، جتي ڪاموڙي ٻڪريون، چاري جا هنڌ ۽ پاڻيءَ جا حوض آهن."
            ),
            worldX = -46f, worldZ = -42f, colorHex = 0xFF9C6B3B
        )
    )

    val libraryBooks: List<LibraryBook> = listOf(
        LibraryBook(
            id = "book_village",
            title = BiText("Chronicles of Haji Jawan Kalhoro", "حاجي جوان ڪلهوڙو جي تاريخ"),
            author = BiText("Village Elders Archive", "ڳوٺ جي بزرگن جو رڪارڊ"),
            pages = listOf(
                BiText(
                    "Founded beside fertile canal branches near Larkana, the village of Haji Jawan Kalhoro grew around brotherhood, hospitality (mehman-nawazi), and shared harvests of golden wheat and fragrant rice.",
                    "لاڙڪاڻي جي زرخيز واهن جي ڪناري آباد ٿيل ڳوٺ حاجي جوان ڪلهوڙو ڀائيچاري، مهمان نوازي ۽ ڪڻڪ توڙي چانورن جي گڏيل فصلن سان سڃاتو وڃي ٿو."
                ),
                BiText(
                    "At sunset, families gather at the otaq beneath tall date palms, sharing stories over cool clay-pot water while the canal breeze cools the dusty lanes.",
                    "شام جو ماڻهو کجين جي ڇانوَ هيٺ اوطاق تي گڏ ٿي مٽيءَ جي دلي جو ٿڌو پاڻي پيئن ٿا ۽ واهه جي ٿڌي هوا ۾ قصا ٻڌن ٿا."
                )
            )
        ),
        LibraryBook(
            id = "book_ajrak",
            title = BiText("The Art of Sindhi Ajrak", "سنڌي اجرڪ جو فن"),
            author = BiText("Indus Heritage Press", "سنڌ ثقافتي ادارو"),
            pages = listOf(
                BiText(
                    "Ajrak is dyed using deep natural indigo, crimson madder, and pure white resist-block printing. Its geometric stars represent the night sky over the Indus valley.",
                    "اجرڪ نير، ڳاڙهي رنگ ۽ سفيد ڇپائيءَ جي قديم هُنر سان ٺاهي ويندي آهي. ان جا تارا سنڌو ماٿريءَ جي رات جي آسمان جي علامت آهن."
                ),
                BiText(
                    "In Sindh, gifting an Ajrak is the highest gesture of respect and peace — worn proudly by Ahmed Kalhoro on every adventure.",
                    "سنڌ ۾ اجرڪ تحفي ۾ ڏيڻ عزت ۽ امن جي سڀ کان وڏي نشاني آهي، جنهن کي احمد ڪلهوڙو فخر سان ڪلهي تي رکي ٿو."
                )
            )
        ),
        LibraryBook(
            id = "book_latif",
            title = BiText("Verses of Shah Abdul Latif", "شاهه عبداللطيف ڀٽائيءَ جو پيغام"),
            author = BiText("Selections from Shah Jo Risalo", "شاهه جو رسالو"),
            pages = listOf(
                BiText(
                    "\"Sainem sadaeen kareen mathe Sindh sukar, Dost mitha dildar, aalam sabh abaad kareen.\"\n\nO Lord, forever bless Sindh with prosperity; O beloved Friend, keep the whole world flourishing in peace.",
                    "\"سائينم سدائين ڪرين، مٿي سنڌ سڪار،\nدوست مٺا دلدار، عالم سڀ آباد ڪرين.\"\n\nاي مالڪ! هميشه سنڌ تي سڪار ۽ سڄي جهان ۾ امن ۽ آبادي رک."
                )
            )
        ),
        LibraryBook(
            id = "book_farming",
            title = BiText("Larkana Farming & Goats Guide", "لاڙڪاڻي جي زراعت ۽ ٻڪرين جي سنڀال"),
            author = BiText("Aamir & Baag Wapari", "عامر ۽ باغ واپاري"),
            pages = listOf(
                BiText(
                    "Golden wheat thrives when planted evenly, irrigated from fresh canal water, and harvested once the stalks turn amber. Kamori goats of Sindh stay healthy with clean water, fresh fodder, and shaded pens.",
                    "ڪڻڪ جو فصل تڏهن ڀرپور ٿيندو آهي جڏهن ٻج وقت سر پوکجي، واهه جو تازو پاڻي ڏجي ۽ سونهري ٿيڻ تي لابارو ڪجي. سنڌ جون ڪاموڙي ٻڪريون صاف پاڻي، سائي چاري ۽ ڇانوَ سان صحتمند رهن ٿيون."
                )
            )
        )
    )
}
