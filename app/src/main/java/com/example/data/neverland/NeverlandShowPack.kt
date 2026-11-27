package com.example.data.neverland

import com.example.model.AppLanguage
import com.example.model.CueBehavior
import com.example.model.MoodCategory
import com.example.model.SceneCue
import com.example.model.SynthPreset

data class NeverlandSceneCueSpec(
    val id: String,
    val actNumber: Int,
    val sceneLabelFr: String,
    val sceneLabelAr: String,
    val sceneLabelEn: String,
    val sceneLabelEs: String,
    val titleFr: String,
    val titleAr: String,
    val titleEn: String,
    val titleEs: String,
    val noteFr: String,
    val noteAr: String,
    val noteEn: String,
    val noteEs: String,
    val preset: SynthPreset,
    val behavior: CueBehavior,
    val category: MoodCategory
) {
    fun localizedActScene(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> sceneLabelFr
        AppLanguage.AR -> sceneLabelAr
        AppLanguage.ES -> sceneLabelEs
        AppLanguage.EN -> sceneLabelEn
    }

    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> titleFr
        AppLanguage.AR -> titleAr
        AppLanguage.ES -> titleEs
        AppLanguage.EN -> titleEn
    }

    fun localizedNote(lang: AppLanguage): String = when (lang) {
        AppLanguage.FR -> noteFr
        AppLanguage.AR -> noteAr
        AppLanguage.ES -> noteEs
        AppLanguage.EN -> noteEn
    }

    fun toSceneCue(lang: AppLanguage, createdAt: Long): SceneCue = SceneCue(
        id = id,
        title = localizedTitle(lang),
        description = "${localizedActScene(lang)} — ${localizedNote(lang)}",
        behavior = behavior,
        preset = preset,
        bpmHint = preset.defaultBpm,
        category = category,
        volume = if (behavior == CueBehavior.SFX) 0.95f else 0.80f,
        isDefault = false,
        createdAt = createdAt
    )
}

/**
 * Curated 12-cue theatrical show pack mapped directly to the 5 acts of
 * "مسرحية: نيفرلاند الموعودة" (Promised Neverland).
 */
object NeverlandShowPack {
    val cues: List<NeverlandSceneCueSpec> = listOf(
        NeverlandSceneCueSpec(
            id = "neverland_act1_sc1_dining",
            actNumber = 1,
            sceneLabelFr = "Acte 1 · Scène 1 — Salle à manger",
            sceneLabelAr = "الفصل ١ · المشهد ١ — قاعة الطعام",
            sceneLabelEn = "Act 1 · Scene 1 — Dining Hall",
            sceneLabelEs = "Acto 1 · Escena 1 — Comedor",
            titleFr = "Boîte à musique : Maison Idéale",
            titleAr = "صندوق الموسيقى: المنزل المثالي",
            titleEn = "Ideal Home Music Box",
            titleEs = "Caja musical: Hogar Ideal",
            noteFr = "Ouverture joyeuse des enfants & sourire énigmatique de Mme Maryam.",
            noteAr = "ضحكات الأطفال صباحاً وابتسامة السيدة مريم الدافئة والغامضة.",
            noteEn = "Morning laughter around the table & Ms. Maryam's subtle pause.",
            noteEs = "Risas matutinas en la mesa y pausa enigmática de la Sra. Maryam.",
            preset = SynthPreset.ORPHANAGE_MUSIC_BOX,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.CALM
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act1_sc2_garden",
            actNumber = 1,
            sceneLabelFr = "Acte 1 · Scène 2 — Le Jardin",
            sceneLabelAr = "الفصل ١ · المشهد ٢ — الحديقة",
            sceneLabelEn = "Act 1 · Scene 2 — The Garden",
            sceneLabelEs = "Acto 1 · Escena 2 — El Jardín",
            titleFr = "Forêt lointaine & Clôture",
            titleAr = "أشجار الحديقة والغابة البعيدة",
            titleEn = "Garden Trees & Distant Forest",
            titleEs = "Jardín y bosque lejano",
            noteFr = "Jeux près de la barrière, regards vers la forêt interdite.",
            noteAr = "لعب ليان بين الأشجار وتأمل آدم وسليم للغابة خلف السياج.",
            noteEn = "Playing by the fence while gazing toward the forbidden forest.",
            noteEs = "Juegos junto a la cerca mirando hacia el bosque prohibido.",
            preset = SynthPreset.FOREST_NIGHT,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.CALM
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act2_sc1_gate_sound",
            actNumber = 2,
            sceneLabelFr = "Acte 2 · Scène 1 — Près du portail",
            sceneLabelAr = "الفصل ٢ · المشهد ١ — قرب البوابة",
            sceneLabelEn = "Act 2 · Scene 1 — Near the Gate",
            sceneLabelEs = "Acto 2 · Escena 1 — Cerca del portón",
            titleFr = "Bruit étrange derrière la porte",
            titleAr = "صوت غريب خلف الباب",
            titleEn = "Strange Sound Behind Gate",
            titleEs = "Sonido extraño tras la puerta",
            noteFr = "Lian et Adam avancent prudemment et entendent un bruit sourd.",
            noteAr = "تقدّم ليان وآدم بحذر وسماع صوت غريب خلف البوابة.",
            noteEn = "Lian & Adam creep forward and hear an eerie knock behind the door.",
            noteEs = "Lian y Adam avanzan con cautela y oyen un ruido tras el portón.",
            preset = SynthPreset.WOOD_KNOCK,
            behavior = CueBehavior.SFX,
            category = MoodCategory.SUSPENSE
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act2_sc1_truth",
            actNumber = 2,
            sceneLabelFr = "Acte 2 · Scène 1 — Révélation",
            sceneLabelAr = "الفصل ٢ · المشهد ١ — الحقيقة الصادمة",
            sceneLabelEn = "Act 2 · Scene 1 — Shocking Truth",
            sceneLabelEs = "Acto 2 · Escena 1 — Verdad terrible",
            titleFr = "Choc : La Vérité Terrifiante",
            titleAr = "صدمة اكتشاف الحقيقة",
            titleEn = "Terrifying Truth Reveal",
            titleEs = "Revelación impactante",
            noteFr = "Ils regardent par la fente et découvrent ce qu'est vraiment l'orphelinat.",
            noteAr = "اللحظة الصادمة عند النظر من الفتحة الصغيرة واكتشاف الكذب.",
            noteEn = "Peeking through the crack and discovering the horrifying truth.",
            noteEs = "Al mirar por la rendija descubren la verdad aterradora.",
            preset = SynthPreset.CORRIDOR_FREEZE,
            behavior = CueBehavior.SFX,
            category = MoodCategory.SHOCK
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act2_sc2_salim",
            actNumber = 2,
            sceneLabelFr = "Acte 2 · Scène 2 — Chambre de Salim",
            sceneLabelAr = "الفصل ٢ · المشهد ٢ — غرفة سليم ليلاً",
            sceneLabelEn = "Act 2 · Scene 2 — Salim's Room",
            sceneLabelEs = "Acto 2 · Escena 2 — Cuarto de Salim",
            titleFr = "Chagrin & Cauchemar nocturne",
            titleAr = "حزن ليان وأسرار سليم",
            titleEn = "Night Confession & Sorrow",
            titleEs = "Confesión nocturna y duelo",
            noteFr = "Salim révèle qu'il savait déjà ; tristesse et détermination de Lian.",
            noteAr = "اعتراف سليم بمعرفته المسبقة ونظرة ليان الحزينة قبل القرار.",
            noteEn = "Salim admits he knew all along; sorrow turns into resolve.",
            noteEs = "Salim confiesa que lo sabía; la tristeza se vuelve determinación.",
            preset = SynthPreset.SORROW_STRINGS,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.SORROW
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act3_sc1_library",
            actNumber = 3,
            sceneLabelFr = "Acte 3 · Scène 1 — Bibliothèque secrète",
            sceneLabelAr = "الفصل ٣ · المشهد ١ — المكتبة السرية",
            sceneLabelEn = "Act 3 · Scene 1 — Secret Library",
            sceneLabelEs = "Acto 3 · Escena 1 — Biblioteca secreta",
            titleFr = "Compte à rebours : Plan d'évasion",
            titleAr = "تخطيط الهروب وسباق الوقت",
            titleEn = "Escape Plan Ticking Clock",
            titleEs = "Reloj del plan de escape",
            noteFr = "Cartes étalées sur la table, analyse des failles sous surveillance.",
            noteAr = "انتشار الأوراق والخرائط وتحديد نقاط ضعف النظام تحت المراقبة.",
            noteEn = "Maps spread across the table while Ms. Maryam watches.",
            noteEs = "Mapas sobre la mesa buscando fallas bajo vigilancia.",
            preset = SynthPreset.TICKING_CLOCK,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.SUSPENSE
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act3_sc2_maryam",
            actNumber = 3,
            sceneLabelFr = "Acte 3 · Scène 2 — Confrontation",
            sceneLabelAr = "الفصل ٣ · المشهد ٢ — مواجهة السيدة مريم",
            sceneLabelEn = "Act 3 · Scene 2 — Confrontation",
            sceneLabelEs = "Acto 3 · Escena 2 — Confrontación",
            titleFr = "Tension : Face-à-face dans le couloir",
            titleAr = "توتر المواجهة في الممر",
            titleEn = "Ms. Maryam Corridor Tension",
            titleEs = "Tensión en el pasillo",
            noteFr = "Dialogue tendu sur le mensonge et la fausse protection.",
            noteAr = "اقتراب السيدة مريم والصمت الطويل في الممر المظلم.",
            noteEn = "Psychological standoff in the corridor; long tense silence.",
            noteEs = "Duelo psicológico en el pasillo y largo silencio tenso.",
            preset = SynthPreset.SUSPENSE_PULSE,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.SUSPENSE
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act4_sc1_midnight",
            actNumber = 4,
            sceneLabelFr = "Acte 4 · Scène 1 — Minuit",
            sceneLabelAr = "الفصل ٤ · المشهد ١ — منتصف الليل",
            sceneLabelEn = "Act 4 · Scene 1 — Midnight",
            sceneLabelEs = "Acto 4 · Escena 1 — Medianoche",
            titleFr = "Battement : Rassemblement nocturne",
            titleAr = "نبض التوتر: ليلة الرحيل",
            titleEn = "Midnight Heartbeat Count",
            titleEs = "Latido de medianoche",
            noteFr = "Dans le noir, Lian compte les enfants : Un… deux… trois…",
            noteAr = "تجمع الأطفال في الظلام وعدّهم بهمس: واحد.. اثنان.. ثلاثة.",
            noteEn = "Gathering in the dark while Lian whispers the final headcount.",
            noteEs = "Reunión a oscuras mientras Lian cuenta a los niños.",
            preset = SynthPreset.HEARTBEAT_JOLT,
            behavior = CueBehavior.SFX,
            category = MoodCategory.SHOCK
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act4_sc2_corridor",
            actNumber = 4,
            sceneLabelFr = "Acte 4 · Scène 2 — Le Long Couloir",
            sceneLabelAr = "الفصل ٤ · المشهد ٢ — الممر الطويل",
            sceneLabelEn = "Act 4 · Scene 2 — The Long Corridor",
            sceneLabelEs = "Acto 4 · Escena 2 — El largo pasillo",
            titleFr = "Stinger : Pris sur le fait !",
            titleAr = "مفاجأة: ظهور السيدة مريم!",
            titleEn = "Caught in the Corridor Sting",
            titleEs = "¡Descubiertos en el pasillo!",
            noteFr = "Mme Maryam surgit au bout du couloir ; tout le monde se fige.",
            noteAr = "ظهور السيدة مريم في نهاية الممر وتجمّد الجميع في أماكنهم.",
            noteEn = "Ms. Maryam appears at the end of the hall; everyone freezes.",
            noteEs = "La Sra. Maryam aparece al final del pasillo y todos se congelan.",
            preset = SynthPreset.SUDDEN_STING,
            behavior = CueBehavior.SFX,
            category = MoodCategory.SHOCK
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act4_sc3_sacrifice",
            actNumber = 4,
            sceneLabelFr = "Acte 4 · Scène 3 — Sacrifice d'Adam",
            sceneLabelAr = "الفصل ٤ · المشهد ٣ — تضحية آدم",
            sceneLabelEn = "Act 4 · Scene 3 — Adam's Sacrifice",
            titleFr = "Monstre du Portail & Séisme",
            sceneLabelEs = "Acto 4 · Escena 3 — Sacrificio de Adam",
            titleAr = "هزة الأرض ووحش البوابة",
            titleEn = "Gate Monster & Adam's Sacrifice",
            titleEs = "Monstruo del portón y sismo",
            noteFr = "La terre tremble, les yeux surgissent dans le noir, la porte claque.",
            noteAr = "تهتز الأرض وتظهر العيون المرعبة ويخرج الوحش من خلف البوابة.",
            noteEn = "Earth trembles, terrifying eyes appear, monster attacks & gate slams.",
            noteEs = "Tiembla la tierra, surgen ojos en la oscuridad y sale el monstruo.",
            preset = SynthPreset.MONSTER_ROAR_IMPACT,
            behavior = CueBehavior.SFX,
            category = MoodCategory.SHOCK
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act5_sc1_dawn_forest",
            actNumber = 5,
            sceneLabelFr = "Acte 5 · Scène 1 — La Forêt à l'aube",
            sceneLabelAr = "الفصل ٥ · المشهد ١ — الغابة عند الفجر",
            sceneLabelEn = "Act 5 · Scene 1 — Forest at Dawn",
            sceneLabelEs = "Acto 5 · Escena 1 — Bosque al alba",
            titleFr = "Vent de l'aube & Écharpe d'Adam",
            titleAr = "رياح الفجر ووشاح آدم",
            titleEn = "Dawn Wind & Adam's Scarf",
            titleEs = "Viento del alba y bufanda",
            noteFr = "Marche épuisée dans la grande forêt ; Lian serre l'écharpe d'Adam.",
            noteAr = "سير الأطفال بتعب وحزن في الغابة بينما تمسك ليان بوشاح آدم.",
            noteEn = "Walking through the vast forest in grief, gripping Adam's scarf.",
            noteEs = "Caminata exhausta en el bosque sosteniendo la bufanda de Adam.",
            preset = SynthPreset.NIGHT_WIND,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.SORROW
        ),
        NeverlandSceneCueSpec(
            id = "neverland_act5_sc2_hope",
            actNumber = 5,
            sceneLabelFr = "Acte 5 · Scène 2 — Début de l'Espoir",
            sceneLabelAr = "الفصل ٥ · المشهد ٢ — بداية الأمل",
            sceneLabelEn = "Act 5 · Scene 2 — Beginning of Hope",
            sceneLabelEs = "Acto 5 · Escena 2 — Comienzo de esperanza",
            titleFr = "Lever du soleil & Salut final",
            titleAr = "شروق الشمس وبداية الأمل",
            titleEn = "Sunrise Finale & Hope",
            titleEs = "Amanecer de esperanza y final",
            noteFr = "Soleil à l'horizon, serment collectif & tombée du rideau.",
            noteAr = "ظهور الشمس فوق التل وهتاف الجميع: سنصنع فجرنا بأيدينا!",
            noteEn = "Sun rises over the hill; unified vow before the slow curtain close.",
            noteEs = "Sale el sol en la colina y el juramento final antes del telón.",
            preset = SynthPreset.HOPEFUL_PAD,
            behavior = CueBehavior.LOOP,
            category = MoodCategory.HOPEFUL
        )
    )
}
