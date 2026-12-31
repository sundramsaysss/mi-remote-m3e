package com.m3e.miremote.data

import com.m3e.miremote.ir.IrEngine
import kotlin.math.abs

/**
 * Massive worldwide IR remote brand catalog (800+ brands across 21 categories)
 * spanning North America, Europe, UK, India, China, Japan, Korea, SE Asia, Middle East,
 * Australia, Latin America, and Africa.
 */
object RemoteCatalog {
    data class CategoryDef(
        val id: String,
        val name: String,
        val panelType: String,
        val tone: Int,
        val missingInMi: Boolean,
        val brands: List<String>
    )

    data class CodeSet(
        val name: String,
        val protocol: String,
        val address: Int,
        val keys: Map<String, Int>
    ) {
        fun cmd(key: String): Int = keys[key] ?: 0x00
    }

    private fun sorted(vararg items: String): List<String> =
        items.distinct().sortedWith(String.CASE_INSENSITIVE_ORDER)

    val CATEGORIES: List<CategoryDef> = listOf(
        CategoryDef("tv", "TV", "tv", 0, false, sorted(
            "Acer","Acerpure","Admiral","Aiko","Aiwa","Akai","Akira","Alba","AOC","Apex","Arçelik",
            "Aristona","Asano","Atec","Awa","Baird","Bang & Olufsen","Beko","BenQ","Blaupunkt",
            "BPL","Brandt","Bravia","Bush","Cello","Changhong","ChiQ","CloudWalker","Coby","Coocaa",
            "Corona","Crown","Curtis","Daewoo","Dell","Denver","Dick Smith","Digma","Dixon","Dyon",
            "Eco","Element","Emerson","Enox","Epson","ERGO","Esson","Fagor","Ferguson","Finlux",
            "Fujitsu","Funai","GE","GoldStar","Goodmans","Google TV","Gorenje","Gradiente","Grandin",
            "Grundig","Haier","Hannspree","Harper","Hisense","Hitachi","Horizont","Hypson","Hyundai",
            "iFFalcon","Infinix","Insignia","Intex","Invader","ITT","JTC","JVC","Kangaroo","Karbonn",
            "Kendo","Kodak","Kogan","Konka","Koryo","Kraft","KTC","LeTV","Lex","LG","Linsar","Lloyd",
            "Loewe","Lumio","Luxor","Magnavox","Manta","MarQ","Matsui","Medion","Meizu","Metz",
            "Mi / Xiaomi","Micromax","Mirai","Mitashi","Mitsubishi","Motorola","MTC","Nabo","NEC",
            "Next","Nobel","Nokia","Nordmende","OK","Olevia","Onida","OnePlus","Oppo","Orion","Packard Bell",
            "Panasonic","Philco","Philips","Pioneer","Polaroid","Polytron","Prestigio","Proline","Proscan",
            "Pye","QBell","RCA","Realme","Redmi","Roku TV","Rosen","Saba","Salora","Samsung","Sansui",
            "Sanyo","Sceptre","Schaub Lorenz","Schneider","Sega","Seg","Selecline","Sharp","Shinco","Siemens",
            "Sinotec","Skyworth","Smart Tech","Soniq","Sony","Strong","Sylvania","Targa","TCL","TD Systems",
            "Teac","TechniSat","Telefunken","Tesla","Thomson","Toshiba","Turbo-X","United","Vega","Vestel",
            "Videocon","ViewSonic","Vizio","Vox","Vu","Westinghouse","Weston","Wharfedale","Wybor","Zenith"
        )),
        CategoryDef("ac", "AC", "ac", 1, false, sorted(
            "Acson","Admiral","Aerotek","Airwell","Akai","Amana","Amcor","Amstrad","Arçelik","Argo",
            "Artel","AUX","Bajaj","Ballu","Beko","Blue Star","Blyss","Bosch","Carrier","Chigo","Chunlan",
            "Comfort-Aire","Comfee","Cooper&Hunter","Corona","Cruise","Daewoo","Daikin","Dantex","DeLonghi",
            "Dometic","Electra","Electrolux","Everwell","Fedders","Fisher","Frigidaire","Fujitsu","Galanz",
            "GE","General","General Electric","Godrej","Gorenje","Gree","Haier","Hisense","Hitachi","Homa",
            "Hyundai","IFB","Intex","Inventor","J&E","Johnson Controls","Kelvinator","Kenmore","Kenstar",
            "Klimaire","Koryo","Lennox","LG","Lloyd","MarQ","Matsushita","McQuay","Midea","Mitsubishi Electric",
            "Mitsubishi Heavy","Motorola","MrCool","National","NEC","Neoclima","O General","Olmo","Onida",
            "Orient","Panasonic","Philco","Philips","Pioneer","Realme","Redmi","Rheem","Rinnai","Rowenta",
            "Samsung","Sansui","Sanyo","Senville","Sharp","Shinco","Siemens","Sinclair","Smart","Sub-Zero",
            "Sunbeam","Tadiran","TCL","Toshiba","Toyotomi","Trane","Vestel","Videocon","Vistar","Vivax",
            "Voltas","Westinghouse","Whirlpool","White-Westinghouse","Xiaomi","York","Zanussi"
        )),
        CategoryDef("stb", "Set-top Box", "tv", 2, false, sorted(
            "ACT Digital","Airtel Digital TV","Altech","Arris","Asianet","Astound","AT&T U-verse","Bell Fibe",
            "Bell Satellite","BT TV","Bouygues","Canal+","Charter","Cisco","Claro","Comcast Xfinity","Cox",
            "d2h","DD Free Dish","DEN","Digicable","Digibox","DirecTV","Dish Network","Dish TV","DISH",
            "EE TV","Fastway","Fetch TV","Foxtel","Free","Freesat","Freeview","Frontier","Globo","GTPL",
            "Hathway","Humax","ICC","InCable","IndiHome","JioFiber","J:COM","KCCL","KPN","MagentaTV",
            "Manx","Meo","Melita","Motorola","Movistar","MultiChoice DSTV","Netgem","NOS","NXT Digital",
            "Optimum","Optus","Orange","PACE","Play","Reliance Big TV","Rogers","Sagemcom","Scientific Atlanta",
            "Shaw","SFR","Siti Cable","Sky DE","Sky IT","Sky NZ","Sky Q","Sky UK","Spectrum","StarHub",
            "Sun Direct","Tata Play","Tata Sky","Technicolor","Tele2","Telenet","Telia","Telus","TiVo",
            "TrueVisions","UPC","Verizon Fios","Videocon d2h","Virgin Media","Vodafone","Xfinity","YouView","Ziggo"
        )),
        CategoryDef("box", "Smart Box", "tv", 0, false, sorted(
            "Airtel Xstream","Amazon Fire TV (IR)","Android TV Box","Apple TV (IR)","Beelink","Bqeel",
            "Chromecast Box","Dune HD","Egreat","Enigma2","Fire TV Cube","Formuler","Google TV Streamer",
            "H96 Max","Homatics","Jio Set-Top","Kodi Box","MAG Box","Mecool","Mi Box","Mi TV Stick","Minix",
            "MXQ Pro","Nokia Streaming Box","Nvidia Shield","Onn Box","OSMC","Popcorn Hour","Roku","Roku Express",
            "Roku Ultra","Sony Bravia Box","T95","Tanix","TOX","Ugoos","WD TV","X96 Max","X96 Mini","Zidoo"
        )),
        CategoryDef("fan", "Fan", "fan", 1, false, sorted(
            "Activa","Almonard","Airmate","Atomberg","Bajaj","Bionaire","Casablanca","Crompton","Dreo",
            "Dyson","Emerson","Fanzart","Gree","Havells","Honeywell","Hunter","KDK","Khaitan","Koppel",
            "Kuhr","Kurlon","Lasko","Luminous","Midea","Minka-Aire","Mitsubishi","Orient","Orpat","Panasonic",
            "Pelonis","Polycab","Rowenta","Seville","Shark","Sharp","Surya","Standard","Superfan","TaoTronics",
            "Tatung","Toshiba","Usha","V-Guard","Vornado","Westinghouse","Xiaomi / Mi"
        )),
        CategoryDef("purifier", "Air Purifier", "fan", 2, false, sorted(
            "Airthereal","Bissell","Blueair","Boneco","Coway","Daikin","Dyson","Eureka Forbes","GermGuardian",
            "Havells","Homedics","Honeywell","IQAir","Kent","Levoit","LG","Medify","Mi / Xiaomi","Molekule",
            "Midea","Okaysou","Panasonic","Philips","Pure Enrichment","Rabbit Air","Realme","Samsung","Sharp",
            "SmartMi","Stadler Form","Winix"
        )),
        CategoryDef("projector", "Projector", "tv", 0, false, sorted(
            "Acer","Anker Nebula","Apeman","BenQ","BYINTEK","Casio","Christie","Dell","Egate","Eiki",
            "Epson","Formovie","Hitachi","InFocus","JMGO","JVC","LG","Mitsubishi","NEC","Optoma","Panasonic",
            "Philips","Portronics","Promethean","QKK","Ricoh","Samsung Freestyle","Sanyo","Sharp","Sony",
            "Toshiba","Vankyo","ViewSonic","Vivitek","Wanbo","XGIMI","Xiaomi","Yaber","Zebronics"
        )),
        CategoryDef("dvd", "DVD / Blu-ray", "media", 1, false, sorted(
            "Aiwa","Akai","Apex","BPL","Cambridge Audio","Coby","CyberHome","Daewoo","Denon","Emerson",
            "Funai","GE","Hitachi","Insignia","Intex","JVC","Kenwood","LG","Magnavox","Marantz","Memorex",
            "Mitashi","NEC","Onida","Onkyo","Oppo","Panasonic","Philips","Pioneer","RCA","Samsung","Sansui",
            "Sanyo","Sharp","Sony","Sylvania","TCL","TEAC","Thomson","Toshiba","Videocon","Yamaha","Zebronics","Zenith"
        )),
        CategoryDef("speaker", "Speakers", "media", 2, false, sorted(
            "Aiwa","Altec Lansing","Bang & Olufsen","Blaupunkt","boAt","Bose","Boult","Bowers & Wilkins",
            "Creative","Crossbeats","Denon","Edifier","F&D","Focal","Govee","Harman Kardon","Hisense","iBall",
            "Intex","JBL","JVC","KEF","Klipsch","LG","Logitech","Marshall","Mi Soundbar","Motorola","Nakamichi",
            "Noise","Onkyo","Panasonic","Philips","Polk Audio","Portronics","RCA","Roku","Samsung","Sennheiser",
            "Sonos","Sony","Soundcore","TCL","Vizio","Yamaha","Zebronics"
        )),
        CategoryDef("avr", "A/V Receiver", "media", 0, false, sorted(
            "Anthem","Arcam","Cambridge Audio","Denon","Emotiva","Harman Kardon","Integra","JVC","Kenwood",
            "Lexicon","Marantz","McIntosh","NAD","Nakamichi","Onkyo","Panasonic","Philips","Pioneer","Rotel",
            "Samsung","Sherwood","Sony","TEAC","Technics","Yamaha"
        )),
        CategoryDef("camera", "Camera", "camera", 1, false, sorted(
            "Blackmagic","Canon","Casio","DJI","Fujifilm","GoPro","Hasselblad","Insta360","Kodak","Leica",
            "Minolta","Nikon","Olympus / OM System","Panasonic Lumix","Pentax","Ricoh","Samsung","Sigma","Sony"
        )),
        CategoryDef("light", "LED / Light", "light", 2, false, sorted(
            "Bajaj","Crompton","Daybetter","Generic 24-key RGB","Generic 40-key RGB","Generic 44-key RGB",
            "Govee (IR)","Halonix","Havells","KSB","LIFX","Lumary","Magic Lighting","Mi / Yeelight","Minger",
            "Orient","Philips","Syska","TP-Link / Tapo","Wipro"
        )),
        CategoryDef("water_heater", "Water Heater", "heater", 0, false, sorted(
            "AO Smith","Ariston","Bajaj","Bosch","Crompton","Haier","Havells","Hindware","Jaquar","Midea",
            "Navien","Orient","Racold","Rheem","Rinnai","Usha","V-Guard","Venus"
        )),
        CategoryDef("iptv", "IPTV / Sat", "tv", 1, false, sorted(
            "Amiko","Condor","DD Free Dish","Dreambox","Edision","Formuler","Geant","GT Media","Humax",
            "MAG","Mediastar","Octagon","Openbox","Qviart","Solid","StarSat","StarTrack","Strong","TechniSat",
            "Tiger","Vu+","Zgemma"
        )),
        // 7 extra categories beyond Mi Remote
        CategoryDef("vacuum", "Robot Vacuum", "vacuum", 2, true, sorted(
            "Bagotte","Coredy","Deebot / Ecovacs","Dreame","Eufy","Eureka Forbes","Goovi","ILIFE",
            "iRobot Roomba","Kyvol","LG","Mi Vacuum","Midea","Narwal","Neato","Proscenic","Roborock",
            "Samsung","Shark","Viomi"
        )),
        CategoryDef("cooler", "Air Cooler", "fan", 0, true, sorted(
            "Bajaj","Crompton","Havells","Hindware","Honeywell","Kenstar","Khaitan","Maharaja","Midea",
            "Novamax","Orient","Ram","Symphony","Usha","V-Guard","Voltas"
        )),
        CategoryDef("room_heater", "Room Heater", "heater", 1, true, sorted(
            "Bajaj","DeLonghi","Dreo","Duraflame","Dyson","Govee","Havells","Honeywell","Lasko","Midea",
            "Morphy Richards","Orient","Orpat","Singer","Usha","Vornado"
        )),
        CategoryDef("plug", "Smart Plug", "plug", 2, true, sorted(
            "Anchor","Bajaj","Crompton","Generic 4-ch IR","Havells","Kasa","Legrand","Livolo","Qubo",
            "Schneider","Sonoff IR","Syska","Wipro"
        )),
        CategoryDef("monitor", "PC Monitor", "tv", 0, true, sorted(
            "Acer","AOC","ASUS","BenQ","Dell","Gigabyte","HP","Huawei","Lenovo","LG","MSI","Philips",
            "Samsung","Sony","ViewSonic","Xiaomi"
        )),
        CategoryDef("gaming", "Gaming / HTPC", "media", 1, true, sorted(
            "Apple TV (IR)","Kodi / HTPC","Nvidia Shield","Plex HTPC","PS2 / PS3 / PS4 Media",
            "Steam Deck Dock","Windows MCE","Xbox 360 / One / Series"
        )),
        CategoryDef("custom", "Custom Pronto", "custom", 2, true, listOf(
            "Custom DIY Remote", "Flipper / IRDB Import"
        ))
    )

    fun getCategory(id: String): CategoryDef =
        CATEGORIES.find { it.id == id } ?: CATEGORIES.first()

    fun getCodeSets(categoryId: String, brand: String?): List<CodeSet> {
        val b = brand?.lowercase() ?: ""
        val sets = mutableListOf<CodeSet>()

        if (categoryId == "ac") {
            val m48 = CodeSet("Midea / Coolix 48-bit (0xB2)", "MIDEA48", 0xB2, stdTvKeys())
            val mb9 = CodeSet("Midea 48-bit (0xB9 Window)", "MIDEA48_B9", 0xB9, stdTvKeys())
            val mb7 = CodeSet("Midea 48-bit (0xB7 Duct)", "MIDEA48_B7", 0xB7, stdTvKeys())
            val ma1 = CodeSet("Midea / Coolix (0xA1)", "MIDEA48_A1", 0xA1, stdTvKeys())
            val mlsb = CodeSet("Midea 48-bit LSB-first", "MIDEA48_LSB", 0xB2, stdTvKeys())
            val m24 = CodeSet("Midea / Coolix 24-bit", "MIDEA24", 0xB2, stdTvKeys())
            val m1x = CodeSet("Midea 48-bit Single Frame", "MIDEA48_1X", 0xB2, stdTvKeys())
            val m9k = CodeSet("Midea 48-bit (9000us)", "MIDEA48_9000", 0xB2, stdTvKeys())
            val mrg = CodeSet("Midea RG10 (Alt Temp)", "MIDEA_RG10", 0xB2, stdTvKeys())
            val cm2 = CodeSet("Coolix M2 48-bit", "COOLIX_M2", 0xB2, stdTvKeys())
            val c64 = CodeSet("Carrier / Midea 64-bit", "CARRIER64", 0x4D, stdTvKeys())
            val tosh = CodeSet("Toshiba 72-bit AC", "TOSHIBA_AC", 0xF2, stdTvKeys())
            val gyaw = CodeSet("Gree YAW1F 67-bit", "GREE67_YAW", 0x50, stdTvKeys())
            val gyan = CodeSet("Gree YAN1F 67-bit", "GREE67_YAN", 0x70, stdTvKeys())
            val lg28 = CodeSet("LG 28-bit AC", "LG28", 0x88, stdTvKeys())
            val sam = CodeSet("Samsung 112-bit AC", "SAMSUNG_AC", 0x02, stdTvKeys())
            val dkn = CodeSet("Daikin 128-bit AC", "DAIKIN_AC", 0x11, stdTvKeys())
            val mits = CodeSet("Mitsubishi 144-bit AC", "MITSUBISHI_AC", 0x23, stdTvKeys())
            val pana = CodeSet("Panasonic 64-bit AC", "PANASONIC_AC", 0x02, stdTvKeys())
            val haier = CodeSet("Haier 104-bit AC", "HAIER_AC", 0xA6, stdTvKeys())
            val hit = CodeSet("Hitachi 104-bit AC", "HITACHI_AC", 0x01, stdTvKeys())
            val whrl = CodeSet("Whirlpool 6th Sense", "WHIRLPOOL_AC", 0x83, stdTvKeys())
            val kelon = CodeSet("Hisense / Kelon 48-bit", "KELON_AC", 0x83, stdTvKeys())
            val aux = CodeSet("AUX 104-bit AC", "AUX_AC", 0xC3, stdTvKeys())
            val univ = CodeSet("Universal 48-bit AC", "AC_STD", 0x01, stdTvKeys())

            when {
                listOf("midea","carrier","comfee","electrolux","mrcool","senville","pioneer","beko","kenstar","koryo","inventor").any { b.contains(it) } ->
                    sets.addAll(listOf(m48, mrg, mb9, mb7, ma1, mlsb, m24, m1x, m9k, cm2, c64, tosh, gyaw, gyan, univ))
                b.contains("lg") -> sets.addAll(listOf(lg28, m48, gyaw, univ))
                b.contains("samsung") -> sets.addAll(listOf(sam, m48, gyaw, univ))
                b.contains("daikin") -> sets.addAll(listOf(dkn, m48, gyaw, univ))
                b.contains("mitsubishi") -> sets.addAll(listOf(mits, m48, gyaw, univ))
                b.contains("panasonic") -> sets.addAll(listOf(pana, m48, gyaw, univ))
                b.contains("haier") -> sets.addAll(listOf(haier, m48, gyaw, univ))
                b.contains("hitachi") -> sets.addAll(listOf(hit, m48, gyaw, univ))
                b.contains("whirlpool") -> sets.addAll(listOf(whrl, m48, gyaw, univ))
                b.contains("hisense") || b.contains("kelon") -> sets.addAll(listOf(kelon, m48, gyaw, univ))
                b.contains("aux") -> sets.addAll(listOf(aux, m48, gyaw, univ))
                b.contains("toshiba") -> sets.addAll(listOf(tosh, m48, c64, univ))
                listOf("gree","voltas","cooper","trane","york").any { b.contains(it) } ->
                    sets.addAll(listOf(gyaw, gyan, m48, mb9, c64, univ))
                else -> sets.addAll(listOf(m48, gyaw, gyan, lg28, sam, dkn, mits, pana, haier, hit, whrl, kelon, aux, c64, tosh, mb9, mrg, m24, univ))
            }
            return sets
        }

        when {
            b.contains("samsung") -> {
                sets.add(CodeSet("Samsung32 (Modern)", IrEngine.PROTO_SAMSUNG32, 0x07, samsungTvKeys()))
                sets.add(CodeSet("NEC (Legacy)", IrEngine.PROTO_NEC, 0x07, stdTvKeys()))
                sets.add(CodeSet("Samsung32 (Alt)", IrEngine.PROTO_SAMSUNG32, 0xE0, samsungTvKeys()))
            }
            b.contains("lg") -> {
                sets.add(CodeSet("LG NEC (Standard)", IrEngine.PROTO_NEC, 0x04, lgTvKeys()))
                sets.add(CodeSet("LG NEC (Alt)", IrEngine.PROTO_NEC, 0x20, lgTvKeys()))
                sets.add(CodeSet("LG NECext", IrEngine.PROTO_NEC_EXT, 0x20DF, lgTvKeys()))
            }
            b.contains("sony") -> {
                sets.add(CodeSet("Sony SIRC 12-bit", IrEngine.PROTO_SONY12, 0x01, sonyKeys()))
                sets.add(CodeSet("Sony SIRC 15-bit", IrEngine.PROTO_SONY15, 0x1A, sonyKeys()))
                sets.add(CodeSet("Sony SIRC 20-bit", IrEngine.PROTO_SONY20, 0x110, sonyKeys()))
            }
            b.contains("philips") -> {
                sets.add(CodeSet("Philips RC5", IrEngine.PROTO_RC5, 0x00, rc5Keys()))
                sets.add(CodeSet("Philips RC6", IrEngine.PROTO_RC6, 0x00, rc5Keys()))
                sets.add(CodeSet("Philips NEC", IrEngine.PROTO_NEC, 0x04, stdTvKeys()))
            }
            b.contains("panasonic") -> {
                sets.add(CodeSet("Panasonic Kaseikyo", IrEngine.PROTO_PANASONIC, 0x0001, panasonicKeys()))
                sets.add(CodeSet("Panasonic (Alt)", IrEngine.PROTO_PANASONIC, 0x0400, panasonicKeys()))
                sets.add(CodeSet("NEC Fallback", IrEngine.PROTO_NEC, 0x08, stdTvKeys()))
            }
            b.contains("jvc") -> {
                sets.add(CodeSet("JVC (Standard)", IrEngine.PROTO_JVC, 0x03, stdTvKeys()))
                sets.add(CodeSet("NEC Fallback", IrEngine.PROTO_NEC, 0x03, stdTvKeys()))
            }
            b.contains("mi") || b.contains("xiaomi") || b.contains("redmi") -> {
                sets.add(CodeSet("Xiaomi NEC", IrEngine.PROTO_NEC, 0x00, xiaomiKeys()))
                sets.add(CodeSet("Xiaomi NECext", IrEngine.PROTO_NEC_EXT, 0x40BF, stdTvKeys()))
                sets.add(CodeSet("Xiaomi Alt", IrEngine.PROTO_NEC, 0x04, stdTvKeys()))
            }
            categoryId == "fan" || categoryId == "cooler" || categoryId == "purifier" -> {
                sets.add(CodeSet("NEC A (0x00)", IrEngine.PROTO_NEC, 0x00, fanKeys()))
                sets.add(CodeSet("NEC B (0x02)", IrEngine.PROTO_NEC, 0x02, fanKeys()))
                sets.add(CodeSet("NEC C (0x08)", IrEngine.PROTO_NEC, 0x08, fanKeys()))
                sets.add(CodeSet("NECext (0x01FE)", IrEngine.PROTO_NEC_EXT, 0x01FE, fanKeys()))
            }
            categoryId == "light" -> {
                sets.add(CodeSet("RGB 24-Key (0x00)", IrEngine.PROTO_NEC, 0x00, rgbKeys()))
                sets.add(CodeSet("RGB 44-Key (0x00)", IrEngine.PROTO_NEC, 0x00, rgbKeys()))
                sets.add(CodeSet("RGB Alt (0xEF)", IrEngine.PROTO_NEC, 0xEF, rgbKeys()))
            }
            categoryId == "camera" -> {
                sets.add(CodeSet("Sony / DSLR SIRC", IrEngine.PROTO_SONY20, 0x1E3A, cameraKeys()))
                sets.add(CodeSet("NEC Shutter 1", IrEngine.PROTO_NEC, 0x04, cameraKeys()))
                sets.add(CodeSet("NEC Shutter 2", IrEngine.PROTO_NEC, 0x10, cameraKeys()))
            }
            categoryId == "vacuum" -> {
                sets.add(CodeSet("Vacuum NEC A", IrEngine.PROTO_NEC, 0x00, vacuumKeys()))
                sets.add(CodeSet("Vacuum NEC B", IrEngine.PROTO_NEC, 0x80, vacuumKeys()))
                sets.add(CodeSet("Vacuum NECext", IrEngine.PROTO_NEC_EXT, 0x12ED, vacuumKeys()))
            }
            categoryId == "plug" -> {
                sets.add(CodeSet("4-Ch IR Relay A", IrEngine.PROTO_NEC, 0x00, plugKeys()))
                sets.add(CodeSet("4-Ch IR Relay B", IrEngine.PROTO_NEC, 0x01, plugKeys()))
            }
            categoryId == "stb" || categoryId == "iptv" -> {
                val baseAddr = when { b.contains("tata") -> 0x0C; b.contains("airtel") -> 0x0A; else -> 0x01 }
                sets.add(CodeSet("STB NEC Primary", IrEngine.PROTO_NEC, baseAddr, stdTvKeys()))
                sets.add(CodeSet("STB NECext A", IrEngine.PROTO_NEC_EXT, 0x40BF, stdTvKeys()))
                sets.add(CodeSet("STB RC6 Alt", IrEngine.PROTO_RC6, 0x05, rc5Keys()))
                sets.add(CodeSet("STB NEC Alt", IrEngine.PROTO_NEC, 0x02, stdTvKeys()))
            }
            else -> {
                val seed = abs("$categoryId:$brand".hashCode()) and 0x3F
                sets.add(CodeSet("NEC Set 1 (0x${"%02X".format(seed)})", IrEngine.PROTO_NEC, seed, stdTvKeys()))
                sets.add(CodeSet("NEC Set 2 (0x04)", IrEngine.PROTO_NEC, 0x04, stdTvKeys()))
                sets.add(CodeSet("NECext (0x40BF)", IrEngine.PROTO_NEC_EXT, 0x40BF, stdTvKeys()))
                sets.add(CodeSet("Samsung32 Alt", IrEngine.PROTO_SAMSUNG32, 0x07, samsungTvKeys()))
                sets.add(CodeSet("Sony SIRC Alt", IrEngine.PROTO_SONY12, 0x01, sonyKeys()))
            }
        }
        return sets
    }

    private fun samsungTvKeys() = mapOf(
        "POWER" to 0x02, "MUTE" to 0x0F, "SOURCE" to 0x01, "HOME" to 0x79, "MENU" to 0x1A, "BACK" to 0x58,
        "VOL_UP" to 0x07, "VOL_DOWN" to 0x0B, "CH_UP" to 0x12, "CH_DOWN" to 0x10,
        "UP" to 0x60, "DOWN" to 0x61, "LEFT" to 0x65, "RIGHT" to 0x62, "OK" to 0x68,
        "PLAY" to 0x47, "PAUSE" to 0x4A, "STOP" to 0x46, "REW" to 0x45, "FF" to 0x48,
        "GUIDE" to 0x4F, "INFO" to 0x1F, "EXIT" to 0x2D, "RECALL" to 0x13, "SUB" to 0x25, "AUDIO" to 0x2B, "ASPECT" to 0x3E, "SLEEP" to 0x03,
        "RED" to 0x6C, "GREEN" to 0x14, "YELLOW" to 0x15, "BLUE" to 0x16,
        "0" to 0x11, "1" to 0x04, "2" to 0x05, "3" to 0x06, "4" to 0x08, "5" to 0x09, "6" to 0x0A, "7" to 0x0C, "8" to 0x0D, "9" to 0x0E
    )

    private fun lgTvKeys() = mapOf(
        "POWER" to 0x08, "MUTE" to 0x09, "SOURCE" to 0x0B, "HOME" to 0x7C, "MENU" to 0x43, "BACK" to 0x28,
        "VOL_UP" to 0x02, "VOL_DOWN" to 0x03, "CH_UP" to 0x00, "CH_DOWN" to 0x01,
        "UP" to 0x40, "DOWN" to 0x41, "LEFT" to 0x07, "RIGHT" to 0x06, "OK" to 0x44,
        "PLAY" to 0xB0, "PAUSE" to 0xBA, "STOP" to 0xB1, "REW" to 0x8F, "FF" to 0x8E,
        "GUIDE" to 0xAB, "INFO" to 0xAA, "EXIT" to 0x5B, "RECALL" to 0x1A, "SUB" to 0x39, "AUDIO" to 0x52, "ASPECT" to 0x79, "SLEEP" to 0x0E,
        "RED" to 0x72, "GREEN" to 0x71, "YELLOW" to 0x63, "BLUE" to 0x61,
        "0" to 0x10, "1" to 0x11, "2" to 0x12, "3" to 0x13, "4" to 0x14, "5" to 0x15, "6" to 0x16, "7" to 0x17, "8" to 0x18, "9" to 0x19
    )

    private fun sonyKeys() = mapOf(
        "POWER" to 0x15, "MUTE" to 0x14, "SOURCE" to 0x25, "HOME" to 0x60, "MENU" to 0x60, "BACK" to 0x62,
        "VOL_UP" to 0x12, "VOL_DOWN" to 0x13, "CH_UP" to 0x10, "CH_DOWN" to 0x11,
        "UP" to 0x74, "DOWN" to 0x75, "LEFT" to 0x34, "RIGHT" to 0x33, "OK" to 0x65,
        "PLAY" to 0x32, "PAUSE" to 0x39, "STOP" to 0x38, "REW" to 0x33, "FF" to 0x34,
        "GUIDE" to 0x5B, "INFO" to 0x3A, "EXIT" to 0x63, "RECALL" to 0x3B, "SUB" to 0x2E, "AUDIO" to 0x17, "ASPECT" to 0x3D, "SLEEP" to 0x36,
        "RED" to 0x26, "GREEN" to 0x27, "YELLOW" to 0x28, "BLUE" to 0x29,
        "0" to 0x09, "1" to 0x00, "2" to 0x01, "3" to 0x02, "4" to 0x03, "5" to 0x04, "6" to 0x05, "7" to 0x06, "8" to 0x07, "9" to 0x08
    )

    private fun rc5Keys() = mapOf(
        "POWER" to 0x0C, "MUTE" to 0x0D, "SOURCE" to 0x38, "HOME" to 0x29, "MENU" to 0x12, "BACK" to 0x0A,
        "VOL_UP" to 0x10, "VOL_DOWN" to 0x11, "CH_UP" to 0x20, "CH_DOWN" to 0x21,
        "UP" to 0x10, "DOWN" to 0x11, "LEFT" to 0x15, "RIGHT" to 0x16, "OK" to 0x17,
        "PLAY" to 0x35, "PAUSE" to 0x30, "STOP" to 0x36, "REW" to 0x32, "FF" to 0x34,
        "GUIDE" to 0x2F, "INFO" to 0x0F, "EXIT" to 0x0A, "RECALL" to 0x22, "SUB" to 0x3C, "AUDIO" to 0x23, "ASPECT" to 0x3E, "SLEEP" to 0x26,
        "0" to 0x00, "1" to 0x01, "2" to 0x02, "3" to 0x03, "4" to 0x04, "5" to 0x05, "6" to 0x06, "7" to 0x07, "8" to 0x08, "9" to 0x09
    )

    private fun panasonicKeys() = mapOf(
        "POWER" to 0x3D, "MUTE" to 0x32, "SOURCE" to 0x05, "HOME" to 0x16, "MENU" to 0x52, "BACK" to 0x2F,
        "VOL_UP" to 0x20, "VOL_DOWN" to 0x21, "CH_UP" to 0x34, "CH_DOWN" to 0x35,
        "UP" to 0x4A, "DOWN" to 0x4B, "LEFT" to 0x4E, "RIGHT" to 0x4F, "OK" to 0x49,
        "PLAY" to 0x0A, "PAUSE" to 0x06, "STOP" to 0x00, "REW" to 0x02, "FF" to 0x03,
        "GUIDE" to 0x45, "INFO" to 0x39, "EXIT" to 0x41, "RECALL" to 0x37, "SUB" to 0x43, "AUDIO" to 0x33, "ASPECT" to 0x47, "SLEEP" to 0x31,
        "0" to 0x19, "1" to 0x10, "2" to 0x11, "3" to 0x12, "4" to 0x13, "5" to 0x14, "6" to 0x15, "7" to 0x16, "8" to 0x17, "9" to 0x18
    )

    private fun xiaomiKeys() = mapOf(
        "POWER" to 0x01, "MUTE" to 0x02, "SOURCE" to 0x03, "HOME" to 0x04, "MENU" to 0x05, "BACK" to 0x06,
        "VOL_UP" to 0x0A, "VOL_DOWN" to 0x0B, "CH_UP" to 0x0C, "CH_DOWN" to 0x0D,
        "UP" to 0x11, "DOWN" to 0x12, "LEFT" to 0x13, "RIGHT" to 0x14, "OK" to 0x15,
        "PLAY" to 0x20, "PAUSE" to 0x21, "STOP" to 0x22, "REW" to 0x23, "FF" to 0x24,
        "GUIDE" to 0x25, "INFO" to 0x26, "EXIT" to 0x27, "RECALL" to 0x28, "SUB" to 0x29, "AUDIO" to 0x2A, "ASPECT" to 0x2B, "SLEEP" to 0x2C,
        "0" to 0x30, "1" to 0x31, "2" to 0x32, "3" to 0x33, "4" to 0x34, "5" to 0x35, "6" to 0x36, "7" to 0x37, "8" to 0x38, "9" to 0x39
    )

    private fun stdTvKeys() = mapOf(
        "POWER" to 0x12, "MUTE" to 0x0D, "SOURCE" to 0x40, "HOME" to 0x42, "MENU" to 0x43, "BACK" to 0x44,
        "VOL_UP" to 0x1A, "VOL_DOWN" to 0x1E, "CH_UP" to 0x1B, "CH_DOWN" to 0x1F,
        "UP" to 0x06, "DOWN" to 0x07, "LEFT" to 0x08, "RIGHT" to 0x09, "OK" to 0x0A,
        "PLAY" to 0x51, "PAUSE" to 0x52, "STOP" to 0x53, "REW" to 0x54, "FF" to 0x55,
        "GUIDE" to 0x57, "INFO" to 0x58, "EXIT" to 0x59, "RECALL" to 0x5A, "SUB" to 0x5B, "AUDIO" to 0x5C, "ASPECT" to 0x5D, "SLEEP" to 0x5E,
        "RED" to 0x60, "GREEN" to 0x61, "YELLOW" to 0x62, "BLUE" to 0x63,
        "0" to 0x00, "1" to 0x01, "2" to 0x02, "3" to 0x03, "4" to 0x04, "5" to 0x05, "6" to 0x0B, "7" to 0x0C, "8" to 0x0E, "9" to 0x0F,
        "EJECT" to 0x56, "BASS_UP" to 0x70, "BASS_DOWN" to 0x71, "EQ" to 0x72,
        "TEMP_UP" to 0x80, "TEMP_DOWN" to 0x81, "ECO" to 0x82, "BOOST" to 0x83, "TIMER" to 0x84,
        "FREEZE" to 0x85, "KEYSTONE_UP" to 0x86, "KEYSTONE_DOWN" to 0x87, "BLANK" to 0x88
    )

    private fun fanKeys() = mapOf(
        "POWER" to 0x01, "SPEED_UP" to 0x02, "SPEED_DOWN" to 0x03, "SWING" to 0x04, "HSWING" to 0x0B,
        "MODE" to 0x05, "TIMER" to 0x06, "LIGHT" to 0x07, "BOOST" to 0x08, "SLEEP" to 0x09, "ION" to 0x0A,
        "COOL" to 0x0C, "BREEZE" to 0x0D, "LOCK" to 0x0E, "RESET" to 0x0F,
        "1" to 0x11, "2" to 0x12, "3" to 0x13, "4" to 0x14, "5" to 0x15, "6" to 0x16
    )

    private fun rgbKeys() = mapOf(
        "BRIGHT_UP" to 0x00, "BRIGHT_DOWN" to 0x01, "OFF" to 0x02, "ON" to 0x03, "POWER" to 0x03,
        "R" to 0x04, "G" to 0x05, "B" to 0x06, "W" to 0x07,
        "C1" to 0x08, "C2" to 0x09, "C3" to 0x0A, "FLASH" to 0x0B,
        "C4" to 0x0C, "C5" to 0x0D, "C6" to 0x0E, "STROBE" to 0x0F,
        "C7" to 0x10, "C8" to 0x11, "C9" to 0x12, "FADE" to 0x13,
        "C10" to 0x14, "C11" to 0x15, "C12" to 0x16, "SMOOTH" to 0x17
    )

    private fun cameraKeys() = mapOf(
        "SHUTTER" to 0x2D, "POWER" to 0x2D, "DELAY2S" to 0x37, "DELAY10S" to 0x38, "RECORD" to 0x48,
        "ZOOM_IN" to 0x51, "ZOOM_OUT" to 0x52, "FOCUS" to 0x53, "MENU" to 0x54, "PLAYBACK" to 0x55, "BULB" to 0x56
    )

    private fun vacuumKeys() = mapOf(
        "POWER" to 0x01, "CLEAN" to 0x02, "DOCK" to 0x03, "SPOT" to 0x04, "EDGE" to 0x05,
        "UP" to 0x06, "DOWN" to 0x07, "LEFT" to 0x08, "RIGHT" to 0x09, "OK" to 0x0A, "SUCTION" to 0x0B, "SCHEDULE" to 0x0C
    )

    private fun plugKeys() = mapOf(
        "POWER" to 0x01, "CH1" to 0x02, "CH2" to 0x03, "CH3" to 0x04, "CH4" to 0x05,
        "ALL_ON" to 0x06, "ALL_OFF" to 0x07, "TIMER" to 0x08
    )
}
