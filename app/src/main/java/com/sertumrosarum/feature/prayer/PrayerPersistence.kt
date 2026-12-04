package com.sertumrosarum.feature.prayer

import com.sertumrosarum.data.garden.*
import com.sertumrosarum.domain.lumen.CatechistSource
import com.sertumrosarum.domain.lumen.CustomRosaryDecade
import com.sertumrosarum.domain.lumen.CustomRosaryDepth
import com.sertumrosarum.domain.lumen.CustomRosaryOptions
import com.sertumrosarum.domain.lumen.CustomRosarySupplement
import com.sertumrosarum.domain.prayer.*
import com.sertumrosarum.feature.guides.PrayerGuide
import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

data class OfferedIntention(val id: String, val title: String, val thanksgiving: Boolean = false)

/** A Java-standard, escaped text format keeps session serialization independent of Android APIs. */
internal fun PrayerUiState.snapshot(): String = StringWriter().also { writer ->
    Properties().apply {
        setProperty("formatVersion", "2"); setProperty("revision", revision.toString())
        setProperty("guide", sessionGuide.name); setProperty("set", sessionSet.name); setProperty("mode", sessionMode.name)
        setProperty("focusMystery", sessionFocusMystery.toString())
        setProperty("index", stepIndex.toString()); setProperty("started", requireNotNull(startedAt).toString())
        finishedAt?.let { setProperty("finished", it.toString()) }; setProperty("id", requireNotNull(sessionId))
        setProperty("eyes", eyesClosed.toString()); setProperty("meditated", meditated.toString())
        setProperty("count", offeredIntentions.size.toString())
        offeredIntentions.forEachIndexed { i, item -> setProperty("id.$i", item.id); setProperty("title.$i", item.title); setProperty("thanks.$i", item.thanksgiving.toString()) }
        customSupplement?.let { supplement ->
            setProperty("custom", "true")
            setProperty("custom.summary", supplement.userIntentionSummary)
            setProperty("custom.offering", supplement.personalizedOffering)
            supplement.preparatoryPrayer?.let { setProperty("custom.preparatory", it) }
            supplement.closingPrayer?.let { setProperty("custom.closing", it) }
            setProperty("custom.eyes", supplement.suggestEyesClosed.toString())
            setProperty("custom.persona", supplement.personaId)
            setProperty("custom.offline", supplement.isOfflineFallback.toString())
            setProperty("custom.depth", supplement.options.depth.name)
            setProperty("custom.extra", supplement.options.extraPrayersPerDecade.toString())
            setProperty("custom.beads.personal", supplement.options.personalizeEachBead.toString())
            setProperty("custom.final.enabled", supplement.options.generateFinalInvocations.toString())
            setProperty("custom.closing.enabled", supplement.options.generateClosingPrayer.toString())
            setProperty("custom.save", supplement.options.saveGeneratedPrayer.toString())
            setProperty("custom.decades", supplement.decades.size.toString())
            supplement.decades.forEachIndexed { index, decade ->
                val prefix = "custom.d.$index"
                setProperty("$prefix.number", decade.mysteryNumber.toString())
                setProperty("$prefix.reflection", decade.adaptedReflection)
                setProperty("$prefix.fruit", decade.spiritualFruitApplication)
                setProperty("$prefix.beads", decade.beadMeditations.size.toString())
                decade.beadMeditations.forEachIndexed { bead, text -> setProperty("$prefix.bead.$bead", text) }
                setProperty("$prefix.additional", decade.additionalPrayers.size.toString())
                decade.additionalPrayers.forEachIndexed { prayer, text -> setProperty("$prefix.prayer.$prayer", text) }
            }
            setProperty("custom.finals", supplement.finalInvocations.size.toString())
            supplement.finalInvocations.forEachIndexed { index, text -> setProperty("custom.final.$index", text) }
            setProperty("custom.sources", supplement.researchSources.size.toString())
            supplement.researchSources.forEachIndexed { index, source ->
                setProperty("custom.source.$index.title", source.title); setProperty("custom.source.$index.url", source.url)
            }
        }
    }.store(writer, null)
}.toString()

internal inline fun <reified T : Enum<T>> enumOr(value: String?, fallback: T): T = enumValues<T>().firstOrNull { it.name == value } ?: fallback

private fun restoreCustomSupplement(p: Properties, set: com.sertumrosarum.domain.prayer.MysterySet): CustomRosarySupplement? {
    if (p.getProperty("custom") != "true") return null
    val decadeCount = p.getProperty("custom.decades")?.toIntOrNull()?.coerceIn(0, 10) ?: 0
    val decades = (0 until decadeCount).map { index ->
        val prefix = "custom.d.$index"
        val beads = (0 until (p.getProperty("$prefix.beads")?.toIntOrNull()?.coerceIn(0, 10) ?: 0))
            .mapNotNull { p.getProperty("$prefix.bead.$it") }
        val additional = (0 until (p.getProperty("$prefix.additional")?.toIntOrNull()?.coerceIn(0, 3) ?: 0))
            .mapNotNull { p.getProperty("$prefix.prayer.$it") }
        CustomRosaryDecade(
            mysteryNumber = p.getProperty("$prefix.number")?.toIntOrNull()?.coerceIn(1, 5) ?: (index + 1),
            adaptedReflection = p.getProperty("$prefix.reflection").orEmpty(),
            spiritualFruitApplication = p.getProperty("$prefix.fruit").orEmpty(),
            beadMeditations = beads,
            additionalPrayers = additional,
        )
    }
    val finals = (0 until (p.getProperty("custom.finals")?.toIntOrNull()?.coerceIn(0, 8) ?: 0))
        .mapNotNull { p.getProperty("custom.final.$it") }
    val sources = (0 until (p.getProperty("custom.sources")?.toIntOrNull()?.coerceIn(0, 8) ?: 0))
        .mapNotNull { index ->
            val title = p.getProperty("custom.source.$index.title")
            val url = p.getProperty("custom.source.$index.url")
            if (title.isNullOrBlank() || url.isNullOrBlank()) null else CatechistSource(title, url)
        }
    return CustomRosarySupplement(
        mysterySet = set,
        userIntentionSummary = requireNotNull(p.getProperty("custom.summary")),
        personalizedOffering = requireNotNull(p.getProperty("custom.offering")),
        preparatoryPrayer = p.getProperty("custom.preparatory"),
        suggestEyesClosed = p.getProperty("custom.eyes").toBoolean(),
        decades = decades,
        finalInvocations = finals,
        closingPrayer = p.getProperty("custom.closing"),
        options = CustomRosaryOptions(
            depth = enumOr(p.getProperty("custom.depth"), CustomRosaryDepth.PERSONAL),
            extraPrayersPerDecade = p.getProperty("custom.extra")?.toIntOrNull() ?: 1,
            personalizeEachBead = p.getProperty("custom.beads.personal")?.toBoolean() ?: true,
            generateFinalInvocations = p.getProperty("custom.final.enabled")?.toBoolean() ?: true,
            generateClosingPrayer = p.getProperty("custom.closing.enabled")?.toBoolean() ?: true,
            saveGeneratedPrayer = p.getProperty("custom.save").toBoolean(),
        ),
        researchSources = sources,
        personaId = p.getProperty("custom.persona").orEmpty().ifBlank { com.sertumrosarum.domain.lumen.CatechistPersona.DEFAULT.id },
        isOfflineFallback = p.getProperty("custom.offline").toBoolean(),
    )
}

internal fun restorePrayer(snapshot: String, base: PrayerUiState): PrayerUiState? = runCatching {
    val p = Properties().apply { load(StringReader(snapshot)) }
    val formatVersion = p.getProperty("formatVersion")
    val guide = enumOr(p.getProperty("guide"), PrayerGuide.TRADITIONAL)
    require(formatVersion == "2" || (formatVersion == "1" && !guide.script.isRosary))
    val set = enumOr(p.getProperty("set"), base.selectedSet)
    val focus = (p.getProperty("focusMystery")?.toIntOrNull() ?: 0).coerceIn(0, 4)
    val count = p.getProperty("count").toInt().also { require(it in 0..10000) }
    val supplement = restoreCustomSupplement(p, set)
    val sequenceSize = weaveCustomPrayers(guide.script.build(set, focus), supplement).size
    base.copy(
        sessionId = requireNotNull(p.getProperty("id")).also { require(it.isNotBlank()) },
        revision = p.getProperty("revision").toLong().coerceAtLeast(0),
        sessionGuide = guide,
        sessionSet = set,
        sessionFocusMystery = focus,
        sessionMode = enumOr(p.getProperty("mode"), base.selectedMode),
        stepIndex = p.getProperty("index").toInt().coerceIn(0, sequenceSize - 1),
        startedAt = p.getProperty("started").toLong(),
        finishedAt = p.getProperty("finished")?.toLong(),
        eyesClosed = p.getProperty("eyes").toBoolean(),
        meditated = p.getProperty("meditated").toBoolean(),
        offeredIntentions = (0 until count).map { i -> OfferedIntention(requireNotNull(p.getProperty("id.$i")), requireNotNull(p.getProperty("title.$i")), p.getProperty("thanks.$i").toBoolean()) },
        customSupplement = supplement,
    )
}.getOrNull()

internal suspend fun GardenRepository.persistPrayer(state: PrayerUiState) {
    storePrayerPreferences(
        state.themeMode.name,
        state.language.name,
        state.meditated,
        state.hapticsEnabled,
        state.selectedMode.name,
        state.readingScale.name,
        state.volumeKeysEnabled,
    )
    val id = state.sessionId ?: return
    val started = state.startedAt ?: return
    saveCrown(PrayerSessionEntity(id, started, state.finishedAt, state.sessionGuide.name, state.sessionSet.name, state.sessionMode.name,
        state.stepIndex, state.groupCount, if (state.finishedAt == null) "ACTIVE" else "COMPLETED", state.snapshot()),
        state.offeredIntentions.map { SessionIntentionEntity(id, it.id, it.title, it.thanksgiving) })
}
