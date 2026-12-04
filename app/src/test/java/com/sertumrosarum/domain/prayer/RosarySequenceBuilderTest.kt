package com.sertumrosarum.domain.prayer

import java.time.DayOfWeek
import org.junit.Assert.*
import org.junit.Test

class RosarySequenceBuilderTest {
    @Test fun `each mystery set has the complete traditional Brazilian rosary sequence`() {
        MysterySet.entries.forEach { set ->
            val steps = RosarySequenceBuilder.build(set)
            assertEquals(105, steps.size)
            assertEquals(61, steps.count { it.isPhysicalBead })
            assertEquals(54, steps.count { it.prayer == FixedPrayer.HAIL_MARY })
            assertEquals(7, steps.count { it.prayer == FixedPrayer.OUR_FATHER })
            assertEquals(7, steps.count { it.prayer == FixedPrayer.GLORY_BE })
            assertEquals(5, steps.count { it.prayer == FixedPrayer.FATIMA })
            assertEquals(FixedPrayer.SIGN_OF_CROSS, steps.first().prayer)
            assertEquals(FixedPrayer.SIGN_OF_CROSS, steps.last().prayer)
        }
    }

    @Test fun `opening prayers are ordered and the three Ave Marias carry the theological virtues`() {
        val sequence = RosarySequenceBuilder.build(MysterySet.JOYFUL)
        val steps = sequence.takeWhile { it.phase == PrayerPhase.INTRODUCTION }
        assertEquals(listOf(FixedPrayer.SIGN_OF_CROSS, FixedPrayer.OFFERING, FixedPrayer.CREED, FixedPrayer.OUR_FATHER,
            FixedPrayer.HAIL_MARY, FixedPrayer.HAIL_MARY, FixedPrayer.HAIL_MARY, FixedPrayer.GLORY_BE), steps.map { it.prayer })
        assertEquals(listOf("Pela fé", "Pela esperança", "Pela caridade"), steps.filter { it.beadIndex != null }.map { it.intention })
        assertTrue(sequence[steps.size].isAnnouncement)
    }

    @Test fun `every decade includes its own announcement ten beads and both closing prayers`() {
        MysterySet.entries.forEach { set ->
            val sequence = RosarySequenceBuilder.build(set)
            repeat(5) { decade ->
                val steps = sequence.filter { it.decadeIndex == decade }
                assertEquals(14, steps.size)
                assertNull(steps.first().prayer)
                assertEquals(set.mysteries[decade], steps.first().mystery)
                assertEquals(FixedPrayer.OUR_FATHER, steps[1].prayer)
                assertEquals((0..9).toList(), steps.filter { it.prayer == FixedPrayer.HAIL_MARY }.map { it.beadIndex })
                assertEquals(FixedPrayer.GLORY_BE, steps[12].prayer)
                assertEquals(FixedPrayer.FATIMA, steps[13].prayer)
            }
            assertEquals(FixedPrayer.SIGN_OF_CROSS, sequence.last().prayer)
            assertTrue(sequence.any { it.reading == DevotionalPrayer.HOLY_FATHER_INTENTIONS })
            assertTrue(sequence.any { it.reading == DevotionalPrayer.CHURCH_POPE_AND_COUNTRY })
            assertTrue(sequence.any { it.reading?.title?.startsWith("Pedidos finais") == true })
            assertTrue(sequence.any { it.reading?.title?.startsWith("Invocações finais") == true })
        }
    }

    @Test fun `mystery announcements keep holy names capitalised`() {
        val luminous = RosarySequenceBuilder.build(MysterySet.LUMINOUS).filter { it.isAnnouncement }
        assertEquals("No segundo mistério luminoso nós contemplamos as Bodas de Caná.\n\nFruto deste mistério: confiança em Maria.", luminous[1].text)
        val sorrowful = RosarySequenceBuilder.build(MysterySet.SORROWFUL).filter { it.isAnnouncement }
        assertEquals("No primeiro mistério doloroso nós contemplamos a Agonia de Jesus no Horto das Oliveiras.\n\nFruto deste mistério: confiança em Deus.", sorrowful[0].text)
        assertEquals("No quarto mistério doloroso nós contemplamos Jesus carregando a Cruz a caminho do Calvário.\n\nFruto deste mistério: perseverança.", sorrowful[3].text)
    }

    @Test fun `single decade announces the ordinal of the chosen mystery`() {
        val announcement = RosarySequenceBuilder.buildSingleDecade(MysterySet.GLORIOUS, 3).first { it.isAnnouncement }
        assertTrue(announcement.text.startsWith("No quarto mistério glorioso nós contemplamos"))
    }

    @Test fun `single decade and full rosary reserve Fatima for the end of each decade`() {
        listOf(
            RosarySequenceBuilder.buildSingleDecade(MysterySet.GLORIOUS, 3) to 1,
            RosarySequenceBuilder.buildFullRosary() to 20,
        ).forEach { (sequence, decadeCount) ->
            val decades = sequence.filter { it.phase == PrayerPhase.DECADE }.groupBy { it.decadeIndex }
            assertEquals(decadeCount, decades.size)
            assertEquals(decadeCount, sequence.count { it.prayer == FixedPrayer.FATIMA })
            decades.values.forEach { steps ->
                assertEquals(listOf(FixedPrayer.GLORY_BE, FixedPrayer.FATIMA), steps.takeLast(2).map { it.prayer })
            }
        }
    }

    @Test fun `automatic mystery resolver covers every day of the week`() {
        val expected = listOf(MysterySet.JOYFUL, MysterySet.SORROWFUL, MysterySet.GLORIOUS, MysterySet.LUMINOUS, MysterySet.SORROWFUL, MysterySet.JOYFUL, MysterySet.GLORIOUS)
        DayOfWeek.entries.forEachIndexed { index, day -> assertEquals(expected[index], MysterySet.forDay(day)) }
    }

    @Test fun `the twenty mysteries have scripture and fruits and all fixed prayers have complete text`() {
        assertEquals(20, MysterySet.entries.flatMap { it.mysteries }.map { it.title }.distinct().size)
        assertTrue(MysterySet.entries.flatMap { it.mysteries }.all { it.scripture.isNotBlank() && it.fruit.isNotBlank() })
        assertTrue(FixedPrayer.entries.all { it.text.length > 50 && it.title.isNotBlank() })
    }
}
