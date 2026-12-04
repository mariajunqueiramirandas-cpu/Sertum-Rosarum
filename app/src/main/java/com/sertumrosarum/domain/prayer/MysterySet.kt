package com.sertumrosarum.domain.prayer

import java.time.DayOfWeek

data class Mystery(
    val title: String,
    val scripture: String,
    val fruit: String,
    /** Traditional wording after “nós contemplamos”; chaplets can omit it and use [titleInSentence]. */
    val contemplationTitle: String? = null,
) {
    /** The title as it reads mid-sentence: only a leading article loses its capital, never a name. */
    val titleInSentence: String get() =
        if (title.substringBefore(' ') in setOf("A", "O", "As", "Os")) title.replaceFirstChar { it.lowercase() } else title

    val announcementTitle: String get() = contemplationTitle ?: titleInSentence

    /** The fruit as it reads mid-sentence, keeping holy names capitalised. */
    val fruitInSentence: String get() = fruit.replaceFirstChar { it.lowercase() }
}

enum class MysterySet(
    val label: String,
    val singular: String,
    val contemplation: String,
    val invitation: String,
    val days: String,
    val mysteries: List<Mystery>,
) {
    JOYFUL(
        "Gozosos", "Gozoso", "A alegria de acolher o amor.",
        "Com Maria, contemple a alegria de Deus que vem habitar entre nós.", "SEGUNDA E SÁBADO",
        listOf(
            Mystery("A Anunciação", "Lc 1, 26–38", "Humildade", "a Anunciação do Arcanjo São Gabriel à Virgem Maria"),
            Mystery("A Visitação", "Lc 1, 39–56", "Amor ao próximo", "a Visitação de Nossa Senhora à sua prima Santa Isabel"),
            Mystery("O Nascimento de Jesus", "Lc 2, 1–20", "Desprendimento", "o Nascimento do Menino Jesus em Belém"),
            Mystery("A Apresentação no Templo", "Lc 2, 22–38", "Obediência", "a Apresentação do Menino Jesus no Templo"),
            Mystery("O Encontro de Jesus no Templo", "Lc 2, 41–52", "Busca de Deus", "a Perda e o Encontro do Menino Jesus no Templo"),
        ),
    ),
    LUMINOUS(
        "Luminosos", "Luminoso", "Deixe a luz encontrar você.",
        "Com Maria, contemple a luz de Cristo que se revela ao mundo.", "QUINTA-FEIRA",
        listOf(
            Mystery("O Batismo de Jesus", "Mt 3, 13–17", "Abertura ao Espírito", "o Batismo de Jesus no Jordão"),
            Mystery("As Bodas de Caná", "Jo 2, 1–12", "Confiança em Maria", "as Bodas de Caná"),
            Mystery("O Anúncio do Reino", "Mc 1, 14–15", "Conversão", "o Anúncio do Reino de Deus"),
            Mystery("A Transfiguração", "Mt 17, 1–9", "Escuta de Cristo", "a Transfiguração de Jesus"),
            Mystery("A Instituição da Eucaristia", "Lc 22, 14–20", "Amor à Eucaristia", "a Instituição da Eucaristia"),
        ),
    ),
    SORROWFUL(
        "Dolorosos", "Doloroso", "O amor permanece na entrega.",
        "Com Maria, permaneça junto a Jesus no caminho do amor que se entrega.", "TERÇA E SEXTA",
        listOf(
            Mystery("A Agonia no Horto", "Mt 26, 36–46", "Confiança em Deus", "a Agonia de Jesus no Horto das Oliveiras"),
            Mystery("A Flagelação de Jesus", "Jo 19, 1", "Pureza de coração", "a Flagelação de Jesus atado à coluna"),
            Mystery("A Coroação de Espinhos", "Mt 27, 27–31", "Mansidão", "a Coroação de Espinhos"),
            Mystery("Jesus Carrega a Cruz", "Jo 19, 16–17", "Perseverança", "Jesus carregando a Cruz a caminho do Calvário"),
            Mystery("A Crucificação e Morte de Jesus", "Jo 19, 25–30", "Amor e perdão", "a Crucificação e Morte de Nosso Senhor Jesus Cristo"),
        ),
    ),
    GLORIOUS(
        "Gloriosos", "Glorioso", "A esperança floresce de novo.",
        "Com Maria, contemple a vida que vence a morte e renova a esperança.", "QUARTA E DOMINGO",
        listOf(
            Mystery("A Ressurreição de Jesus", "Jo 20, 1–18", "Fé", "a Ressurreição de Jesus"),
            Mystery("A Ascensão do Senhor", "At 1, 6–11", "Esperança", "a Ascensão de Jesus ao Céu"),
            Mystery("A Vinda do Espírito Santo", "At 2, 1–13", "Caridade", "a Descida do Espírito Santo sobre os Apóstolos"),
            Mystery("A Assunção de Maria", "Lc 1, 46–55", "União com Deus", "a Assunção de Nossa Senhora ao Céu"),
            Mystery("A Coroação de Maria", "Ap 12, 1", "Confiança em Maria", "a Coroação de Maria como Rainha do Céu e da Terra"),
        ),
    );

    companion object {
        fun forDay(day: DayOfWeek): MysterySet = when (day) {
            DayOfWeek.MONDAY, DayOfWeek.SATURDAY -> JOYFUL
            DayOfWeek.THURSDAY -> LUMINOUS
            DayOfWeek.TUESDAY, DayOfWeek.FRIDAY -> SORROWFUL
            DayOfWeek.WEDNESDAY, DayOfWeek.SUNDAY -> GLORIOUS
        }
    }
}
