package com.example.data.advisor

import com.example.model.AdvisorRecommendation
import com.example.model.CueBehavior
import com.example.model.MoodCategory
import com.example.model.SynthPreset
import kotlinx.coroutines.delay

sealed interface AdvisorResult {
    data class Success(
        val replyText: String,
        val recommendation: AdvisorRecommendation,
        val isSamplePlaceholder: Boolean = true
    ) : AdvisorResult

    data class Error(val message: String) : AdvisorResult
}

interface MusicAdvisorRepository {
    suspend fun analyzeScene(scenePrompt: String, languageCode: String = "en"): AdvisorResult
}

/**
 * Multilingual sample scene & tone analyzer (EN / FR / AR / ES) covering all 26 stage presets.
 * Used when Firebase AI Logic is not enabled.
 */
class LocalPlaceholderMusicAdvisorRepository : MusicAdvisorRepository {
    override suspend fun analyzeScene(scenePrompt: String, languageCode: String): AdvisorResult {
        val cleaned = scenePrompt.trim()
        if (cleaned.isEmpty()) {
            return AdvisorResult.Error("Please enter a scene description or mood.")
        }

        delay(240)
        val lower = cleaned.lowercase()
        val lang = when {
            containsAny(lower, "le ", "la ", "une ", "scène", "triste", "calme", "espoir", "pluie", "choc", "orage", "porte", "bataille") -> "fr"
            lower.any { it in '\u0600'..'\u06FF' } -> "ar"
            containsAny(lower, "escena", "tristeza", "esperanza", "lluvia", "choque", "suspenso", "puerta") -> "es"
            else -> languageCode
        }

        val rec = matchRecommendation(lower, cleaned, lang)
        val reply = when (lang) {
            "fr" -> "[Conseiller Démo] Pour cette scène, je recommande : ${rec.musicalStyle} (${rec.bpmRange}). Appuyez sur « Ajouter » ci-dessous pour placer le cue directement sur votre console."
            "ar" -> "[مستشار تجريبي] لهذا المشهد، أنصح بأسلوب: ${rec.musicalStyle} (${rec.bpmRange}). اضغط على زر الإضافة بالأسفل لوضعه فوراً في لوحة المؤثرات."
            "es" -> "[Asesor Demo] Para esta escena recomiendo: ${rec.musicalStyle} (${rec.bpmRange}). Toca «Agregar al panel» abajo para añadirlo al instante."
            else -> "[Sample Advisor] For this moment, I recommend ${rec.musicalStyle} at ${rec.bpmRange}. Tap \"Add to Soundboard\" below to stage this cue immediately."
        }

        return AdvisorResult.Success(
            replyText = reply,
            recommendation = rec,
            isSamplePlaceholder = true
        )
    }

    private fun matchRecommendation(lower: String, original: String, lang: String): AdvisorRecommendation {
        val snippet = original.take(44)
        return when {
            // Sudden Shock / Blackout / Thunder / Heartbeat
            containsAny(
                lower,
                "shock", "sudden", "twist", "horror", "scream", "blackout", "thunder", "rumble",
                "heartbeat", "choc", "soudain", "horreur", "tonnerre", "frisson", "battement",
                "choque", "trueno", "صدمة", "مفاجأة", "رعد", "رعب", "نبض"
            ) -> {
                val isHeartbeat = containsAny(lower, "heart", "pulse", "coeur", "cœur", "battement", "latido", "نبض")
                val isRumble = containsAny(lower, "thunder", "storm", "tonnerre", "orage", "trueno", "رعد", "عاصفة")
                val preset = when {
                    isHeartbeat -> SynthPreset.HEARTBEAT_JOLT
                    isRumble -> SynthPreset.LOW_RUMBLE
                    else -> SynthPreset.SUDDEN_STING
                }
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Sudden Shock / Climax", "Choc soudain / Climax", "صدمة مفاجئة / ذروة", "Choque súbito / Clímax"),
                    musicalStyle = localized(lang, "Sub-Bass Impact & Dissonant Sting", "Impact sub-basse & stinger dissonant", "ضربة جهير عميقة ومؤثر مفاجئ", "Impacto sub-bajo y stinger disonante"),
                    bpmRange = "One-Shot SFX",
                    dramaticReasoning = localized(
                        lang,
                        "A sharp low-frequency transient cuts cleanly across dialogue, locking audience focus onto the dramatic twist.",
                        "Une attaque nette coupe le dialogue sans masquer les répliques suivantes et fige l'attention du public sur le rebondissement.",
                        "تقطع الضربة الصوتية الحادة الصمت الدرامي بوضوح وتوجّه انتباه الجمهور فوراً نحو التحول المفاجئ.",
                        "Un golpe seco de baja frecuencia corta el diálogo y fija la atención del público en el giro dramático."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.SFX,
                    category = MoodCategory.SHOCK
                )
            }

            // Combat / Taiko / Sword / Action
            containsAny(
                lower,
                "sword", "duel", "fight", "battle", "war", "combat", "drum", "taiko", "chase",
                "épée", "duel", "bataille", "guerre", "tambour", "poursuite",
                "espada", "batalla", "tambor", "سيف", "معركة", "حرب", "طبول", "مطاردة"
            ) -> {
                val isClash = containsAny(lower, "sword", "duel", "blade", "épée", "espada", "سيف", "مبارزة")
                val preset = if (isClash) SynthPreset.SWORD_CLASH else SynthPreset.TAIKO_WAR_BEAT
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Action & Stage Combat", "Action & Combat scénique", "حركة وقتال مسرحي", "Acción y combate escénico"),
                    musicalStyle = if (isClash) "Metallic Steel Foley" else "Ceremonial Taiko Percussion",
                    bpmRange = if (isClash) "One-Shot SFX" else "104–114 BPM",
                    dramaticReasoning = localized(
                        lang,
                        "Driving low percussion or crisp steel transients elevate physical choreography without crowding actors' shouts.",
                        "Les percussions graves ou le claquement métallique amplifient la chorégraphie sans couvrir les voix des comédiens.",
                        "تمنح الإيقاعات القوية أو صليل السيوف ثقلاً حركياً للمشهد دون التشويش على صرخات الممثلين.",
                        "La percusión grave o el choque metálico realzan la coreografía sin tapar las voces en escena."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = preset.defaultBehavior,
                    category = MoodCategory.ACTION
                )
            }

            // World / Desert / Temple / Gong / Celtic / Folk
            containsAny(
                lower,
                "desert", "sahara", "arab", "orient", "temple", "monk", "ritual", "gong", "folk",
                "celtic", "harp", "medieval", "désert", "harpe", "médiéval", "oriental",
                "desierto", "arpa", "صحراء", "عربي", "معبد", "غونغ", "تراث", "طقوس"
            ) -> {
                val preset = when {
                    containsAny(lower, "gong", "غونغ") -> SynthPreset.GONG_STRIKE
                    containsAny(lower, "temple", "bowl", "monk", "ritual", "meditat", "معبد", "طقوس") -> SynthPreset.TEMPLE_BOWLS
                    containsAny(lower, "harp", "celtic", "folk", "medieval", "harpe", "médiéval", "arpa") -> SynthPreset.CELTIC_HARP_ARPEGGIO
                    else -> SynthPreset.SAHARA_OUD_DRONE
                }
                AdvisorRecommendation(
                    detectedMood = localized(lang, "World / Cultural Atmosphere", "Atmosphère du monde / Culture", "أجواء تراثية وثقافية", "Atmósfera cultural / del mundo"),
                    musicalStyle = preset.displayName,
                    bpmRange = preset.defaultBpm,
                    dramaticReasoning = localized(
                        lang,
                        "Modal intervals and organic resonant overtones immediately transport the stage to a distinct cultural setting.",
                        "Les intervalles modaux et harmoniques organiques transportent instantanément le spectateur vers un univers géographique fort.",
                        "تخلق المقامات والإيحاءات الصوتية العضوية هوية مكانية وثقافية غنية تنقل الجمهور فوراً إلى قلب القصة.",
                        "Los intervalos modales y armónicos orgánicos transportan la escena al instante hacia un entorno cultural definido."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = preset.defaultBehavior,
                    category = MoodCategory.WORLD
                )
            }

            // Sci-Fi / Space / Cyber / Tech
            containsAny(
                lower,
                "sci-fi", "scifi", "space", "ship", "cyber", "neon", "future", "robot", "ai",
                "espace", "vaisseau", "futur", "espacio", "فضاء", "مستقبل", "سفينة", "إلكتروني"
            ) -> {
                val isCyber = containsAny(lower, "cyber", "neon", "chase", "pulse", "synth")
                val preset = if (isCyber) SynthPreset.CYBER_PULSE else SynthPreset.STARSHIP_HUM
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Sci-Fi & Futuristic", "Science-Fiction & Futur", "خيال علمي ومستقبلي", "Ciencia ficción y futuro"),
                    musicalStyle = preset.displayName,
                    bpmRange = preset.defaultBpm,
                    dramaticReasoning = localized(
                        lang,
                        "Clean sub-harmonic hull drones or analog synth pulses establish a futuristic world without overpowering dialogue.",
                        "Un bourdonnement de vaisseau ou une pulsation analogique installe un décor futuriste tout en laissant la voix claire.",
                        "يمنح الطنين الفضائي أو النبض الإلكتروني خلفية تقنية واضحة مع إبقاء الحوار مسموعاً بنقاء.",
                        "Un zumbido espacial o pulso analógico establece un ambiente futurista sin competir con el diálogo."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.LOOP,
                    category = MoodCategory.SCIFI
                )
            }

            // Foley / Door Knock / Bell / Applause
            containsAny(
                lower,
                "knock", "door", "bell", "chime", "alert", "applause", "clapping", "curtain call",
                "frapper", "porte", "cloche", "applaud", "rideau", "puerta", "aplausos",
                "طرق", "باب", "جرس", "تصفيق"
            ) -> {
                val preset = when {
                    containsAny(lower, "applause", "clap", "curtain call", "applaud", "aplausos", "تصفيق") -> SynthPreset.APPLAUSE_BURST
                    containsAny(lower, "bell", "chime", "alert", "cloche", "جرس", "تنبيه") -> SynthPreset.STAGE_ALERT
                    else -> SynthPreset.WOOD_KNOCK
                }
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Stage Foley & Cue", "Bruitage & Repère scénique", "مؤثر مسرحي فوري", "Efecto escénico / Foley"),
                    musicalStyle = preset.displayName,
                    bpmRange = "One-Shot SFX",
                    dramaticReasoning = localized(
                        lang,
                        "A crisp realistic cue anchors the action on stage and gives performers an exact timing mark.",
                        "Un bruitage précis ancre l'action scénique et offre aux comédiens un repère rythmique immédiat.",
                        "يمنح المؤثر الفوري إشارة توقيت دقيقة للممثلين ويعزز واقعية الحدث على الخشبة.",
                        "Un efecto nítido ancla la acción en escena y brinda una señal exacta a los intérpretes."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.SFX,
                    category = MoodCategory.SUSPENSE
                )
            }

            // Nature: Ocean / Forest / Fire / Rain / Wind
            containsAny(
                lower,
                "ocean", "sea", "wave", "beach", "forest", "woods", "cricket", "night", "fire",
                "campfire", "rain", "wind", "mer", "vague", "forêt", "feu", "pluie", "vent",
                "mar", "bosque", "fuego", "lluvia", "viento", "بحر", "موج", "غابة", "نار", "مطر", "رياح"
            ) -> {
                val preset = when {
                    containsAny(lower, "ocean", "sea", "wave", "mer", "vague", "mar", "بحر", "موج") -> SynthPreset.OCEAN_WAVES
                    containsAny(lower, "forest", "woods", "cricket", "forêt", "bosque", "غابة") -> SynthPreset.FOREST_NIGHT
                    containsAny(lower, "fire", "campfire", "hearth", "feu", "fuego", "نار", "موقد") -> SynthPreset.CRACKLING_FIRE
                    containsAny(lower, "rain", "pluie", "lluvia", "مطر") -> SynthPreset.STEADY_RAIN
                    else -> SynthPreset.NIGHT_WIND
                }
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Environmental Ambience", "Ambiance naturelle", "بيئة وأجواء طبيعية", "Ambiente natural"),
                    musicalStyle = preset.displayName,
                    bpmRange = preset.defaultBpm,
                    dramaticReasoning = localized(
                        lang,
                        "Natural acoustic textures build spatial depth on stage while remaining unobtrusive beneath spoken lines.",
                        "Les textures naturelles créent une profondeur spatiale sur scène tout en restant douces sous les dialogues.",
                        "تمنح المؤثرات البيئية الطبيعية عمقاً مكانياً للمسرح مع الحفاظ على وضوح الحوار.",
                        "Las texturas naturales construyen profundidad espacial en escena sin interferir con el texto."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.LOOP,
                    category = preset.defaultCategory
                )
            }

            // Suspense / Clock / Mystery / Tension
            containsAny(
                lower,
                "suspense", "tension", "clock", "tick", "countdown", "mystery", "dark", "secret",
                "thriller", "suspens", "horloge", "mystère", "sombre", "compte à rebours",
                "suspenso", "reloj", "misterio", "توتر", "غموض", "ساعة", "ترقب", "ظلام"
            ) -> {
                val isClock = containsAny(lower, "clock", "tick", "time", "countdown", "horloge", "temps", "reloj", "ساعة", "وقت")
                val preset = if (isClock) SynthPreset.TICKING_CLOCK else SynthPreset.SUSPENSE_PULSE
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Suspense & Tension", "Suspense & Tension", "توتر وترقب", "Suspenso y tensión"),
                    musicalStyle = preset.displayName,
                    bpmRange = preset.defaultBpm,
                    dramaticReasoning = localized(
                        lang,
                        "Steady rhythmic momentum heightens urgency and psychological pressure before a reveal.",
                        "Une pulsation régulière accentue l'urgence dramatique et la pression psychologique avant la révélation.",
                        "يرفع الإيقاع المنتظم من حدة الترقب والضغط النفسي تمهيداً للحظة الكشف.",
                        "El pulso constante intensifica la urgencia dramática antes de la revelación."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.LOOP,
                    category = MoodCategory.SUSPENSE
                )
            }

            // Sorrow / Grief / Sadness
            containsAny(
                lower,
                "sorrow", "sad", "grief", "cry", "farewell", "lonely", "loss", "triste", "deuil",
                "adieu", "solitude", "larme", "tristeza", "adiós", "حزن", "وداع", "بكاء", "ألم", "فراق"
            ) -> {
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Sorrow & Grief", "Tristesse & Mélancolie", "حزن وشجن", "Tristeza y duelo"),
                    musicalStyle = localized(lang, "Chamber Minor-Add9 String Swell", "Cordes mineures mélancoliques", "أوتار حزينة هادئة", "Cuerdas menores melancólicas"),
                    bpmRange = "52–62 BPM",
                    dramaticReasoning = localized(
                        lang,
                        "Slow harmonic swells give actors emotional breathing room during quiet, vulnerable monologues.",
                        "Les nappes lentes offrent un soutien émotionnel délicat lors des monologues intimes et fragiles.",
                        "تمنح التموجات الوترية البطيئة مساحة عاطفية صادقة للحظات البوح والوداع.",
                        "Los crescendos suaves acompañan los monólogos íntimos sin saturar la escena."
                    ),
                    cueTitle = SynthPreset.SORROW_STRINGS.displayName,
                    cueDescription = snippet,
                    preset = SynthPreset.SORROW_STRINGS,
                    behavior = CueBehavior.LOOP,
                    category = MoodCategory.SORROW
                )
            }

            // Hopeful / Royal / Triumph / Ending
            containsAny(
                lower,
                "hope", "hopeful", "ending", "dawn", "triumph", "royal", "king", "queen", "victory",
                "espoir", "fin", "aube", "triomphe", "royal", "roi", "victoire",
                "esperanza", "final", "victoria", "أمل", "نهاية", "فجر", "فرح", "انتصار", "ملكي"
            ) -> {
                val isRoyal = containsAny(lower, "royal", "king", "queen", "throne", "coronation", "roi", "reine", "rey", "ملك")
                val preset = if (isRoyal) SynthPreset.ROYAL_FANFARE_BED else SynthPreset.HOPEFUL_PAD
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Hopeful / Grand Finale", "Espoir / Grand Final", "أمل / ختام مهيب", "Esperanza / Gran final"),
                    musicalStyle = preset.displayName,
                    bpmRange = preset.defaultBpm,
                    dramaticReasoning = localized(
                        lang,
                        "Open major-9th and regal fifth harmonies lift the emotional arc toward resolution and applause.",
                        "Les accords ouverts et chaleureux élèvent la courbe dramatique vers la résolution et le final.",
                        "ترفع التناغمات الدافئة والمفتوحة القوس الدرامي نحو الحل والإشراق في ختام العرض.",
                        "Las armonías abiertas y cálidas elevan el arco dramático hacia la resolución final."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.LOOP,
                    category = MoodCategory.HOPEFUL
                )
            }

            // Default Calm / Dream / Opening
            else -> {
                val isDream = containsAny(lower, "dream", "ghost", "angel", "choir", "vision", "rêve", "esprit", "sueño", "حلم", "طيف")
                val preset = if (isDream) SynthPreset.MYSTIC_CHOIR else SynthPreset.AMBIENT_DRONE
                AdvisorRecommendation(
                    detectedMood = localized(lang, "Calm Opening / Atmosphere", "Ouverture calme / Atmosphère", "افتتاحية هادئة / أجواء", "Apertura tranquila / Atmósfera"),
                    musicalStyle = preset.displayName,
                    bpmRange = preset.defaultBpm,
                    dramaticReasoning = localized(
                        lang,
                        "A gentle harmonic bed settles the auditorium and opens the world of the play smoothly.",
                        "Un tapis harmonique doux installe l'écoute dans la salle et ouvre l'univers de la pièce en douceur.",
                        "تهيئ الخلفية الصوتية الهادئة القاعة وتدخل الجمهور بسلاسة إلى أجواء المسرحية.",
                        "Un colchón armónico suave prepara al público y abre el mundo de la obra con naturalidad."
                    ),
                    cueTitle = preset.displayName,
                    cueDescription = snippet,
                    preset = preset,
                    behavior = CueBehavior.LOOP,
                    category = MoodCategory.CALM
                )
            }
        }
    }

    private fun localized(lang: String, en: String, fr: String, ar: String, es: String): String {
        return when (lang) {
            "fr" -> fr
            "ar" -> ar
            "es" -> es
            else -> en
        }
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
