package com.sertumrosarum.domain.prayer

enum class PrayerPhase { INTRODUCTION, DECADE, CLOSING }

/** An immutable reading or a responsive invocation, separate from fixed prayer texts. */
data class PrayerReading(val title: String, val text: String, val response: String? = null, val soloText: String = text) {
    fun textFor(mode: PrayerMode): String = if (mode == PrayerMode.SOLO) soloText else text
}

private val PortugueseOrdinals = listOf("primeiro", "segundo", "terceiro", "quarto", "quinto")

data class PrayerStep(
    val prayer: FixedPrayer? = null,
    val phase: PrayerPhase,
    val decadeIndex: Int? = null,
    val beadIndex: Int? = null,
    val beadCount: Int = 0,
    val mystery: Mystery? = null,
    val intention: String? = null,
    val reading: PrayerReading? = null,
    val physicalBead: Boolean = prayer == FixedPrayer.OUR_FATHER || prayer == FixedPrayer.HAIL_MARY,
    /** Explicit mystery set for multi-set sequences like the Full 20-Mystery Rosary. */
    val mysterySet: MysterySet? = null,
    /** Ordinal within the mystery set when it differs from the navigation group, as in a chosen single decade. */
    val mysteryOrdinal: Int? = null,
) {
    val title: String get() = prayer?.title ?: reading?.title ?: requireNotNull(mystery).title
    val text: String get() {
        prayer?.let { return it.text }
        reading?.let { return it.text }
        val currentMystery = requireNotNull(mystery)
        val set = mysterySet
        if (set != null && decadeIndex != null) {
            val ordinal = PortugueseOrdinals[((mysteryOrdinal ?: decadeIndex) % 5 + 5) % 5]
            return "No $ordinal mistério ${set.singular.lowercase()} nós contemplamos ${currentMystery.announcementTitle}.\n\nFruto deste mistério: ${currentMystery.fruitInSentence}."
        }
        return "Contemple ${currentMystery.titleInSentence}.\n\nFruto deste mistério: ${currentMystery.fruitInSentence}."
    }
    val isPhysicalBead: Boolean get() = physicalBead
    val isSmallBead: Boolean get() = beadIndex != null
    val isAnnouncement: Boolean get() = mystery != null && prayer == null && reading == null
}

object RosarySequenceBuilder {
    /**
     * The traditional Brazilian Rosary: the opening jaculatória, five contemplative decades,
     * the closing prayer of the Rosary, prayers for the Holy Father, final petitions and invocations.
     *
     * [afterSalve] inserts script-specific readings (such as the Loreto litany or a themed closing)
     * immediately after the Salve Rainha and before the shared final intercessions.
     */
    fun build(
        set: MysterySet,
        completeJaculatories: Boolean = false,
        afterSalve: List<PrayerReading> = emptyList(),
    ): List<PrayerStep> = buildList {
        addOpening()
        set.mysteries.forEachIndexed { decade, mystery ->
            addDecade(set, decade, mystery, completeJaculatories)
        }
        addClosing(afterSalve)
    }

    /** A serene single-decade Rosary focused on one chosen mystery (0..4) of [set]. */
    fun buildSingleDecade(set: MysterySet, mysteryIndex: Int = 0): List<PrayerStep> = buildList {
        val index = mysteryIndex.coerceIn(0, set.mysteries.lastIndex)
        val mystery = set.mysteries[index]
        add(PrayerStep(FixedPrayer.SIGN_OF_CROSS, PrayerPhase.INTRODUCTION))
        add(PrayerStep(FixedPrayer.OFFERING, PrayerPhase.INTRODUCTION))
        add(PrayerStep(phase = PrayerPhase.DECADE, decadeIndex = 0, mystery = mystery, mysterySet = set, mysteryOrdinal = index))
        add(PrayerStep(FixedPrayer.OUR_FATHER, PrayerPhase.DECADE, 0, mystery = mystery, mysterySet = set))
        repeat(10) { bead ->
            add(PrayerStep(FixedPrayer.HAIL_MARY, PrayerPhase.DECADE, 0, bead, 10, mystery, mysterySet = set))
        }
        add(PrayerStep(FixedPrayer.GLORY_BE, PrayerPhase.DECADE, 0, mystery = mystery, mysterySet = set))
        add(PrayerStep(FixedPrayer.FATIMA, PrayerPhase.DECADE, 0, mystery = mystery, mysterySet = set))
        add(PrayerStep(phase = PrayerPhase.DECADE, decadeIndex = 0, mystery = mystery, reading = DevotionalPrayer.MARY_MOTHER_OF_GRACE, mysterySet = set))
        addClosing(emptyList(), concise = true)
    }

    /** The complete 20-mystery Rosary across all four sets: Joyful, Luminous, Sorrowful, and Glorious. */
    fun buildFullRosary(): List<PrayerStep> = buildList {
        addOpening()
        var decade = 0
        MysterySet.entries.forEach { set ->
            set.mysteries.forEach { mystery ->
                addDecade(set, decade, mystery, completeJaculatories = false)
                decade++
            }
        }
        addClosing(emptyList())
    }

    private fun MutableList<PrayerStep>.addOpening() {
        fun introductory(prayer: FixedPrayer) = add(PrayerStep(prayer, PrayerPhase.INTRODUCTION))
        introductory(FixedPrayer.SIGN_OF_CROSS)
        introductory(FixedPrayer.OFFERING)
        introductory(FixedPrayer.CREED)
        introductory(FixedPrayer.OUR_FATHER)
        listOf("Pela fé", "Pela esperança", "Pela caridade").forEachIndexed { index, virtue ->
            add(PrayerStep(FixedPrayer.HAIL_MARY, PrayerPhase.INTRODUCTION, beadIndex = index, beadCount = 3, intention = virtue))
        }
        introductory(FixedPrayer.GLORY_BE)
        introductory(FixedPrayer.FATIMA)
        add(PrayerStep(phase = PrayerPhase.INTRODUCTION, reading = DevotionalPrayer.MARY_MOTHER_OF_GRACE))
    }

    private fun MutableList<PrayerStep>.addDecade(
        set: MysterySet,
        decade: Int,
        mystery: Mystery,
        completeJaculatories: Boolean,
    ) {
        add(PrayerStep(phase = PrayerPhase.DECADE, decadeIndex = decade, mystery = mystery, mysterySet = set))
        add(PrayerStep(FixedPrayer.OUR_FATHER, PrayerPhase.DECADE, decade, mystery = mystery, mysterySet = set))
        repeat(10) { bead ->
            add(PrayerStep(FixedPrayer.HAIL_MARY, PrayerPhase.DECADE, decade, bead, 10, mystery, mysterySet = set))
        }
        add(PrayerStep(FixedPrayer.GLORY_BE, PrayerPhase.DECADE, decade, mystery = mystery, mysterySet = set))
        add(PrayerStep(FixedPrayer.FATIMA, PrayerPhase.DECADE, decade, mystery = mystery, mysterySet = set))
        add(PrayerStep(phase = PrayerPhase.DECADE, decadeIndex = decade, mystery = mystery, reading = DevotionalPrayer.MARY_MOTHER_OF_GRACE, mysterySet = set))
        if (completeJaculatories) {
            DevotionalPrayer.completeDecadeJaculatories.forEach { jaculatory ->
                add(PrayerStep(phase = PrayerPhase.DECADE, decadeIndex = decade, mystery = mystery, reading = jaculatory, mysterySet = set))
            }
        }
    }

    private fun MutableList<PrayerStep>.addClosing(afterSalve: List<PrayerReading>, concise: Boolean = false) {
        add(PrayerStep(FixedPrayer.THANKSGIVING, PrayerPhase.CLOSING))
        add(PrayerStep(FixedPrayer.HAIL_HOLY_QUEEN, PrayerPhase.CLOSING))
        afterSalve.forEach { add(PrayerStep(phase = PrayerPhase.CLOSING, reading = it)) }
        if (!concise) {
            add(PrayerStep(phase = PrayerPhase.CLOSING, reading = DevotionalPrayer.ROSARY_CLOSING_PRAYER))
            add(PrayerStep(phase = PrayerPhase.CLOSING, reading = DevotionalPrayer.HOLY_FATHER_INTENTIONS))
            add(PrayerStep(FixedPrayer.OUR_FATHER, PrayerPhase.CLOSING, intention = "Pelas intenções do Santo Padre"))
            add(PrayerStep(FixedPrayer.HAIL_MARY, PrayerPhase.CLOSING, intention = "Pelas intenções do Santo Padre"))
            add(PrayerStep(FixedPrayer.GLORY_BE, PrayerPhase.CLOSING))
            add(PrayerStep(phase = PrayerPhase.CLOSING, reading = DevotionalPrayer.POPE_VERSICLE))
            add(PrayerStep(phase = PrayerPhase.CLOSING, reading = DevotionalPrayer.PETER_VERSICLE))
            add(PrayerStep(phase = PrayerPhase.CLOSING, reading = DevotionalPrayer.POPE_COLLECT))
            add(PrayerStep(phase = PrayerPhase.CLOSING, reading = DevotionalPrayer.CHURCH_POPE_AND_COUNTRY))
            DevotionalPrayer.finalPetitions.forEach { add(PrayerStep(phase = PrayerPhase.CLOSING, reading = it)) }
            DevotionalPrayer.finalInvocations.forEach { add(PrayerStep(phase = PrayerPhase.CLOSING, reading = it)) }
        }
        add(PrayerStep(FixedPrayer.SIGN_OF_CROSS, PrayerPhase.CLOSING))
    }
}
