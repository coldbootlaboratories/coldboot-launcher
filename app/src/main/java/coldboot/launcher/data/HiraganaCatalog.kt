package coldboot.launcher.data

import coldboot.launcher.model.AppEntry
import coldboot.launcher.model.ScriptGlyph
import coldboot.launcher.model.StrokePoint

/**
 * Complete offline 46-character Gojūon Hiragana catalog with ideal stroke-order polylines,
 * visual mnemonics, and beginner Japanese example words.
 */
object HiraganaCatalog {

    private fun s(vararg coords: Pair<Float, Float>): List<StrokePoint> =
        coords.map { (x, y) -> StrokePoint(x, y) }

    val all: List<ScriptGlyph> = listOf(
        // Vowels (あ行)
        ScriptGlyph(
            char = "あ", romaji = "a", row = "A",
            mnemonic = "An Apple with a stem and a loop inside",
            exampleWord = "あめ (ame · rain)",
            strokes = listOf(
                s(0.22f to 0.28f, 0.50f to 0.26f, 0.78f to 0.24f),
                s(0.46f to 0.12f, 0.44f to 0.45f, 0.45f to 0.72f, 0.48f to 0.88f),
                s(0.65f to 0.42f, 0.52f to 0.65f, 0.34f to 0.80f, 0.22f to 0.74f, 0.26f to 0.56f, 0.50f to 0.48f, 0.75f to 0.54f, 0.80f to 0.72f, 0.62f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "い", romaji = "i", row = "A",
            mnemonic = "Two Eels swimming side by side ('ee')",
            exampleWord = "いぬ (inu · dog)",
            strokes = listOf(
                s(0.24f to 0.22f, 0.22f to 0.52f, 0.28f to 0.76f, 0.40f to 0.66f),
                s(0.68f to 0.26f, 0.78f to 0.48f, 0.82f to 0.72f),
            ),
        ),
        ScriptGlyph(
            char = "う", romaji = "u", row = "A",
            mnemonic = "A boxer bending over going 'Oooh!'",
            exampleWord = "うみ (umi · sea)",
            strokes = listOf(
                s(0.40f to 0.14f, 0.58f to 0.22f),
                s(0.28f to 0.46f, 0.56f to 0.36f, 0.72f to 0.48f, 0.68f to 0.70f, 0.42f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "え", romaji = "e", row = "A",
            mnemonic = "An Energetic ninja kicking out ('eh')",
            exampleWord = "えき (eki · station)",
            strokes = listOf(
                s(0.38f to 0.15f, 0.58f to 0.21f),
                s(0.26f to 0.40f, 0.68f to 0.34f, 0.46f to 0.58f, 0.24f to 0.80f, 0.46f to 0.62f, 0.60f to 0.68f, 0.64f to 0.82f, 0.82f to 0.82f),
            ),
        ),
        ScriptGlyph(
            char = "お", romaji = "o", row = "A",
            mnemonic = "A UFO flying over a round Orbit ('oh')",
            exampleWord = "おちゃ (ocha · tea)",
            strokes = listOf(
                s(0.20f to 0.30f, 0.52f to 0.27f),
                s(0.38f to 0.14f, 0.38f to 0.78f, 0.24f to 0.76f, 0.24f to 0.62f, 0.52f to 0.50f, 0.76f to 0.58f, 0.78f to 0.76f, 0.58f to 0.86f),
                s(0.70f to 0.22f, 0.82f to 0.32f),
            ),
        ),

        // K-row (か行)
        ScriptGlyph(
            char = "か", romaji = "ka", row = "K",
            mnemonic = "A blade Cutting a stick ('ka')",
            exampleWord = "かさ (kasa · umbrella)",
            strokes = listOf(
                s(0.18f to 0.40f, 0.54f to 0.36f, 0.58f to 0.62f, 0.48f to 0.82f, 0.38f to 0.76f),
                s(0.42f to 0.16f, 0.34f to 0.50f, 0.22f to 0.80f),
                s(0.72f to 0.30f, 0.84f to 0.54f),
            ),
        ),
        ScriptGlyph(
            char = "き", romaji = "ki", row = "K",
            mnemonic = "An old-fashioned Key with two teeth ('ki')",
            exampleWord = "き (ki · tree)",
            strokes = listOf(
                s(0.24f to 0.28f, 0.74f to 0.22f),
                s(0.22f to 0.48f, 0.78f to 0.42f),
                s(0.44f to 0.12f, 0.54f to 0.42f, 0.64f to 0.64f),
                s(0.28f to 0.70f, 0.40f to 0.84f, 0.66f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "く", romaji = "ku", row = "K",
            mnemonic = "A Cuckoo bird's sharp beak ('ku')",
            exampleWord = "くも (kumo · cloud)",
            strokes = listOf(
                s(0.64f to 0.14f, 0.32f to 0.48f, 0.66f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "け", romaji = "ke", row = "K",
            mnemonic = "A wooden Keg with a side stave ('ke')",
            exampleWord = "けさ (kesa · this morning)",
            strokes = listOf(
                s(0.24f to 0.18f, 0.20f to 0.52f, 0.24f to 0.82f, 0.32f to 0.72f),
                s(0.46f to 0.36f, 0.82f to 0.32f),
                s(0.68f to 0.16f, 0.68f to 0.58f, 0.54f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "こ", romaji = "ko", row = "K",
            mnemonic = "Two Koi fish circling each other ('ko')",
            exampleWord = "こえ (koe · voice)",
            strokes = listOf(
                s(0.28f to 0.26f, 0.72f to 0.28f, 0.64f to 0.36f),
                s(0.24f to 0.68f, 0.36f to 0.80f, 0.76f to 0.78f),
            ),
        ),

        // S-row (さ行)
        ScriptGlyph(
            char = "さ", romaji = "sa", row = "S",
            mnemonic = "A Samurai holding a single spear ('sa')",
            exampleWord = "さくら (sakura · cherry blossom)",
            strokes = listOf(
                s(0.22f to 0.34f, 0.78f to 0.26f),
                s(0.44f to 0.14f, 0.56f to 0.42f, 0.68f to 0.60f),
                s(0.28f to 0.68f, 0.42f to 0.84f, 0.68f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "し", romaji = "shi", row = "S",
            mnemonic = "She has long flowing hair like a fishhook ('shi')",
            exampleWord = "しろ (shiro · white)",
            strokes = listOf(
                s(0.34f to 0.14f, 0.32f to 0.62f, 0.40f to 0.82f, 0.62f to 0.80f, 0.78f to 0.64f),
            ),
        ),
        ScriptGlyph(
            char = "す", romaji = "su", row = "S",
            mnemonic = "A Swing looping down from a bar ('su')",
            exampleWord = "すし (sushi · sushi)",
            strokes = listOf(
                s(0.18f to 0.28f, 0.82f to 0.26f),
                s(0.58f to 0.12f, 0.58f to 0.54f, 0.44f to 0.60f, 0.38f to 0.46f, 0.50f to 0.38f, 0.62f to 0.52f, 0.58f to 0.74f, 0.42f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "せ", romaji = "se", row = "S",
            mnemonic = "Say 'ah!' — a mouth with a tooth ('se')",
            exampleWord = "せかい (sekai · world)",
            strokes = listOf(
                s(0.16f to 0.42f, 0.84f to 0.36f),
                s(0.66f to 0.18f, 0.66f to 0.56f, 0.54f to 0.58f),
                s(0.36f to 0.20f, 0.34f to 0.72f, 0.52f to 0.82f, 0.76f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "そ", romaji = "so", row = "S",
            mnemonic = "A zig-zag Sewing stitch ('so')",
            exampleWord = "そら (sora · sky)",
            strokes = listOf(
                s(0.32f to 0.18f, 0.66f to 0.16f, 0.24f to 0.46f, 0.76f to 0.42f, 0.48f to 0.62f, 0.46f to 0.80f, 0.68f to 0.86f),
            ),
        ),

        // T-row (た行)
        ScriptGlyph(
            char = "た", romaji = "ta", row = "T",
            mnemonic = "Literally spells 't' + 'a' side by side ('ta')",
            exampleWord = "たべる (taberu · eat)",
            strokes = listOf(
                s(0.18f to 0.30f, 0.52f to 0.26f),
                s(0.36f to 0.14f, 0.28f to 0.54f, 0.20f to 0.84f),
                s(0.54f to 0.44f, 0.80f to 0.42f),
                s(0.52f to 0.70f, 0.64f to 0.82f, 0.84f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "ち", romaji = "chi", row = "T",
            mnemonic = "A Cheerleader shaped like the number 5 ('chi')",
            exampleWord = "ちず (chizu · map)",
            strokes = listOf(
                s(0.22f to 0.28f, 0.76f to 0.24f),
                s(0.46f to 0.12f, 0.36f to 0.56f, 0.62f to 0.48f, 0.76f to 0.62f, 0.70f to 0.80f, 0.44f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "つ", romaji = "tsu", row = "T",
            mnemonic = "A giant curling Tsunami wave ('tsu')",
            exampleWord = "つき (tsuki · moon)",
            strokes = listOf(
                s(0.18f to 0.40f, 0.52f to 0.28f, 0.78f to 0.40f, 0.78f to 0.64f, 0.52f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "て", romaji = "te", row = "T",
            mnemonic = "A dog's curled Tail or a capital T ('te')",
            exampleWord = "て (te · hand)",
            strokes = listOf(
                s(0.20f to 0.26f, 0.78f to 0.22f, 0.48f to 0.48f, 0.44f to 0.72f, 0.68f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "と", romaji = "to", row = "T",
            mnemonic = "A splinter stuck in a big Toe ('to')",
            exampleWord = "とり (tori · bird)",
            strokes = listOf(
                s(0.36f to 0.14f, 0.42f to 0.46f),
                s(0.74f to 0.36f, 0.40f to 0.56f, 0.34f to 0.76f, 0.56f to 0.84f, 0.78f to 0.82f),
            ),
        ),

        // N-row (な行)
        ScriptGlyph(
            char = "な", romaji = "na", row = "N",
            mnemonic = "A Knot tied under a cross ('na')",
            exampleWord = "なつ (natsu · summer)",
            strokes = listOf(
                s(0.18f to 0.30f, 0.52f to 0.26f),
                s(0.36f to 0.14f, 0.24f to 0.64f),
                s(0.64f to 0.30f, 0.80f to 0.38f),
                s(0.62f to 0.50f, 0.62f to 0.78f, 0.46f to 0.84f, 0.42f to 0.72f, 0.58f to 0.70f, 0.78f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "に", romaji = "ni", row = "N",
            mnemonic = "A Knee cap on the side of a leg ('ni')",
            exampleWord = "にく (niku · meat)",
            strokes = listOf(
                s(0.24f to 0.18f, 0.20f to 0.54f, 0.24f to 0.82f, 0.30f to 0.72f),
                s(0.48f to 0.32f, 0.78f to 0.30f),
                s(0.46f to 0.68f, 0.60f to 0.80f, 0.82f to 0.78f),
            ),
        ),
        ScriptGlyph(
            char = "ぬ", romaji = "nu", row = "N",
            mnemonic = "Tangled Noodles with chopsticks & tail loop ('nu')",
            exampleWord = "ぬの (nuno · cloth)",
            strokes = listOf(
                s(0.28f to 0.20f, 0.34f to 0.56f, 0.46f to 0.78f),
                s(0.56f to 0.20f, 0.44f to 0.64f, 0.24f to 0.76f, 0.20f to 0.56f, 0.48f to 0.40f, 0.76f to 0.48f, 0.80f to 0.74f, 0.66f to 0.82f, 0.62f to 0.70f, 0.76f to 0.72f, 0.86f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "ね", romaji = "ne", row = "N",
            mnemonic = "A Neko (cat) curling its tail around a post ('ne')",
            exampleWord = "ねこ (neko · cat)",
            strokes = listOf(
                s(0.32f to 0.14f, 0.32f to 0.86f),
                s(0.16f to 0.36f, 0.42f to 0.32f, 0.18f to 0.66f, 0.54f to 0.38f, 0.76f to 0.46f, 0.76f to 0.78f, 0.62f to 0.84f, 0.56f to 0.72f, 0.72f to 0.72f, 0.84f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "の", romaji = "no", row = "N",
            mnemonic = "A 'No' entry sign with a diagonal slash ('no')",
            exampleWord = "のむ (nomu · drink)",
            strokes = listOf(
                s(0.52f to 0.24f, 0.46f to 0.62f, 0.28f to 0.78f, 0.18f to 0.58f, 0.30f to 0.30f, 0.58f to 0.22f, 0.80f to 0.40f, 0.78f to 0.70f, 0.54f to 0.86f),
            ),
        ),

        // H-row (は行)
        ScriptGlyph(
            char = "は", romaji = "ha", row = "H",
            mnemonic = "A capital H + small 'a' laughing 'Ha!'",
            exampleWord = "はな (hana · flower)",
            strokes = listOf(
                s(0.22f to 0.18f, 0.18f to 0.56f, 0.24f to 0.82f, 0.30f to 0.72f),
                s(0.46f to 0.34f, 0.82f to 0.32f),
                s(0.68f to 0.16f, 0.68f to 0.78f, 0.50f to 0.82f, 0.46f to 0.68f, 0.64f to 0.68f, 0.84f to 0.78f),
            ),
        ),
        ScriptGlyph(
            char = "ひ", romaji = "hi", row = "H",
            mnemonic = "A big smiling mouth giggling 'Hee-hee!'",
            exampleWord = "ひと (hito · person)",
            strokes = listOf(
                s(0.18f to 0.28f, 0.38f to 0.22f, 0.24f to 0.58f, 0.32f to 0.82f, 0.56f to 0.80f, 0.68f to 0.56f, 0.64f to 0.28f, 0.84f to 0.58f),
            ),
        ),
        ScriptGlyph(
            char = "ふ", romaji = "fu", row = "H",
            mnemonic = "Mount Fuji with snow clouds on either side ('fu')",
            exampleWord = "ふゆ (fuyu · winter)",
            strokes = listOf(
                s(0.44f to 0.14f, 0.56f to 0.22f),
                s(0.44f to 0.38f, 0.58f to 0.56f, 0.54f to 0.80f, 0.42f to 0.76f),
                s(0.22f to 0.58f, 0.18f to 0.78f),
                s(0.76f to 0.54f, 0.84f to 0.74f),
            ),
        ),
        ScriptGlyph(
            char = "へ", romaji = "he", row = "H",
            mnemonic = "Pointing up to Heaven like a mountain peak ('he')",
            exampleWord = "へや (heya · room)",
            strokes = listOf(
                s(0.16f to 0.58f, 0.38f to 0.34f, 0.84f to 0.72f),
            ),
        ),
        ScriptGlyph(
            char = "ほ", romaji = "ho", row = "H",
            mnemonic = "Like は wearing a hat — 'Ho ho ho!'",
            exampleWord = "ほし (hoshi · star)",
            strokes = listOf(
                s(0.22f to 0.18f, 0.18f to 0.56f, 0.24f to 0.82f),
                s(0.46f to 0.24f, 0.80f to 0.22f),
                s(0.46f to 0.46f, 0.80f to 0.44f),
                s(0.64f to 0.24f, 0.64f to 0.78f, 0.48f to 0.82f, 0.46f to 0.68f, 0.64f to 0.68f, 0.84f to 0.78f),
            ),
        ),

        // M-row (ま行)
        ScriptGlyph(
            char = "ま", romaji = "ma", row = "M",
            mnemonic = "A ship's Mast with two crossbars ('ma')",
            exampleWord = "まち (machi · town)",
            strokes = listOf(
                s(0.24f to 0.28f, 0.76f to 0.26f),
                s(0.26f to 0.48f, 0.74f to 0.46f),
                s(0.52f to 0.12f, 0.52f to 0.78f, 0.34f to 0.82f, 0.32f to 0.68f, 0.52f to 0.68f, 0.76f to 0.78f),
            ),
        ),
        ScriptGlyph(
            char = "み", romaji = "mi", row = "M",
            mnemonic = "Looks like 21 — 'Who just turned 21? Me!' ('mi')",
            exampleWord = "みず (mizu · water)",
            strokes = listOf(
                s(0.28f to 0.22f, 0.56f to 0.20f, 0.42f to 0.66f, 0.24f to 0.78f, 0.20f to 0.62f, 0.46f to 0.54f, 0.82f to 0.62f),
                s(0.76f to 0.42f, 0.70f to 0.68f, 0.58f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "む", romaji = "mu", row = "M",
            mnemonic = "A cow's snout going 'Mooo!' ('mu')",
            exampleWord = "むし (mushi · insect)",
            strokes = listOf(
                s(0.20f to 0.30f, 0.54f to 0.28f),
                s(0.38f to 0.14f, 0.38f to 0.64f, 0.26f to 0.66f, 0.24f to 0.52f, 0.38f to 0.52f, 0.36f to 0.80f, 0.58f to 0.84f, 0.78f to 0.78f, 0.78f to 0.60f),
                s(0.70f to 0.24f, 0.84f to 0.36f),
            ),
        ),
        ScriptGlyph(
            char = "め", romaji = "me", row = "M",
            mnemonic = "A Mess of noodles (no tail loop like ぬ) ('me')",
            exampleWord = "め (me · eye)",
            strokes = listOf(
                s(0.30f to 0.22f, 0.36f to 0.58f, 0.48f to 0.76f),
                s(0.60f to 0.20f, 0.46f to 0.66f, 0.24f to 0.76f, 0.20f to 0.56f, 0.48f to 0.40f, 0.78f to 0.48f, 0.80f to 0.72f, 0.56f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "も", romaji = "mo", row = "M",
            mnemonic = "A fishhook with two worms to catch More ('mo')",
            exampleWord = "もり (mori · forest)",
            strokes = listOf(
                s(0.46f to 0.14f, 0.38f to 0.68f, 0.46f to 0.84f, 0.68f to 0.80f, 0.74f to 0.60f),
                s(0.24f to 0.34f, 0.68f to 0.32f),
                s(0.22f to 0.56f, 0.68f to 0.54f),
            ),
        ),

        // Y-row (や行)
        ScriptGlyph(
            char = "や", romaji = "ya", row = "Y",
            mnemonic = "A Yak's head with horns and beard ('ya')",
            exampleWord = "やま (yama · mountain)",
            strokes = listOf(
                s(0.18f to 0.48f, 0.56f to 0.30f, 0.80f to 0.42f, 0.76f to 0.62f, 0.58f to 0.62f),
                s(0.50f to 0.16f, 0.60f to 0.28f),
                s(0.30f to 0.24f, 0.40f to 0.58f, 0.50f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "ゆ", romaji = "yu", row = "Y",
            mnemonic = "A Unique fish swimming right ('yu')",
            exampleWord = "ゆき (yuki · snow)",
            strokes = listOf(
                s(0.24f to 0.24f, 0.22f to 0.72f, 0.38f to 0.44f, 0.66f to 0.34f, 0.82f to 0.50f, 0.74f to 0.74f, 0.46f to 0.74f),
                s(0.58f to 0.16f, 0.58f to 0.62f, 0.46f to 0.88f),
            ),
        ),
        ScriptGlyph(
            char = "よ", romaji = "yo", row = "Y",
            mnemonic = "A Yo-yo dangling from a finger ('yo')",
            exampleWord = "よる (yoru · night)",
            strokes = listOf(
                s(0.50f to 0.34f, 0.78f to 0.32f),
                s(0.48f to 0.14f, 0.48f to 0.78f, 0.30f to 0.82f, 0.26f to 0.68f, 0.48f to 0.66f, 0.78f to 0.78f),
            ),
        ),

        // R-row (ら行)
        ScriptGlyph(
            char = "ら", romaji = "ra", row = "R",
            mnemonic = "A Rabbit sitting with its ears up ('ra')",
            exampleWord = "らいねん (rainen · next year)",
            strokes = listOf(
                s(0.38f to 0.14f, 0.58f to 0.22f),
                s(0.34f to 0.32f, 0.30f to 0.60f, 0.58f to 0.48f, 0.74f to 0.62f, 0.66f to 0.80f, 0.38f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "り", romaji = "ri", row = "R",
            mnemonic = "Two tall Reeds bending in a river ('ri')",
            exampleWord = "りんご (ringo · apple)",
            strokes = listOf(
                s(0.30f to 0.20f, 0.28f to 0.58f, 0.36f to 0.48f),
                s(0.68f to 0.18f, 0.70f to 0.58f, 0.54f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "る", romaji = "ru", row = "R",
            mnemonic = "A 3 holding a Ruby in its loop ('ru')",
            exampleWord = "るす (rusu · away from home)",
            strokes = listOf(
                s(0.30f to 0.18f, 0.66f to 0.16f, 0.28f to 0.50f, 0.62f to 0.46f, 0.78f to 0.62f, 0.70f to 0.82f, 0.44f to 0.84f, 0.38f to 0.72f, 0.54f to 0.72f, 0.64f to 0.82f),
            ),
        ),
        ScriptGlyph(
            char = "れ", romaji = "re", row = "R",
            mnemonic = "Reaching outward at the end like a runner ('re')",
            exampleWord = "れきし (rekishi · history)",
            strokes = listOf(
                s(0.34f to 0.14f, 0.34f to 0.86f),
                s(0.18f to 0.36f, 0.44f to 0.32f, 0.20f to 0.66f, 0.58f to 0.36f, 0.74f to 0.44f, 0.68f to 0.78f, 0.84f to 0.80f),
            ),
        ),
        ScriptGlyph(
            char = "ろ", romaji = "ro", row = "R",
            mnemonic = "Like る without the ruby — got Robbed ('ro')",
            exampleWord = "ろく (roku · six)",
            strokes = listOf(
                s(0.30f to 0.18f, 0.66f to 0.16f, 0.28f to 0.50f, 0.64f to 0.46f, 0.78f to 0.62f, 0.68f to 0.80f, 0.38f to 0.86f),
            ),
        ),

        // W-row & N (わ行)
        ScriptGlyph(
            char = "わ", romaji = "wa", row = "W",
            mnemonic = "A Wasp with a big round belly ('wa')",
            exampleWord = "わたし (watashi · I / me)",
            strokes = listOf(
                s(0.34f to 0.14f, 0.34f to 0.86f),
                s(0.18f to 0.36f, 0.44f to 0.32f, 0.20f to 0.66f, 0.58f to 0.36f, 0.78f to 0.50f, 0.76f to 0.74f, 0.54f to 0.86f),
            ),
        ),
        ScriptGlyph(
            char = "を", romaji = "wo", row = "W",
            mnemonic = "A cheerleader yelling 'Whoa!' doing a split ('wo')",
            exampleWord = "を (o · object particle)",
            strokes = listOf(
                s(0.24f to 0.26f, 0.72f to 0.24f),
                s(0.46f to 0.12f, 0.34f to 0.48f, 0.54f to 0.44f, 0.60f to 0.68f),
                s(0.76f to 0.46f, 0.36f to 0.64f, 0.32f to 0.80f, 0.68f to 0.84f),
            ),
        ),
        ScriptGlyph(
            char = "ん", romaji = "n", row = "W",
            mnemonic = "Looks just like a cursive lowercase 'n'",
            exampleWord = "ほん (hon · book)",
            strokes = listOf(
                s(0.54f to 0.16f, 0.36f to 0.54f, 0.20f to 0.82f, 0.44f to 0.54f, 0.58f to 0.56f, 0.62f to 0.78f, 0.82f to 0.76f),
            ),
        ),
    )

    /**
     * Classic 5-column Gojūon grid rows (with nulls for empty Y/W slots) for the reference chart.
     */
    val gojuonRows: List<Pair<String, List<ScriptGlyph?>>> by lazy {
        val map = byChar
        listOf(
            "A" to listOf(map["あ"], map["い"], map["う"], map["え"], map["お"]),
            "K" to listOf(map["か"], map["き"], map["く"], map["け"], map["こ"]),
            "S" to listOf(map["さ"], map["し"], map["す"], map["せ"], map["そ"]),
            "T" to listOf(map["た"], map["ち"], map["つ"], map["て"], map["と"]),
            "N" to listOf(map["な"], map["に"], map["ぬ"], map["ね"], map["の"]),
            "H" to listOf(map["は"], map["ひ"], map["ふ"], map["へ"], map["ほ"]),
            "M" to listOf(map["ま"], map["み"], map["む"], map["め"], map["も"]),
            "Y" to listOf(map["や"], null, map["ゆ"], null, map["よ"]),
            "R" to listOf(map["ら"], map["り"], map["る"], map["れ"], map["ろ"]),
            "W" to listOf(map["わ"], null, map["ん"], null, map["を"]),
        )
    }

    private val byChar: Map<String, ScriptGlyph> = all.associateBy { it.char }

    fun findByChar(char: String): ScriptGlyph? = byChar[char]

    /**
     * Resolves the Hiragana symbol for an app: uses the user's explicit binding if set,
     * otherwise deterministically picks a phonetic match (e.g. Camera -> か, Messages -> め)
     * so every Frequented app immediately has a sensible symbol to trace.
     */
    fun resolveGlyphForApp(
        app: AppEntry,
        explicitKanaByAppKey: Map<String, String>,
    ): ScriptGlyph {
        explicitKanaByAppKey[app.componentKey]?.let { ch ->
            byChar[ch]?.let { return it }
        }
        val mnemonic = mnemonicCandidatesFor(app.displayLabel)
            .firstOrNull { byChar.containsKey(it) }
        if (mnemonic != null) {
            byChar[mnemonic]?.let { return it }
        }
        val idx = (app.packageName.hashCode() and Int.MAX_VALUE) % all.size
        return all[idx]
    }

    /**
     * Suggests mnemonic Hiragana bindings for visible apps based on their starting sound
     * (e.g., Camera -> か, Messages -> め, Spotify -> す, Obsidian -> お, YouTube -> ゆ).
     * Never overwrites existing user bindings.
     */
    fun suggestMnemonicBindings(
        apps: List<AppEntry>,
        existingBindings: Map<String, String>,
        maxSuggestions: Int = 10,
    ): Map<String, String> {
        val result = existingBindings.toMutableMap()
        val usedApps = result.values.toMutableSet()
        val prioritized = apps
            .filterNot { it.isHidden }
            .sortedWith(compareByDescending<AppEntry> { it.isPinned }.thenBy { it.displayLabel.lowercase() })

        var added = 0
        for (app in prioritized) {
            if (added >= maxSuggestions) break
            if (app.componentKey in usedApps) continue

            val candidateChars = mnemonicCandidatesFor(app.displayLabel)
            val chosen = candidateChars.firstOrNull { it !in result && byChar.containsKey(it) } ?: continue
            result[chosen] = app.componentKey
            usedApps += app.componentKey
            added++
        }
        return result
    }

    internal fun mnemonicCandidatesFor(label: String): List<String> {
        val clean = label.trim().lowercase()
        if (clean.isEmpty()) return emptyList()

        val prefix2 = clean.take(2)
        val exactSyllable = when (prefix2) {
            "ka", "ca" -> listOf("か")
            "ki" -> listOf("き")
            "ku", "cu" -> listOf("く")
            "ke", "ce" -> listOf("け")
            "ko", "co" -> listOf("こ")
            "sa" -> listOf("さ")
            "si", "sh" -> listOf("し")
            "su", "sp", "sn" -> listOf("す", "さ")
            "se" -> listOf("せ")
            "so" -> listOf("そ")
            "ta" -> listOf("た")
            "ti", "ch" -> listOf("ち")
            "tu", "ts" -> listOf("つ")
            "te" -> listOf("て")
            "to" -> listOf("と")
            "na" -> listOf("な")
            "ni" -> listOf("に")
            "nu" -> listOf("ぬ")
            "ne" -> listOf("ね")
            "no" -> listOf("の")
            "ha" -> listOf("は")
            "hi" -> listOf("ひ")
            "fu", "hu" -> listOf("ふ")
            "he" -> listOf("へ")
            "ho" -> listOf("ほ")
            "ma" -> listOf("ま")
            "mi" -> listOf("み")
            "mu" -> listOf("む")
            "me" -> listOf("め")
            "mo" -> listOf("も")
            "ya" -> listOf("や")
            "yu", "yo" -> if (prefix2 == "yu") listOf("ゆ") else listOf("よ", "ゆ")
            "ra" -> listOf("ら")
            "ri" -> listOf("り")
            "ru" -> listOf("る")
            "re" -> listOf("れ")
            "ro" -> listOf("ろ")
            "wa" -> listOf("わ")
            else -> emptyList()
        }

        val initialFallback = when (clean.first()) {
            'a' -> listOf("あ")
            'i' -> listOf("い")
            'u' -> listOf("う")
            'e' -> listOf("え")
            'o' -> listOf("お")
            'k', 'c', 'g', 'q' -> listOf("か", "き", "く", "け", "こ")
            's', 'z' -> listOf("さ", "し", "す", "せ", "そ")
            't', 'd' -> listOf("た", "ち", "つ", "て", "と")
            'n' -> listOf("な", "に", "ぬ", "ね", "の", "ん")
            'h', 'f', 'p', 'b' -> listOf("は", "ひ", "ふ", "へ", "ほ")
            'm' -> listOf("ま", "み", "む", "め", "も")
            'y' -> listOf("や", "ゆ", "よ")
            'r', 'l' -> listOf("ら", "り", "る", "れ", "ろ")
            'w', 'v' -> listOf("わ", "を")
            else -> emptyList()
        }

        return (exactSyllable + initialFallback).distinct()
    }
}
