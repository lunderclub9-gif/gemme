package com.example.game

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Generates crisp, authentic 16-bit pixel-art sprite ImageBitmaps once at startup.
 * Rendered with FilterQuality.None for razor-sharp pixels and zero runtime allocation.
 */
class PixelSprites {
    val playerIdle: ImageBitmap
    val playerRun: List<ImageBitmap>
    val playerJump: ImageBitmap
    val playerCrouch: ImageBitmap
    val playerDead: ImageBitmap

    val scorpionFrames: List<ImageBitmap>
    val scorpionFlash: ImageBitmap

    val batFrames: List<ImageBitmap>
    val batFlash: ImageBitmap

    val stalkerFrames: List<ImageBitmap>
    val stalkerFlash: ImageBitmap
    val bruteFrames: List<ImageBitmap>
    val bruteFlash: ImageBitmap
    val spitterFrames: List<ImageBitmap>
    val spitterFlash: ImageBitmap
    val eliteFrames: List<ImageBitmap>
    val eliteFlash: ImageBitmap
    val bossFrames: List<ImageBitmap>
    val bossFlash: ImageBitmap

    val cactus: ImageBitmap
    val ruinPillar: ImageBitmap
    val warnSign: ImageBitmap
    val scrapCrate: ImageBitmap
    val lampPost: ImageBitmap
    val barricade: ImageBitmap
    val consoleProp: ImageBitmap
    val iceSpire: ImageBitmap
    val riftCrystal: ImageBitmap
    val wreck: ImageBitmap
    val medkit: ImageBitmap
    val riftShard: ImageBitmap
    val evidenceChip: ImageBitmap
    val escortVehicle: ImageBitmap
    val groundTile: ImageBitmap

    /** Close-up portrait of Elias Voss for the opening cinematic. Same palette as the in-game sprite. */
    val eliasPortrait: ImageBitmap

    init {
        val playerPalette = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF140D1B.toInt(), // outline
            'B' to 0xFF285B8E.toInt(), // tactical coat
            'b' to 0xFF1B3C61.toInt(), // coat shadow
            'C' to 0xFF24F0FF.toInt(), // cyan visor
            'c' to 0xFF0FA2B8.toInt(), // visor shade
            'S' to 0xFFD99B62.toInt(), // desert armor / tan
            's' to 0xFF9C6034.toInt(), // tan shadow
            'G' to 0xFF8A95A5.toInt(), // gun steel
            'g' to 0xFF475060.toInt(), // gun dark
            'R' to 0xFFE84A3C.toInt(), // bandana crimson
            'r' to 0xFF9E2620.toInt(), // bandana shadow
            'A' to 0xFFFFB627.toInt(), // brass / gold trim
            'W' to 0xFFFFF8EE.toInt(), // highlight
        )

        playerIdle = bakeSprite(
            listOf(
                ".....KKKKKK.....",
                "....KSSSSSSK....",
                "...KSSWWWWSSK...",
                "...KSKCCCCKSSK..",
                "...KSKccWWKSSK..",
                "...KSSKKKKSSK...",
                "..KRRRRRRRRRK...",
                ".KrRKKBBBBKK....",
                "....KBBAAABBK...",
                "...KBBBBbBBGGGK.",
                "...KbbBKBbBgGGWK",
                "...KBBbKbbBKKgK.",
                "....KBBBBBBK....",
                "....KbbKKbbK....",
                "....KSsK.KSsK...",
                "...KSSSSKKSSSK..",
                "...KKKKKKKKKKK..",
            ),
            playerPalette,
        )

        playerRun = listOf(
            bakeSprite(
                listOf(
                    ".....KKKKKK.....",
                    "....KSSSSSSK....",
                    "...KSSWWWWSSK...",
                    "...KSKCCCCKSSK..",
                    "...KSKccWWKSSK..",
                    "...KSSKKKKSSK...",
                    ".KRRRRRRRRRRK...",
                    "KrR.KBBAAABBK...",
                    "....KBBBBbBGGGK.",
                    "...KBBbKBbBgGGWK",
                    "...KbbBKKbbKKgK.",
                    "...KBBBBBBK.....",
                    "..KSsK..KSsK....",
                    ".KSSSK...KSSK...",
                    ".KKKK.....KKKK..",
                    "................",
                    "................",
                ),
                playerPalette,
            ),
            bakeSprite(
                listOf(
                    ".....KKKKKK.....",
                    "....KSSSSSSK....",
                    "...KSSWWWWSSK...",
                    "...KSKCCCCKSSK..",
                    "...KSKccWWKSSK..",
                    "...KSSKKKKSSK...",
                    "..KRRRRRRRRRK...",
                    ".KrRKBBAAABBK...",
                    "....KBBBBbBGGGK.",
                    "....KBBKBbBgGGWK",
                    "....KbbKKbbKKgK.",
                    "....KBBBBBBK....",
                    "....KSsKKsSK....",
                    "....KSSKKSSK....",
                    "....KKKKKKKK....",
                    "................",
                    "................",
                ),
                playerPalette,
            ),
            bakeSprite(
                listOf(
                    ".....KKKKKK.....",
                    "....KSSSSSSK....",
                    "...KSSWWWWSSK...",
                    "...KSKCCCCKSSK..",
                    "...KSKccWWKSSK..",
                    "...KSSKKKKSSK...",
                    ".KRRRRRRRRRRK...",
                    ".rR.KBBAAABBK...",
                    "....KBBBBbBGGGK.",
                    "...KBBbKBbBgGGWK",
                    "...KbbBKKbbKKgK.",
                    "...KBBBBBBK.....",
                    "...KSsK.KSsK....",
                    "..KSSK...KSSSK..",
                    "..KKKK....KKKK..",
                    "................",
                    "................",
                ),
                playerPalette,
            ),
            bakeSprite(
                listOf(
                    ".....KKKKKK.....",
                    "....KSSSSSSK....",
                    "...KSSWWWWSSK...",
                    "...KSKCCCCKSSK..",
                    "...KSKccWWKSSK..",
                    "...KSSKKKKSSK...",
                    "..KRRRRRRRRRK...",
                    "KrR.KBBAAABBK...",
                    "....KBBBBbBGGGK.",
                    "....KBBKBbBgGGWK",
                    "....KbbKKbbKKgK.",
                    "....KBBBBBBK....",
                    "....KbbKKbbK....",
                    "....KSsKKsSK....",
                    "...KSSSKKSSSK...",
                    "...KKKKKKKKKK...",
                    "................",
                ),
                playerPalette,
            ),
        )

        playerJump = bakeSprite(
            listOf(
                ".....KKKKKK.....",
                "....KSSSSSSK....",
                "...KSSWWWWSSK...",
                "...KSKCCCCKSSK..",
                "...KSKccWWKSSK..",
                "...KSSKKKKSSK...",
                "..KRRRRRRRRRK...",
                ".KrRKBBAAABBK...",
                ".R..KBBBBbBGGGK.",
                "....KbbKBbBgGGWK",
                "...KBBBBbBBKKgK.",
                "...KbbKKBBBBK...",
                "..KSsK..KbbSK...",
                "..KKKK...KSSK...",
                "..........KKK...",
                "................",
                "................",
            ),
            playerPalette,
        )

        playerCrouch = bakeSprite(
            listOf(
                "................",
                "................",
                "................",
                ".....KKKKKK.....",
                "....KSSSSSSK....",
                "...KSSWWWWSSK...",
                "...KSKCCCCKSSK..",
                "...KSKccWWKSSK..",
                "..KRRRRRRRRRK...",
                ".KrRKBBAAABBGGGK",
                "....KBBBBbBgGGWK",
                "...KbbBKBbbKKgK.",
                "...KBBBBBBBBK...",
                "..KSSSKKKSSSK...",
                "..KKKKKKKKKKK...",
                "................",
                "................",
            ),
            playerPalette,
        )

        playerDead = bakeSprite(
            listOf(
                "................",
                "................",
                "................",
                "................",
                "................",
                "................",
                "................",
                "................",
                "..KKKK..KKK.....",
                ".KSSSKKBBBBKK...",
                "KSCCCKRBBbBASK..",
                "KSSSKRBBBBbSSSK.",
                ".KKKKKKKKKKKKKK.",
                "................",
                "................",
                "................",
                "................",
            ),
            playerPalette,
        )

        // Giant Scorpion (faces LEFT by default)
        val scorpPalette = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF140D1B.toInt(),
            'D' to 0xFF561D2C.toInt(), // dark carapace
            'R' to 0xFFA82F40.toInt(), // crimson shell
            'r' to 0xFFD94C4C.toInt(), // shell highlight
            'V' to 0xFF5CFF5C.toInt(), // venom glow
            'v' to 0xFF1EA834.toInt(), // venom shade
            'E' to 0xFFFFE066.toInt(), // eye
            'P' to 0xFF3A1624.toInt(), // leg dark
        )

        val scorpRows0 = listOf(
            "..............KKKK..",
            ".............KVVvvK.",
            "............KVVvKK..",
            "............KKrrK...",
            ".............KRRK...",
            "............KDRRK...",
            "......KKKKKKKRRK....",
            "..KK.KrrRRRRRDDK....",
            ".KRRKREERRRDRRRK....",
            "KRRK.KDDDDDDDDDK....",
            ".KK..KPPKPPKPPPK....",
            "....KP.K.PK.K.PK....",
            "....K..K.K..K..K....",
        )
        val scorpRows1 = listOf(
            ".............KKKK...",
            "............KVVvvK..",
            "...........KVVvKK...",
            "............KKrrK...",
            ".............KRRK...",
            "............KDRRK...",
            "......KKKKKKKRRK....",
            ".KK..KrrRRRRRDDK....",
            "KRRKKREERRRDRRRK....",
            ".KRRKKDDDDDDDDDK....",
            "..KK.KPPKPPKPPPK....",
            "...KP.K.K.PK.KP.K...",
            "...K..K.K.K..K..K...",
        )
        val scorpRows2 = listOf(
            "...............KKKK.",
            "..............KVVvvK",
            ".............KVVvKK.",
            ".............KKrrK..",
            "............KRRK....",
            "...........KDRRK....",
            "......KKKKKKKRRK....",
            "..KK.KrrRRRRRDDK....",
            ".KRRKREERRRDRRRK....",
            ".KDDKKDDDDDDDDDK....",
            "..KK.KPPKPPKPPPK....",
            ".....K.PK.KP.KP.K...",
            ".....K..K.K..K..K...",
        )
        scorpionFrames = listOf(
            bakeSprite(scorpRows0, scorpPalette),
            bakeSprite(scorpRows1, scorpPalette),
            bakeSprite(scorpRows2, scorpPalette),
        )
        scorpionFlash = bakeFlashSprite(scorpRows0)

        // Flying Mutant Bat
        val batPalette = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF140D1B.toInt(),
            'P' to 0xFF7B339E.toInt(), // wing purple
            'p' to 0xFF471C63.toInt(), // wing dark
            'M' to 0xFFC25AFF.toInt(), // membrane highlight
            'B' to 0xFF562354.toInt(), // body
            'E' to 0xFFFFB627.toInt(), // glowing amber eye
            'W' to 0xFFFFF8EE.toInt(), // fang
        )
        val batRows0 = listOf(
            "K..K........K..K",
            "KMPKK......KKPMK",
            "KMPPPK.KK.KPPPMK",
            ".KPPpKBKKBKpPPK.",
            "..KpPKEBBEKPpK..",
            "...KKKBBWBBKK...",
            "......KBBK......",
            ".......KK.......",
        )
        val batRows1 = listOf(
            "................",
            "................",
            "KK..KK.KK.KK..KK",
            "KMPPPKBKKBKPPPMK",
            ".KPPpKEBBEKpPPK.",
            "..KpPKBBWBBKpK..",
            "...KK.KBBK.KK...",
            ".......KK.......",
        )
        val batRows2 = listOf(
            ".......KK.......",
            "......KBBK......",
            ".....KEBBEK.....",
            "...KKKBBWBBKKK..",
            ".KPPpKBBBBKpPPK.",
            "KMPPPK.KK.KPPPMK",
            "KPPKK......KKPPK",
            "K..K........K..K",
        )
        batFrames = listOf(
            bakeSprite(batRows0, batPalette),
            bakeSprite(batRows1, batPalette),
            bakeSprite(batRows2, batPalette),
        )
        batFlash = bakeFlashSprite(batRows1)

        // Desert Props
        val propPalette = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF1A0F1D.toInt(),
            'G' to 0xFF3E7A47.toInt(),
            'g' to 0xFF285432.toInt(),
            'L' to 0xFF66B05A.toInt(),
            'S' to 0xFF8C5A3C.toInt(),
            's' to 0xFF5A3321.toInt(),
            'T' to 0xFFC78E60.toInt(),
            'A' to 0xFFFFB627.toInt(),
            'R' to 0xFF9C472B.toInt(),
            'M' to 0xFF6F7885.toInt(),
            'm' to 0xFF424A56.toInt(),
            'C' to 0xFF24F0FF.toInt(),
            'W' to 0xFFFFF8EE.toInt(),
            'H' to 0xFF5CFF5C.toInt(),
            'E' to 0xFFD92B4B.toInt(),
        )

        cactus = bakeSprite(
            listOf(
                ".....KKK.....",
                "....KLGGK....",
                ".KK.KLGgK....",
                "KLGK.KGGK.KK.",
                "KLgKKKGGKKLGK",
                ".KLGGGGGgKLgK",
                "..KKKGGgKLgK.",
                "....KLGGKKK..",
                "....KLGgK....",
                "....KLGGK....",
                "....KLGgK....",
                "...KKLGgKK...",
            ),
            propPalette,
        )

        ruinPillar = bakeSprite(
            listOf(
                "..KKKKKK..",
                ".KTTSSsSK.",
                ".KTTSSsSK.",
                "..KTSssK..",
                "..KTSssK..",
                "..KTSSsK..",
                "..KTSssK..",
                "..KTCSsK..",
                "..KTSssK..",
                ".KTTSSsSK.",
                "KTTTSSssSK",
                "KKKKKKKKKK",
            ),
            propPalette,
        )

        warnSign = bakeSprite(
            listOf(
                "..KKKKKKKK..",
                ".KAAAAAAAAK.",
                ".KAAKAAKAAK.",
                ".KAAKAAKAAK.",
                ".KAAAAAAAAK.",
                ".KAAKAAKAAK.",
                ".KAAAAAAAAK.",
                "..KKKKKKKK..",
                "....KMMK....",
                "....KMmK....",
                "....KMmK....",
                "...KMMmMK...",
            ),
            propPalette,
        )

        scrapCrate = bakeSprite(
            listOf(
                "KKKKKKKKKKKK",
                "KMMTTTTTTmMK",
                "KMTsSSSSstMK",
                "KMTSKSSKStMK",
                "KMTsSKKSstMK",
                "KMTSSKKSttMK",
                "KMTsSSSSstMK",
                "KmmTTTTTTmmK",
                "KKKKKKKKKKKK",
            ),
            propPalette,
        )

        medkit = bakeSprite(
            listOf(
                "..KKKKKKKK..",
                ".KWWWWWWWWK.",
                "KWWWHHWWWWWK",
                "KWWWHHWWWWWK",
                "KWHHHHHHHWWK",
                "KWHHHHHHHWWK",
                "KWWWHHWWWWWK",
                "KWWWHHWWWWWK",
                ".KWWWWWWWWK.",
                "..KKKKKKKK..",
            ),
            propPalette,
        )

        riftShard = bakeSprite(
            listOf(
                "....KK....",
                "...KWWK...",
                "..KWCCWK..",
                ".KWCWWCWK.",
                "KWCWWWWCWK",
                "KWCCCCCCWK",
                ".KWCWWCWK.",
                "..KWCCWK..",
                "...KCCK...",
                "....KK....",
            ),
            propPalette,
        )

        // ---- Extended enemy roster ----
        val beastPalette = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF140D1B.toInt(),
            'D' to 0xFF3A2A3A.toInt(),
            'R' to 0xFFD94C4C.toInt(),
            'r' to 0xFF8C2430.toInt(),
            'E' to 0xFFFFE066.toInt(),
            'W' to 0xFFFFF8EE.toInt(),
            'M' to 0xFF6A7486.toInt(),
            'm' to 0xFF3A4250.toInt(),
            'S' to 0xFFB89A84.toInt(),
            's' to 0xFF6E5646.toInt(),
            'G' to 0xFF5CFF5C.toInt(),
            'g' to 0xFF1EA834.toInt(),
            'A' to 0xFFA82F40.toInt(),
            'a' to 0xFF6E1E2C.toInt(),
            'C' to 0xFF24F0FF.toInt(),
        )

        val stalker0 = listOf(
            "..KK......KK....",
            ".KRRK....KRRK...",
            ".KRDKK..KKDRK...",
            "..KDRK..KRKDK...",
            "..KDRRKKRRDK....",
            ".KKDDDDDDDDKK...",
            "KDRKDDRRDDRKDK..",
            "KDKK.KRRK.KDKK..",
            "KK...KDDK...KK..",
            "......KK........",
        )
        val stalker1 = listOf(
            "..KK........KK..",
            ".KRRK......KRRK.",
            ".KRDK......KDRK.",
            "..KDKK....KKDK..",
            "..KDRRKKKKRRDK..",
            ".KKDDDDDDDDDDKK.",
            "KDRKDDRRDDRKDK..",
            "KDK.KRRRRK.KDK..",
            "KK..KDDDDK..KK..",
            ".....KKKK.......",
        )
        stalkerFrames = listOf(bakeSprite(stalker0, beastPalette), bakeSprite(stalker1, beastPalette))
        stalkerFlash = bakeFlashSprite(stalker0)

        val brute0 = listOf(
            "......KKKKKK......",
            ".....KMMMMMMK.....",
            "....KMMmmmmMMK....",
            "....KMKEEEEKMK....",
            "....KMMKKKKMMK....",
            ".KKKMMSSSSSSMMKKK.",
            "KMMKMMRRRRRRMMKMMK",
            "KMmKMSSSSSSSSKMmK.",
            "KmmKMMRRRRRRMMKmmK",
            ".KK.KMMmmmMMK.KK..",
            "....KMMMKMMMK.....",
            "....KMMK.KMMK.....",
            "...KMMMK.KMMMK....",
            "..KMMMMK.KMMMMK...",
            "..KSSSK...KSSSK...",
            "..KKKK.....KKKK...",
        )
        val brute1 = listOf(
            "......KKKKKK......",
            ".....KMMMMMMK.....",
            "....KMMmmmmMMK....",
            "....KMKEEEEKMK....",
            "....KMMKKKKMMK....",
            ".KKKMMSSSSSSMMKKK.",
            "KMMKMMRRRRRRMMKMMK",
            "KMmKMSSSSSSSSKMmK.",
            "KmmKMMRRRRRRMMKmmK",
            ".KK.KMMmmmMMK.KK..",
            "....KMMMKMMMK.....",
            "...KMMMK.KMMMK....",
            "...KMMK...KMMK....",
            "..KMMMK...KMMMK...",
            "..KSSSK....KSSK...",
            "..KKKK.....KKKK...",
        )
        bruteFrames = listOf(bakeSprite(brute0, beastPalette), bakeSprite(brute1, beastPalette))
        bruteFlash = bakeFlashSprite(brute0)

        val spitter0 = listOf(
            "....KKKKK.....",
            "...KSSSSSK....",
            "..KSKWKKSSK...",
            "..KSKEEEKSK...",
            "..KSSSSSSSK...",
            ".KKSSGGGSSKK..",
            "KSSKSGGGKSKSSK",
            "KSsKGGGGGKssSK",
            "KssKSGGGSKsssK",
            ".KK.KGGGK.KK..",
            "....KSGKSK....",
            "....KSSSSK....",
            "....KSK.KSK...",
            "...KSSK.KSSK..",
            "...KKK...KKK..",
        )
        val spitter1 = listOf(
            "....KKKKK.....",
            "...KSSSSSK....",
            "..KSKWKKSSK...",
            "..KSKEEEKSK...",
            "..KSSSSSSSK...",
            ".KKSSGGGSSKK..",
            "KSSKSGGGKSKSSK",
            "KSsKGGGGGKssSK",
            "KssKSGGGSKsssK",
            ".KK.KGGGK.KK..",
            "....KSGKSK....",
            "....KSSSSK....",
            "...KSSK.KSK...",
            "..KSSK...KSSK.",
            "..KKK.....KKK.",
        )
        spitterFrames = listOf(bakeSprite(spitter0, beastPalette), bakeSprite(spitter1, beastPalette))
        spitterFlash = bakeFlashSprite(spitter0)

        val elite0 = listOf(
            "......KKKK......",
            ".....KAAAaK.....",
            "....KAAEEAAK....",
            "....KAAKKAAK....",
            "..KKKAAAAAAKKK..",
            ".KAAKARRRRAAKAAK",
            ".KaaKAAAAAAaKaaK",
            "..KK.KGGGGK.KK..",
            ".....KGWWGK.....",
            "....KGGWWGGK....",
            "....KGGWWGK.....",
            "....KKGWWGK.....",
            "....KAAKKAAK....",
            "....KaaK.KaaK...",
            "...KAAAK.KAAAK..",
            "...KaaK...KaaK..",
            "...KKK.....KKK..",
        )
        val elite1 = listOf(
            "......KKKK......",
            ".....KAAAaK.....",
            "....KAAEEAAK....",
            "....KAAKKAAK....",
            "..KKKAAAAAAKKK..",
            ".KAAKARRRRAAKAAK",
            ".KaaKAAAAAAaKaaK",
            "..KK.KGGGGK.KK..",
            ".....KGWWGK.....",
            "....KGGWWGGK....",
            "....KGGWWGK.....",
            "....KKGWWGK.....",
            "....KAAKKAAK....",
            "...KaaK.KaaK....",
            "...KAAAK.KAAAK..",
            "..KaaK.....KaaK.",
            "..KKK.......KKK.",
        )
        eliteFrames = listOf(bakeSprite(elite0, beastPalette), bakeSprite(elite1, beastPalette))
        eliteFlash = bakeFlashSprite(elite0)

        val boss0 = listOf(
            "......KKK......KKK......",
            ".....KSSSK....KSSSK.....",
            "....KSSSSSK..KSSSSSK....",
            ".....KSSSSKKKKSSSSK.....",
            ".....KMMMMMMMMMMMMK.....",
            "....KMMmmmmmmmmmmMMK....",
            "....KMMKEEEEEEEEKMMK....",
            "....KMMmKKKKKKKKmMMK....",
            "....KMMMMRRRRRRMMMMK....",
            "..KKKKMMmMMMMMMmMMMKKKK.",
            ".KMMMMMMmMCCCCCCMmMMMMMK",
            "KMMMMMMmMMCRRRRRCMMmMMMM",
            "KMMMMMMmMCCCCCCCCMmMMMMK",
            ".KMMMMMMmMCCCCCCMmMMMMK.",
            "..KKKKMMmMMMMMMmMMMKKK..",
            ".....KMMMKMMMMKMMMK.....",
            ".....KMMK.KMMK.KMMK.....",
            "....KMMMK.KMMK.KMMMK....",
            "...KMMMMK.KMMK.KMMMMK...",
            "...KMMMK..KMMK..KMMMK...",
            "..KMMMMK..KMMK..KMMMMK..",
            "..KSSSK...KSSK...KSSSK..",
            "..KKKK....KKKK....KKKK..",
        )
        val boss1 = listOf(
            "......KKK......KKK......",
            ".....KSSSK....KSSSK.....",
            "....KSSSSSK..KSSSSSK....",
            ".....KSSSSKKKKSSSSK.....",
            ".....KMMMMMMMMMMMMK.....",
            "....KMMmmmmmmmmmmMMK....",
            "....KMMKEEEEEEEEKMMK....",
            "....KMMmKKKKKKKKmMMK....",
            "....KMMMMRRRRRRMMMMK....",
            "..KKKKMMmMMMMMMmMMMKKKK.",
            ".KMMMMMMmMCCCCCCMmMMMMMK",
            "KMMMMMMmMMCRRRRRCMMmMMMM",
            "KMMMMMMmMCCCCCCCCMmMMMMK",
            ".KMMMMMMmMCCCCCCMmMMMMK.",
            "..KKKKMMmMMMMMMmMMMKKK..",
            ".....KMMMKMMMMKMMMK.....",
            ".....KMMK.KMMK.KMMK.....",
            "....KMMMK.KMMK.KMMMK....",
            "....KMMMK.KMMK.KMMMK....",
            "...KMMMMK.KMMK.KMMMMK...",
            "..KMMMMK..KMMK..KMMMMK..",
            "..KSSSK...KSSK...KSSSK..",
            "..KKKK....KKKK....KKKK..",
        )
        bossFrames = listOf(bakeSprite(boss0, beastPalette), bakeSprite(boss1, beastPalette))
        bossFlash = bakeFlashSprite(boss0)

        // ---- Extended environment props ----
        lampPost = bakeSprite(
            listOf(
                "..KCK..",
                ".KCCCK.",
                "..KMK..",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "...KMK.",
                "..KMMMK",
                "..KKKKK",
            ),
            propPalette,
        )
        barricade = bakeSprite(
            listOf(
                "KKKKKKKKKKKKKK",
                "KAAAAAAAAAAAAK",
                "KAAKAAKAAKAAAK",
                "KAAKAAKAAKAAAK",
                "KAAAAAAAAAAAAK",
                "KMMKKKKKKKKMMK",
                "KMMMMMMMMMMMMK",
                "KKKKKKKKKKKKKK",
            ),
            propPalette,
        )
        consoleProp = bakeSprite(
            listOf(
                ".KKKKKKKK.",
                "KMMMMMMMMK",
                "KCCCCCCCCK",
                "KCGGCCGGCK",
                "KCCCCCCCCK",
                "KMMMMMMMMK",
                "KmKmmmmKmK",
                "KmKmmmmKmK",
                "KmKmmmmKmK",
                "KKKKKKKKKK",
            ),
            propPalette,
        )
        iceSpire = bakeSprite(
            listOf(
                ".....KK.....",
                "....KWWK....",
                "....KWCK....",
                "...KWCCWK...",
                "...KCCCCK...",
                "..KWCCCCWK..",
                "..KWCCCCWK..",
                "..KCCCCCCK..",
                "..KCCCCCCK..",
                ".KWCCCCCCWK.",
                ".KWCCCCCCWK.",
                ".KCCCCCCCCK.",
                "KWCCCCCCCCWK",
                "KCCCCCCCCCCK",
                "KKKKKKKKKKKK",
            ),
            propPalette,
        )
        riftCrystal = bakeSprite(
            listOf(
                ".....KK.....",
                "....KPPK....",
                "...KPCCPK...",
                "...KPCCPK...",
                "..KPPCCPPK..",
                "..KPCCCCPK..",
                "..KPCCCCPK..",
                ".KPPCCCCPPK.",
                ".KPCCCCCCPK.",
                ".KPPCCCCPPK.",
                "KPPCCCCCCPPK",
                "KPCCCCCCCCPK",
                "KPPCCCCCCPPK",
                ".KKKKKKKKKK.",
            ),
            propPalette + mapOf('P' to 0xFFB35CFF.toInt()),
        )
        wreck = bakeSprite(
            listOf(
                ".....KKKKKKK......",
                "....KMMTTTTmK.....",
                "...KMTKTTKTmMK....",
                "..KMTtKTTKtTmMK...",
                ".KMMTTTTTTTTTTMK..",
                ".KmTTTTTTTTTTTmK..",
                "KmmTKKTTTTKKTTmmK.",
                "KmKK.KKTTKK.KKmmK.",
                "KK....KKKK....KKK.",
                ".....KMMMMK.......",
                ".....KKKKKK.......",
            ),
            propPalette,
        )
        evidenceChip = bakeSprite(
            listOf(
                "..KKKKKKKK..",
                ".KMMMMMMMMK.",
                "KMAACCCCAAmK",
                "KMAACCCCAAmK",
                "KMKKCCCCKKmK",
                "KMKKCCAACKmK",
                "KMAACCCCAAmK",
                "KMAACCCCAAmK",
                ".KMMMMMMMMK.",
                "..KKKKKKKK..",
            ),
            propPalette,
        )
        escortVehicle = bakeSprite(
            listOf(
                "..KKKKKKKKKKKKKKKK..",
                ".KMMMMMMMMMMMMMMmK.",
                "KMMCCCCMMCCCCMMMMmK",
                "KMMCCCCMMCCCCMAAMmK",
                "KMMCCCCMMCCCCMAAMmK",
                "KMMMMMMMMMMMMMMMMmK",
                "KMDDDDDDDDDDDDDDDmK",
                "KMMMMMMMMMMMMMMMMmK",
                ".KmmKKKKKKKKKKKKmmK.",
                "..KKKMMK....KMMKKK..",
                ".....KK......KK.....",
            ),
            propPalette,
        )

        // Elias Voss close-up portrait: 36 x 40 pixels, drawn at 4.6x in the cinematic.
        val portraitPalette = mapOf(
            '.' to 0x00000000,
            'K' to 0xFF140D1B.toInt(),
            'H' to 0xFFF0BE86.toInt(),
            'h' to 0xFFD99B62.toInt(),
            'd' to 0xFF9C6034.toInt(),
            'D' to 0xFF2A1A22.toInt(),
            'R' to 0xFFE84A3C.toInt(),
            'r' to 0xFF9E2620.toInt(),
            'V' to 0xFF24F0FF.toInt(),
            'v' to 0xFF0FA2B8.toInt(),
            'W' to 0xFFFFF8EE.toInt(),
            'S' to 0xFFD99B62.toInt(),
            's' to 0xFF9C6034.toInt(),
            'B' to 0xFF285B8E.toInt(),
            'b' to 0xFF1B3C61.toInt(),
            'G' to 0xFF8A95A5.toInt(),
            'g' to 0xFF475060.toInt(),
            'A' to 0xFFFFB627.toInt(),
        )
        eliasPortrait = bakeSprite(
            listOf(
                ".............KKKKKKKKKK.............",
                "..........KKKHHHHHHHHHHKKK..........",
                "........KKHHHHHHHHHHHHHHHHKK........",
                ".......KHHHHHhhhhhhhhHHHHHHK........",
                "......KHHHhhhhhhhhhhhhhhHHHK........",
                ".....KHHhhhdhhhhhhhhhhhdhhhHK.......",
                ".....KHhhhhdhhhhhhhhhhhhhdhhHK......",
                "....KHhhhhKRRRRRRRRRRRRRRKhhhHK.....",
                "....KHhhhKRRRRRRRRRRRRRRRRKhhhHK....",
                "....KHhhhKRRRRRRRRRRRRRRRRKhhhHK....",
                "....KHhhhKrRRRRRRRRRRRRRRrKhhhHK....",
                "....KddddKrRRRRRRRRRRRRRRrKddddK....",
                "...KHHhhhhKKKKKKKKKKKKKKKKhhhhHK....",
                "...KHHhhhhhKVVVVVVVVVVVVKhhhhhHK....",
                "...KHhhhhhhKVVWWVVVVVVVVKhhhhhhK....",
                "...KhhhhhhhKVVWWVVVVVVVVKhhhhhhhK...",
                "...KhhhhhhhKVVVVVVVVVVVVKhhhhhhhK...",
                "...KhhhhhhhKKVVVVVVVVVVKKhhhhhhhK...",
                "...KhhhhhhhKSSDDDDDDDDSSKhhhhhhK....",
                "....KhhhhhhKSSSSDDSSSSSSKhhhhhhK....",
                "....KhhhhhhKSSSSSSSSSSSSKhhhhhhK....",
                ".....KhhhhhKSSSDSSSSSSSSKhhhhhK.....",
                ".....KhhhhhKSSSSSDSSSSSSKhhhhhK.....",
                ".....KhhhhhKSSSSSSSSSSSSKhhhhhK.....",
                "......KhhhhKSDDDDDDDDDDSKhhhhK......",
                "......KhhhhKSSSSSSSSSSSSKhhhhK......",
                ".......KhhhKSSSSSSSSSSSSKhhhK.......",
                "........KddKSSSSSSSSSSSSKddK........",
                ".........KKKSSSSSSSSSSSSKKK.........",
                "...........KKssssssssssKK...........",
                ".........KKBBKKssssssKKBBKK.........",
                ".......KKBBBBBBKKKKKKBBBBBBKK.......",
                ".....KKBBBBbBBBBBBBBBBbBBBBBBKK.....",
                "...KKBBBBBbbBBBBBBBBBBbbBBBBBKK.....",
                "..KKBBBBBBbbbBBBBGGGGBBBBbbBBBBBKK..",
                ".KKBBBBBBbbbbBBBGAAAGBBBbbbbBBBBBBK.",
                "KBBBBBBbbbbbBBBGGGGGBBBbbbbbBBBBBBBK",
                "KbbbbbbbbbbbKKGGGGGGGKKbbbbbbbbbbbbK",
                "KbbbbbbbbbbbKKGGGGGGGGGKKbbbbbbbbbbK",
                "KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK",
            ),
            portraitPalette,
        )

        // Tileable sandstone desert floor block
        val groundPalette = mapOf(
            'A' to 0xFFF3C68F.toInt(), // sunlit crust
            'B' to 0xFFD98E4F.toInt(), // sandstone
            'C' to 0xFFB06233.toInt(), // warm ochre
            'D' to 0xFF8C4124.toInt(), // terracotta rock
            'E' to 0xFF5B251B.toInt(), // deep rust
            'F' to 0xFF31161C.toInt(), // bedrock dark
            'M' to 0xFF475060.toInt(), // buried scrap line
        )
        groundTile = bakeSprite(
            listOf(
                "AAAABAAABAAABAAA",
                "ABBBBBABBBBABBBB",
                "BCCCCBCCCCBCCCCB",
                "CCDCCCCDCCCCDCCC",
                "CDDDCDDDCCDDCDDD",
                "DDDCDDDEDDDCDDDD",
                "DDEDDDEDDDEDDDED",
                "EEDEEEDEEEDEEEDE",
                "EEEEEMMMMMMEEEEE",
                "EEEFFEFFFFEFFFEE",
                "EFFFFEFFFFEFFFFE",
                "FFFFFFFFFFFFFFFF",
            ),
            groundPalette,
        )
    }

    private fun bakeSprite(rows: List<String>, palette: Map<Char, Int>): ImageBitmap {
        val h = rows.size
        val w = rows.maxOf { it.length }
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            val row = rows[y]
            for (x in 0 until row.length) {
                pixels[y * w + x] = palette[row[x]] ?: 0
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
    }

    private fun bakeFlashSprite(rows: List<String>): ImageBitmap {
        val h = rows.size
        val w = rows.maxOf { it.length }
        val pixels = IntArray(w * h)
        val white = 0xFFFFFFFF.toInt()
        for (y in 0 until h) {
            val row = rows[y]
            for (x in 0 until row.length) {
                pixels[y * w + x] = if (row[x] != '.') white else 0
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
    }
}
