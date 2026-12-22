package com.example.engine

import androidx.compose.runtime.Immutable

@Immutable
data class EmojiEntry(val glyph: String, val keywords: String, val supportsSkinTone: Boolean = false)

enum class EmojiCategory(val id: String, val label: String, val iconGlyph: String) {
    RECENTS("recents", "Recents", "🕒"),
    SMILEYS("smileys", "Smileys", "😀"),
    PEOPLE("people", "People", "👋"),
    ANIMALS("animals", "Nature", "🌿"),
    FOOD("food", "Food", "🍕"),
    TRAVEL("travel", "Travel", "✈️"),
    ACTIVITIES("activities", "Activities", "⚽"),
    OBJECTS("objects", "Objects", "💎"),
    SYMBOLS("symbols", "Symbols", "✨"),
    FLAGS("flags", "Flags", "🏁")
}

enum class SkinTone(val modifier: String, val label: String, val swatch: String) {
    DEFAULT("", "Default", "🟡"),
    LIGHT("\uD83C\uDFFB", "Light", "🏻"),
    MEDIUM_LIGHT("\uD83C\uDFFC", "Med-Light", "🏼"),
    MEDIUM("\uD83C\uDFFD", "Medium", "🏽"),
    MEDIUM_DARK("\uD83C\uDFFE", "Med-Dark", "🏾"),
    DARK("\uD83C\uDFFF", "Dark", "🏿")
}

object EmojiCatalog {

    private val byCategory: Map<EmojiCategory, List<EmojiEntry>> = mapOf(
        EmojiCategory.SMILEYS to listOf(
            "😀 smile grin happy", "😃 joy grin", "😄 smile laugh", "😁 beaming", "😆 haha",
            "😅 sweat nervous", "🤣 rofl laugh", "😂 tears joy", "🙂 slight smile", "🙃 upside down",
            "🫠 melt", "😉 wink", "😊 blush warm", "😇 angel halo", "🥰 love hearts",
            "😍 heart eyes", "🤩 star struck", "😘 kiss heart", "😗 kiss", "☺️ soft smile",
            "😚 blush kiss", "😙 kiss smile", "🥲 tear smile", "😋 yum tasty", "😛 tongue",
            "😜 wink tongue", "🤪 zany crazy", "😝 squint tongue", "🤑 money rich", "🤗 hug",
            "🤭 cover mouth", "🫢 gasp", "🤫 shush quiet", "🤔 think", "🫡 salute",
            "🤐 zipper mouth", "🤨 raised eyebrow", "😐 neutral", "😑 expressionless", "😶 blank",
            "😏 smirk", "😒 unamused", "🙄 eye roll", "😬 grimace", "😮‍💨 exhale",
            "🤥 liar", "😌 relieved", "😔 pensive", "😪 sleepy", "🤤 drool",
            "😴 sleep zzz", "😷 mask sick", "🤒 fever", "🤕 bandage", "🤢 nauseated",
            "🤮 vomit", "🤧 sneeze", "🥵 hot", "🥶 cold", "🥴 woozy",
            "😵 dizzy", "🤯 mind blown", "🤠 cowboy", "🥳 party", "🥸 disguise",
            "😎 cool shades", "🤓 nerd", "🧐 monocle", "😕 confused", "😟 worried",
            "🙁 frown", "😮 wow", "😯 hush", "😲 astonished", "😳 flushed",
            "🥺 pleading puppy", "🥹 holding tears", "😦 frown open", "😧 anguish", "😨 fear",
            "😰 anxious", "😥 sad sweat", "😢 cry", "😭 sob loud", "😱 scream",
            "😖 confounded", "😣 persevere", "😞 disappointed", "😓 downcast", "😩 weary",
            "😫 tired", "🥱 yawn", "😤 triumph", "😡 angry rage", "😠 mad",
            "🤬 swear", "😈 devil", "👿 imp", "💀 skull", "☠️ crossbones",
            "💩 poop", "🤡 clown", "👹 ogre", "👺 goblin", "👻 ghost",
            "👽 alien", "👾 invader", "🤖 robot", "😺 cat smile", "😸 cat grin",
            "😹 cat joy", "😻 cat love", "😼 cat smirk", "😽 cat kiss", "🙀 cat scream",
            "😿 cat cry", "😾 cat pout"
        ).map { parse(it) },

        EmojiCategory.PEOPLE to listOf(
            "👋 wave hello bye", "🤚 raised back", "🖐 hand splay", "✋ stop high five", "🖖 vulcan",
            "🫱 right hand", "🫲 left hand", "👌 ok perfect", "🤌 pinched", "🤏 pinch small",
            "✌️ peace victory", "🤞 fingers crossed", "🫰 finger heart", "🤟 love you", "🤘 rock",
            "🤙 call me shaka", "👈 point left", "👉 point right", "👆 point up", "🖕 middle",
            "👇 point down", "☝️ index up", "🫵 point you", "👍 thumbs up like", "👎 thumbs down",
            "✊ fist", "👊 punch bump", "🤛 left fist", "🤜 right fist", "👏 clap bravo",
            "🙌 raise hands celebrate", "🫶 heart hands", "👐 open hands", "🤲 palms up", "🤝 handshake",
            "🙏 namaste pray thanks", "✍️ write", "💅 nails", "🤳 selfie", "💪 muscle strong",
            "🦾 mechanical arm", "🦵 leg", "🦶 foot", "👂 ear", "👃 nose",
            "🧠 brain", "👀 eyes", "👁 eye", "👅 tongue", "👄 lips",
            "💋 kiss mark", "🫂 hug", "👤 bust", "👥 people", "🧑‍💻 coder dev",
            "🧑‍🎨 artist", "🧑‍🚀 astronaut", "🧑‍🎓 student", "🧑‍🍳 chef", "🧑‍⚕️ doctor",
            "💃 dance", "🕺 disco", "🏃 run", "🚶 walk", "🧘 yoga meditate",
            "🙋 raise hand", "🙆 ok gesture", "🤷 shrug", "🤦 facepalm"
        ).map { parse(it, skin = true) },

        EmojiCategory.ANIMALS to listOf(
            "🐶 dog puppy", "🐱 cat kitty", "🐭 mouse", "🐹 hamster", "🐰 rabbit bunny",
            "🦊 fox", "🐻 bear", "🐼 panda", "🐻‍❄️ polar bear", "🐨 koala",
            "🐯 tiger", "🦁 lion", "🐮 cow", "🐷 pig", "🐸 frog",
            "🐵 monkey", "🙈 see no evil", "🙉 hear no evil", "🙊 speak no evil", "🐔 chicken",
            "🐧 penguin", "🐦 bird", "🦆 duck", "🦅 eagle", "🦉 owl",
            "🦇 bat", "🐺 wolf", "🐗 boar", "🐴 horse", "🦄 unicorn",
            "🐝 bee", "🦋 butterfly", "🐞 ladybug", "🐢 turtle", "🐍 snake",
            "🦖 trex", "🦕 dino", "🐙 octopus", "🦑 squid", "🐬 dolphin",
            "🐳 whale", "🦈 shark", "🐊 crocodile", "🐘 elephant", "🦒 giraffe",
            "🦓 zebra", "🐆 leopard", "🐅 tiger walk", "🐕 dog full", "🐈 cat full",
            "🌸 blossom cherry", "🌹 rose", "🌺 hibiscus", "🌻 sunflower", "🌼 daisy",
            "🌷 tulip", "🌱 seedling", "🌲 evergreen", "🌳 tree", "🌴 palm",
            "🌵 cactus", "🍀 clover luck", "🍁 maple", "🍂 fallen leaf", "🍃 wind leaf",
            "🔥 fire flame hot", "💧 water drop", "🌊 wave ocean", "🌈 rainbow", "☀️ sun",
            "🌤 partly sunny", "⛅ cloud sun", "🌧 rain", "⛈ storm", "❄️ snow ice",
            "⚡ lightning bolt", "🌙 moon", "⭐ star", "🌟 glow star", "🪐 planet"
        ).map { parse(it) },

        EmojiCategory.FOOD to listOf(
            "🍎 apple red", "🍏 green apple", "🍐 pear", "🍊 orange tangerine", "🍋 lemon",
            "🍌 banana", "🍉 watermelon", "🍇 grapes", "🍓 strawberry", "🫐 blueberry",
            "🍈 melon", "🍒 cherry", "🍑 peach", "🥭 mango", "🍍 pineapple",
            "🥥 coconut", "🥝 kiwi", "🍅 tomato", "🥑 avocado", "🥦 broccoli",
            "🥕 carrot", "🌽 corn", "🌶 spicy pepper", "🧄 garlic", "🧅 onion",
            "🥔 potato", "🍞 bread", "🥐 croissant", "🥖 baguette", "🥨 pretzel",
            "🧀 cheese", "🥚 egg", "🍳 cooking egg", "🥞 pancake", "🧇 waffle",
            "🥓 bacon", "🍔 burger", "🍟 fries", "🍕 pizza", "🌭 hotdog",
            "🥪 sandwich", "🌮 taco", "🌯 burrito", "🥗 salad", "🍜 noodles ramen",
            "🍝 pasta", "🍛 curry", "🍲 pot food", "🥟 momo dumpling", "🍣 sushi",
            "🍱 bento", "🍦 ice cream", "🍨 sundae", "🍩 donut", "🍪 cookie",
            "🎂 birthday cake", "🍰 cake slice", "🧁 cupcake", "🍫 chocolate", "🍬 candy",
            "🍭 lollipop", "☕ coffee chai tea", "🍵 green tea", "🧋 boba", "🥤 soda",
            "🧃 juice", "🥛 milk", "🍺 beer", "🥂 cheers", "🍷 wine"
        ).map { parse(it) },

        EmojiCategory.TRAVEL to listOf(
            "🚗 car", "🚕 taxi", "🚙 suv", "🚌 bus", "🏎 race car",
            "🚓 police car", "🚑 ambulance", "🚒 fire truck", "🚲 bicycle", "🛵 scooter",
            "🏍 motorcycle", "🚂 train", "🚄 bullet train", "🚇 metro", "✈️ airplane flight",
            "🛫 takeoff", "🛬 landing", "🚀 rocket launch", "🛸 ufo", "🚁 helicopter",
            "⛵ sailboat", "🚢 ship", "🗽 liberty", "🗼 tower", "🏰 castle",
            "🏛 museum", "🕌 mosque", "🛕 temple", "⛪ church", "🏔 snow mountain",
            "⛰ mountain", "🌋 volcano", "🏕 camping", "🏖 beach", "🏜 desert",
            "🏝 island", "🏙 city", "🌆 dusk", "🌇 sunset", "🌉 night bridge",
            "🌌 milky way", "🎆 fireworks", "🎇 sparkler", "🗺 map", "🧭 compass",
            "🏠 house home", "🏢 office", "🏥 hospital", "🏫 school", "🏨 hotel",
            "🏦 bank", "⛽ fuel", "🚦 traffic light", "🛑 stop sign", "⚓ anchor"
        ).map { parse(it) },

        EmojiCategory.ACTIVITIES to listOf(
            "⚽ soccer football", "🏀 basketball", "🏈 american football", "⚾ baseball", "🥎 softball",
            "🎾 tennis", "🏐 volleyball", "🏉 rugby", "🥏 frisbee", "🎱 billiards",
            "🏓 ping pong", "🏸 badminton", "🥊 boxing", "🥋 martial arts", "⛳ golf",
            "🎣 fishing", "🏊 swim", "🚴 cycling", "🏆 trophy win", "🥇 gold medal",
            "🥈 silver medal", "🥉 bronze medal", "🏅 medal", "🎖 award", "🎫 ticket",
            "🎭 theater", "🎨 paint art", "🎬 movie clapper", "🎤 mic sing", "🎧 headphones music",
            "🎼 music score", "🎹 piano", "🥁 drums", "🎸 guitar", "🎻 violin",
            "🎲 dice", "♟ chess", "🎯 target bullseye", "🎳 bowling", "🎮 game controller",
            "🕹 joystick", "🧩 puzzle", "🎉 party popper", "🎊 confetti", "🎈 balloon",
            "🎁 gift present", "🎀 ribbon", "🪔 diya lamp", "🎄 christmas", "🎃 halloween"
        ).map { parse(it) },

        EmojiCategory.OBJECTS to listOf(
            "💎 gem diamond", "💍 ring", "👑 crown", "🕶 sunglasses", "👓 glasses",
            "📱 phone mobile", "📲 call phone", "💻 laptop computer", "🖥️ desktop", "⌨️ keyboard",
            "🖱 mouse", "🖨 printer", "💾 disk save", "🔋 battery", "🔌 plug",
            "💡 bulb idea", "🔦 flashlight", "🕯 candle", "📷 camera", "📹 video",
            "📺 tv", "📻 radio", "⏰ alarm clock", "⏱ stopwatch", "⏳ hourglass",
            "📡 satellite", "🔭 telescope", "🔬 microscope", "💊 pill", "🩹 bandage",
            "🧲 magnet", "🔧 wrench", "🔨 hammer", "⚙️ gear settings", "🔒 lock secure",
            "🔓 unlock", "🔑 key", "🛡️ shield", "📌 pin", "📎 paperclip",
            "✂️ scissors", "✏️ pencil", "🖊 pen", "📝 memo note", "📚 books",
            "📖 book", "📂 folder", "📁 file", "📅 calendar", "📊 chart",
            "💰 money bag", "💵 dollar", "💳 credit card", "📦 box package", "✉️ mail"
        ).map { parse(it) },

        EmojiCategory.SYMBOLS to listOf(
            "❤️ red heart", "🧡 orange heart", "💛 yellow heart", "💚 green heart", "💙 blue heart",
            "💜 purple heart", "🩷 pink heart", "🩵 light blue heart", "🖤 black heart", "🤍 white heart",
            "🤎 brown heart", "💔 broken heart", "❣️ heart exclamation", "💕 two hearts", "💞 revolving hearts",
            "💓 beating heart", "💗 growing heart", "💖 sparkle heart", "💘 cupid heart", "💝 ribbon heart",
            "✨ sparkles gloss", "🌟 glow star", "💫 dizzy star", "💥 boom", "💢 anger",
            "💯 hundred", "✅ check done", "☑️ checkbox", "✔️ tick", "❌ cross no",
            "❎ x mark", "➕ plus", "➖ minus", "➗ divide", "✖️ multiply",
            "❗ exclamation", "❓ question", "⁉️ alert", "‼️ double", "🔔 bell",
            "🔕 mute", "🔁 repeat", "🔄 refresh sync", "▶️ play", "⏸ pause",
            "⏹ stop", "⏭ next", "⏮ prev", "🔊 volume high", "🔇 silent",
            "♻️ recycle", "⚠️ warning", "🚫 prohibited", "ℹ️ info", "🌐 globe language",
            "🔗 link", "🎵 note", "🎶 notes", "☮️ peace", "☯️ yin yang",
            "♾ infinity", "✳️ eight spoke", "❇️ sparkle sign", "0️⃣ zero", "1️⃣ one",
            "2️⃣ two", "3️⃣ three", "4️⃣ four", "5️⃣ five", "🔟 ten"
        ).map { parse(it) },

        EmojiCategory.FLAGS to listOf(
            "🇳🇵 nepal", "🇮🇳 india", "🇺🇸 usa united states", "🇬🇧 uk britain", "🇨🇦 canada",
            "🇦🇺 australia", "🇪🇸 spain", "🇫🇷 france", "🇩🇪 germany", "🇮🇹 italy",
            "🇵🇹 portugal", "🇳🇱 netherlands", "🇧🇪 belgium", "🇨🇭 switzerland", "🇦🇹 austria",
            "🇸🇪 sweden", "🇳🇴 norway", "🇩🇰 denmark", "🇫🇮 finland", "🇵🇱 poland",
            "🇯🇵 japan", "🇰🇷 korea", "🇨🇳 china", "🇹🇭 thailand", "🇻🇳 vietnam",
            "🇮🇩 indonesia", "🇵🇭 philippines", "🇲🇾 malaysia", "🇸🇬 singapore", "🇧🇩 bangladesh",
            "🇵🇰 pakistan", "🇱🇰 sri lanka", "🇧🇹 bhutan", "🇦🇪 uae dubai", "🇸🇦 saudi",
            "🇧🇷 brazil", "🇲🇽 mexico", "🇦🇷 argentina", "🇨🇴 colombia", "🇨🇱 chile",
            "🇿🇦 south africa", "🇳🇬 nigeria", "🇪🇬 egypt", "🇰🇪 kenya", "🇹🇷 turkey",
            "🇺🇦 украина ukraine", "🇷🇺 russia", "🇳🇿 new zealand", "🇮🇪 ireland", "🇬🇷 greece",
            "🏁 checkered finish", "🚩 red flag", "🏳️ white flag", "🏴 black flag", "🏳️‍🌈 rainbow pride"
        ).map { parse(it) }
    )

    private fun parse(raw: String, skin: Boolean = false): EmojiEntry {
        val idx = raw.indexOf(' ')
        return if (idx > 0) {
            EmojiEntry(raw.substring(0, idx), raw.substring(idx + 1).lowercase(), skin)
        } else {
            EmojiEntry(raw, "", skin)
        }
    }

    fun getEntries(category: EmojiCategory, recents: List<String>): List<EmojiEntry> {
        return if (category == EmojiCategory.RECENTS) {
            recents.map { EmojiEntry(it, "recent") }
                .ifEmpty { byCategory[EmojiCategory.SMILEYS].orEmpty().take(24) }
        } else {
            byCategory[category].orEmpty()
        }
    }

    fun search(query: String): List<EmojiEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return byCategory.values
            .asSequence()
            .flatten()
            .filter { it.keywords.contains(q) || it.glyph.contains(q) }
            .take(60)
            .toList()
    }

    fun applySkinTone(entry: EmojiEntry, tone: SkinTone): String {
        if (!entry.supportsSkinTone || tone == SkinTone.DEFAULT) return entry.glyph
        // Only apply modifier to simple single-codepoint hand/body glyphs without ZWJ sequences
        return if (entry.glyph.length <= 2 && !entry.glyph.contains('\u200D')) {
            entry.glyph + tone.modifier
        } else {
            entry.glyph
        }
    }
}
