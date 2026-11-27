package com.example.model

enum class CueBehavior {
    LOOP,
    SFX
}

enum class MoodCategory {
    CALM,
    SUSPENSE,
    SORROW,
    SHOCK,
    HOPEFUL,
    WORLD,
    ACTION,
    SCIFI,
    CUSTOM
}

enum class PresetCategory {
    ATMOSPHERE_NATURE,
    DRAMA_TENSION,
    WORLD_CULTURE,
    SCIFI_TECH,
    FOLEY_SFX
}

enum class AppLanguage(
    val code: String,
    val shortLabel: String,
    val displayName: String,
    val isRtl: Boolean
) {
    EN("en", "EN", "English", false),
    FR("fr", "FR", "Français", false),
    AR("ar", "AR", "العربية", true),
    ES("es", "ES", "Español", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

enum class SynthPreset(
    val displayName: String,
    val defaultBehavior: CueBehavior,
    val defaultBpm: String,
    val defaultCategory: MoodCategory,
    val presetCategory: PresetCategory,
    val summary: String
) {
    // --- ATMOSPHERE & NATURE ---
    AMBIENT_DRONE(
        displayName = "Ambient Stage Drone",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "60–72 BPM",
        defaultCategory = MoodCategory.CALM,
        presetCategory = PresetCategory.ATMOSPHERE_NATURE,
        summary = "Warm harmonic fifths & gentle breath modulation"
    ),
    NIGHT_WIND(
        displayName = "Nocturnal Wind",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "Rubato",
        defaultCategory = MoodCategory.SUSPENSE,
        presetCategory = PresetCategory.ATMOSPHERE_NATURE,
        summary = "Filtered desert & stage gusts with eerie air"
    ),
    STEADY_RAIN(
        displayName = "Cobblestone Rain",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "64 BPM",
        defaultCategory = MoodCategory.SORROW,
        presetCategory = PresetCategory.ATMOSPHERE_NATURE,
        summary = "Soft continuous rain bed with delicate droplets"
    ),
    OCEAN_WAVES(
        displayName = "Deep Ocean Surf",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "56 BPM",
        defaultCategory = MoodCategory.CALM,
        presetCategory = PresetCategory.ATMOSPHERE_NATURE,
        summary = "Slow rolling coastal waves and deep tide wash"
    ),
    FOREST_NIGHT(
        displayName = "Forest Night & Crickets",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "70 BPM",
        defaultCategory = MoodCategory.CALM,
        presetCategory = PresetCategory.ATMOSPHERE_NATURE,
        summary = "Woodland night breeze with rhythmic cricket chirps"
    ),
    CRACKLING_FIRE(
        displayName = "Hearth & Campfire",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "Free",
        defaultCategory = MoodCategory.HOPEFUL,
        presetCategory = PresetCategory.ATMOSPHERE_NATURE,
        summary = "Warm low embers and crisp fireplace crackles"
    ),

    // --- DRAMA & TENSION ---
    ORPHANAGE_MUSIC_BOX(
        displayName = "Ideal Home Music Box",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "72 BPM",
        defaultCategory = MoodCategory.CALM,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Delicate bittersweet celesta lullaby with subtle mystery"
    ),
    SUSPENSE_PULSE(
        displayName = "Suspense Sub-Pulse",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "82 BPM",
        defaultCategory = MoodCategory.SUSPENSE,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Throbbing low heartbeat pulse & tense shimmer"
    ),
    HOPEFUL_PAD(
        displayName = "Hopeful Curtain Pad",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "78 BPM",
        defaultCategory = MoodCategory.HOPEFUL,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Lush major-9th warm swell for uplifting finales"
    ),
    SORROW_STRINGS(
        displayName = "Sorrow Harmonic Swell",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "56 BPM",
        defaultCategory = MoodCategory.SORROW,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Melancholic minor-add9 cello-like drone swell"
    ),
    TICKING_CLOCK(
        displayName = "Countdown Stage Clock",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "60 BPM",
        defaultCategory = MoodCategory.SUSPENSE,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Precise theatrical pendulum tick-tock under tension"
    ),
    ROYAL_FANFARE_BED(
        displayName = "Regal Brass Drone",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "96 BPM",
        defaultCategory = MoodCategory.HOPEFUL,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Majestic brass-voiced fifths for grand entrances"
    ),
    MYSTIC_CHOIR(
        displayName = "Ethereal Stage Choir",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "64 BPM",
        defaultCategory = MoodCategory.CALM,
        presetCategory = PresetCategory.DRAMA_TENSION,
        summary = "Formant-rich choral wash for dreams & visions"
    ),

    // --- WORLD & CULTURAL ---
    SAHARA_OUD_DRONE(
        displayName = "Desert Maqam Drone",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "74 BPM",
        defaultCategory = MoodCategory.WORLD,
        presetCategory = PresetCategory.WORLD_CULTURE,
        summary = "Resonant Hijaz-inspired string & bendir drone"
    ),
    TAIKO_WAR_BEAT(
        displayName = "Ceremonial Battle Drums",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "108 BPM",
        defaultCategory = MoodCategory.ACTION,
        presetCategory = PresetCategory.WORLD_CULTURE,
        summary = "Driving theatrical taiko & war tom percussion"
    ),
    TEMPLE_BOWLS(
        displayName = "Temple Singing Bowls",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "52 BPM",
        defaultCategory = MoodCategory.WORLD,
        presetCategory = PresetCategory.WORLD_CULTURE,
        summary = "Pure resonant bronze harmonics for ritual scenes"
    ),
    CELTIC_HARP_ARPEGGIO(
        displayName = "Storyteller Harp Cycle",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "86 BPM",
        defaultCategory = MoodCategory.WORLD,
        presetCategory = PresetCategory.WORLD_CULTURE,
        summary = "Plucked pentatonic harp motif for folk tales"
    ),

    // --- SCI-FI & INDUSTRIAL ---
    STARSHIP_HUM(
        displayName = "Starship Bridge Hum",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "60 Hz Drone",
        defaultCategory = MoodCategory.SCIFI,
        presetCategory = PresetCategory.SCIFI_TECH,
        summary = "Deep sci-fi hull resonance & soft telemetry shimmer"
    ),
    CYBER_PULSE(
        displayName = "Cyberpunk Bass Pulse",
        defaultBehavior = CueBehavior.LOOP,
        defaultBpm = "116 BPM",
        defaultCategory = MoodCategory.SCIFI,
        presetCategory = PresetCategory.SCIFI_TECH,
        summary = "Driving filtered analog synth pulse for urban chases"
    ),

    // --- ONE-SHOT FOLEY & DRAMATIC SFX ---
    WOOD_KNOCK(
        displayName = "Stage Door Knock",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.SUSPENSE,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Crisp resonant three-tap wooden door knock"
    ),
    STAGE_ALERT(
        displayName = "Cue Bell Alert",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.HOPEFUL,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Clear theatrical chime for transitions & reveals"
    ),
    LOW_RUMBLE(
        displayName = "Thunder & Low Rumble",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.SHOCK,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Deep sub-bass shock wave & rolling rumble"
    ),
    SUDDEN_STING(
        displayName = "Sudden Shock Sting",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.SHOCK,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Sharp dramatic dissonant stinger for plot twists"
    ),
    CORRIDOR_FREEZE(
        displayName = "Corridor Discovery Sting",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.SHOCK,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Icy high tension chord & sub drop for shocking reveals"
    ),
    MONSTER_ROAR_IMPACT(
        displayName = "Gate Monster & Quake",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.SHOCK,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Earth tremor, terrifying gate monster growl & blackout slam"
    ),
    GONG_STRIKE(
        displayName = "Grand Theater Gong",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.WORLD,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Massive bronze gong crash with shimmering sustain"
    ),
    SWORD_CLASH(
        displayName = "Steel Duel Clash",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.ACTION,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Sharp metallic blade strike for stage combat"
    ),
    APPLAUSE_BURST(
        displayName = "Curtain Applause Swell",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.HOPEFUL,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Warm theater audience applause burst & fade"
    ),
    HEARTBEAT_JOLT(
        displayName = "Double Heartbeat Jolt",
        defaultBehavior = CueBehavior.SFX,
        defaultBpm = "One-Shot",
        defaultCategory = MoodCategory.SHOCK,
        presetCategory = PresetCategory.FOLEY_SFX,
        summary = "Intimate amplified lub-dub pulse for tense silence"
    );

    companion object {
        fun fromKey(key: String?): SynthPreset? = entries.firstOrNull { it.name == key }
    }
}

data class SceneCue(
    val id: String,
    val title: String,
    val description: String,
    val behavior: CueBehavior,
    val preset: SynthPreset?,
    val customAudioPath: String? = null,
    val customAudioName: String? = null,
    val bpmHint: String = "",
    val category: MoodCategory = MoodCategory.CUSTOM,
    val volume: Float = 1.0f,
    val isDefault: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isCustomFile: Boolean
        get() = !customAudioPath.isNullOrBlank()
}

data class AdvisorRecommendation(
    val detectedMood: String,
    val musicalStyle: String,
    val bpmRange: String,
    val dramaticReasoning: String,
    val cueTitle: String,
    val cueDescription: String,
    val preset: SynthPreset,
    val behavior: CueBehavior,
    val category: MoodCategory
)

data class AdvisorMessage(
    val id: String,
    val isFromUser: Boolean,
    val text: String,
    val recommendation: AdvisorRecommendation? = null,
    val isAddedToBoard: Boolean = false,
    val isSampleMode: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class SoundboardFilter {
    ALL,
    LOOPS,
    SFX
}

enum class StageTab {
    ADVISOR,
    SOUNDBOARD,
    LIBRARY
}
