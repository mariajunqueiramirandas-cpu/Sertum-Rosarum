package com.sertumrosarum.domain.prayer

/** Bundled devotional texts. Variants in popular use are identified in the content notes. */
object DevotionalPrayer {
    val MARY_MOTHER_OF_GRACE = PrayerReading(
        "Maria, Mãe da Graça",
        "Maria, Mãe da Graça, Mãe de misericórdia.",
        response = "Na vida e na morte, ampara-nos, ó grande Senhora.",
    )
    val MARY_CONCEIVED_WITHOUT_SIN = PrayerReading(
        "Ó Maria concebida sem pecado",
        "Ó Maria concebida sem pecado, rogai por nós que recorremos a Vós.",
    )
    val MY_GOD_I_BELIEVE = PrayerReading(
        "Meu Deus, eu creio",
        "Meu Deus, eu creio, adoro, espero e amo-Vos. Peço-Vos perdão para os que não creem, não adoram, não esperam, não Vos amam. Amém.",
    )
    val HOLY_TRINITY_OFFERING = PrayerReading(
        "Santíssima Trindade",
        "Santíssima Trindade, Pai, Filho e Espírito Santo, eu Vos adoro profundamente e Vos ofereço o preciosíssimo Corpo, Sangue, Alma e Divindade de Jesus Cristo, presente em todos os sacrários da terra, em reparação dos ultrajes, sacrilégios e indiferenças com que Ele mesmo é ofendido. E pelos méritos infinitos do Seu Santíssimo Coração e do Imaculado Coração de Maria, peço-Vos a conversão dos pobres pecadores. Amém.",
    )
    val JESUS_MARY_JOSEPH = PrayerReading(
        "Jesus, Maria e José",
        "Jesus, Maria e José, a nossa família vossa é.",
        soloText = "Jesus, Maria e José, a minha família vossa é.",
    )
    val OUR_LADY_OF_THE_ROSARY = PrayerReading("Nossa Senhora do Rosário", "Nossa Senhora do Rosário, rogai por nós.")
    val SAINT_JOSEPH_INTERCESSION = PrayerReading("São José", "São José, rogai por nós.")

    /** Jaculatórias populares acrescentadas no Tradicional Completo, depois do Ó meu Jesus. */
    val completeDecadeJaculatories = listOf(
        MARY_CONCEIVED_WITHOUT_SIN,
        MY_GOD_I_BELIEVE,
        HOLY_TRINITY_OFFERING,
        JESUS_MARY_JOSEPH,
        OUR_LADY_OF_THE_ROSARY,
        SAINT_JOSEPH_INTERCESSION,
    )

    val ROSARY_CLOSING_PRAYER = PrayerReading(
        "Oração final do Rosário",
        "Rogai por nós, Rainha do Santíssimo Rosário.\nPara que sejamos dignos das promessas de Cristo.\n\nOremos. Ó Deus, cujo Filho Unigênito, por sua vida, morte e ressurreição, nos alcançou o prêmio da salvação eterna: concedei-nos, Vos pedimos, que, meditando estes mistérios no Santíssimo Rosário da bem-aventurada Virgem Maria, imitemos o que contêm e alcancemos o que prometem. Pelo mesmo Cristo, nosso Senhor. Amém.",
    )
    val HOLY_FATHER_INTENTIONS = PrayerReading(
        "Pelas intenções do Santo Padre",
        "Rezemos agora um Pai-Nosso, uma Ave-Maria e um Glória ao Pai pelas intenções do Santo Padre, por toda a Santa Igreja e para alcançarmos as indulgências desta santa devoção.",
        soloText = "Rezo agora um Pai-Nosso, uma Ave-Maria e um Glória ao Pai pelas intenções do Santo Padre, por toda a Santa Igreja e para alcançar as indulgências desta santa devoção.",
    )
    val POPE_VERSICLE = PrayerReading(
        "Oração pelo Santo Padre",
        "Oremos pelo nosso Santo Padre, o Papa.",
        response = "O Senhor o guarde e lhe conceda longa vida, torne-o feliz na terra e não o deixe cair sob a ira dos seus inimigos.",
    )
    val PETER_VERSICLE = PrayerReading(
        "Tu és Pedro",
        "Tu és Pedro.",
        response = "E sobre esta pedra edificarei a minha Igreja.",
    )
    val POPE_COLLECT = PrayerReading(
        "Oremos pelo Papa",
        "Oremos. Deus, pastor e guia de todos os fiéis, olhai propício para o vosso servo, o Papa, que constituístes pastor de vossa Igreja. Concedei-lhe, Vos suplicamos, a graça de edificar seus súditos com suas palavras e exemplos, a fim de que, com o rebanho que lhe foi confiado, alcance a vida eterna. Por Cristo, Senhor nosso. Amém.",
    )
    val CHURCH_POPE_AND_COUNTRY = PrayerReading(
        "Pela Igreja, pelo Santo Padre e pela Pátria",
        "Deus e Senhor nosso, protegei a vossa Igreja. Dai-lhe santos pastores e dignos ministros. Derramai as vossas bênçãos sobre o nosso Santo Padre, o Papa; sobre o nosso bispo; sobre o nosso pároco e sobre todo o clero; sobre o chefe da Nação e do Estado e sobre todas as pessoas constituídas em dignidade, para que governem com justiça. Dai ao povo brasileiro paz constante e prosperidade completa. Favorecei, com os efeitos contínuos da vossa bondade, o Brasil, este bispado, a paróquia em que habitamos, a cada um de nós em particular e a todas as pessoas por quem somos obrigados a orar ou que se recomendaram às nossas orações. Tende misericórdia das almas dos fiéis que padecem no purgatório. Dai-lhes, Senhor, o descanso e a luz eterna. Amém.",
    )

    private fun petition(title: String, call: String) =
        PrayerReading("Pedidos finais · $title", call, response = "ouvi-nos, Senhor.")

    val finalPetitions = listOf(
        petition("Pela Igreja", "Pela santa Igreja, pelo Santo Padre, pelos bispos, sacerdotes, diáconos, consagrados e missionários,"),
        petition("Pela paz e pelo Brasil", "Pela paz no mundo, pelo Brasil, pelos governantes e por todos os que sofrem com a violência e a guerra,"),
        petition("Pelas famílias e vocações", "Pelas famílias, pelos jovens, pelas vocações e por todos os que trabalham pela vida e pela dignidade humana,"),
        petition("Pelos que sofrem", "Pelos enfermos, agonizantes, prisioneiros, migrantes, desempregados e por todos os corações aflitos,"),
        petition("Pelas intenções confiadas", "Por todas as intenções confiadas a esta oração, por quem pediu oração e por aqueles a quem prometemos rezar,"),
        petition("Pelos fiéis defuntos", "Pelos fiéis defuntos, pelas almas do purgatório e por todos os que morreram sem ninguém que rezasse por eles,"),
    )

    private fun invocation(title: String, call: String, response: String) =
        PrayerReading("Invocações finais · $title", call, response = response)

    val finalInvocations = listOf(
        invocation("Sagrado Coração", "Sagrado Coração de Jesus,", "tende piedade de nós."),
        invocation("Imaculado Coração", "Imaculado Coração de Maria,", "rogai por nós."),
        invocation("Nossa Senhora do Rosário", "Nossa Senhora do Rosário,", "rogai por nós."),
        invocation("Nossa Senhora Aparecida", "Nossa Senhora Aparecida,", "rogai por nós."),
        invocation("São José", "São José,", "rogai por nós."),
        invocation("São Miguel Arcanjo", "São Miguel Arcanjo,", "rogai por nós."),
        invocation("Santos Anjos", "Santos Anjos de Deus,", "rogai por nós."),
        invocation("Todos os santos", "Todos os santos e santas de Deus,", "rogai por nós."),
        invocation("Almas santas", "Almas santas e benditas do purgatório,", "rogai por nós."),
    )
    val ETERNAL_FATHER = PrayerReading("Eterno Pai", "Eterno Pai, eu Vos ofereço o Corpo e o Sangue, a Alma e a Divindade de Vosso diletíssimo Filho, Nosso Senhor Jesus Cristo, em expiação dos nossos pecados e dos do mundo inteiro.")
    val SORROWFUL_PASSION = PrayerReading("Pela Sua dolorosa Paixão", "Pela Sua dolorosa Paixão, tende misericórdia de nós e do mundo inteiro.")
    val HOLY_GOD = PrayerReading("Deus Santo", "Deus Santo, Deus Forte, Deus Imortal, tende piedade de nós e do mundo inteiro.")
    val DIVINE_MERCY_CLOSING = PrayerReading(
        "Ó Deus eterno",
        "Ó Deus eterno, em quem a misericórdia é insondável e o tesouro da compaixão é inesgotável, olhai propício para nós e aumentai em nós a Vossa misericórdia, para que nos momentos difíceis não nos desesperemos nem nos abatamos, mas com grande confiança nos submetamos à Vossa santa vontade, que é o próprio Amor e a própria Misericórdia. Amém.\n\nJesus, nós confiamos em Vós!",
        soloText = "Ó Deus eterno, em quem a misericórdia é insondável e o tesouro da compaixão é inesgotável, olhai propício para mim e aumentai em mim a Vossa misericórdia, para que nos momentos difíceis eu não me desespere nem me abata, mas com grande confiança me submeta à Vossa santa vontade, que é o próprio Amor e a própria Misericórdia. Amém.\n\nJesus, eu confio em Vós!",
    )
    val JOSEPH = PrayerReading("São José, valei-nos!", "São José, valei-nos!", soloText = "São José, valei-me!")
    val JOSEPH_CLOSING = PrayerReading(
        "Oração final a São José",
        "A vós, São José, recorremos em nossa tribulação e, depois de ter implorado o auxílio de vossa santíssima Esposa, cheios de confiança solicitamos também o vosso patrocínio. Guardai nossas famílias, nosso trabalho e nossa fé em Jesus Cristo. Amém.",
        soloText = "A vós, São José, recorro em minha tribulação e, depois de ter implorado o auxílio de vossa santíssima Esposa, cheio de confiança solicito também o vosso patrocínio. Guardai minha família, meu trabalho e minha fé em Jesus Cristo. Amém.",
    )
    val TEARS_OFFERING = PrayerReading("Vede, ó Jesus", "Vede, ó Jesus, que são as lágrimas d'Aquela que mais Vos amou na terra e que mais Vos ama no Céu.")
    val TEARS_PLEA = PrayerReading("Pelas lágrimas de Vossa Mãe", "Meu Jesus, ouvi os nossos rogos, pelas lágrimas de Vossa Mãe Santíssima.")
    val TEARS_OPENING = PrayerReading("Jesus Crucificado", "Eis-nos aqui aos Vossos pés, ó dulcíssimo Jesus Crucificado, para Vos oferecer as lágrimas d'Aquela que, com tanto amor, Vos acompanhou no caminho doloroso do Calvário. Fazei, ó bom Mestre, que saibamos aproveitar a lição que elas nos dão, para que, na terra, realizando a Vossa santíssima vontade, possamos um dia, nos Céus, Vos louvar por toda a eternidade. Amém.")
    val TEARS_CLOSING = PrayerReading("Ó Maria, Mãe de amor", "Ó Maria, Mãe de amor, das dores e de misericórdia, nós Vos suplicamos: uni as Vossas súplicas às nossas, a fim de que Jesus, Vosso Divino Filho, a quem nos dirigimos em nome das Vossas lágrimas maternais, ouça as nossas súplicas e nos conceda, com as graças que desejamos, a coroa da vida eterna. Amém.")
    val LORETO_CLOSING = PrayerReading("Oremos", "Concedei, nós Vos pedimos, Senhor nosso Deus, que nós, Vossos servos, gozemos sempre de saúde de alma e corpo; e que, pela gloriosa intercessão da bem-aventurada sempre Virgem Maria, sejamos livres da presente tristeza e gozemos da eterna alegria. Por Cristo nosso Senhor. Amém.")

    // Terço das Santas Chagas (devoção tradicional muito difundida no Brasil)
    val HOLY_WOUNDS_OPENING = PrayerReading(
        "Oferecimento às Santas Chagas",
        "Ó Jesus, Divino Redentor, sede misericordioso conosco e com o mundo inteiro. Deus Santo, Deus Forte, Deus Imortal, tende piedade de nós e do mundo inteiro. Graça e misericórdia, meu Jesus, nos perigos presentes; cobri-nos com Vosso preciosíssimo Sangue. Amém.",
        soloText = "Ó Jesus, Divino Redentor, sede misericordioso comigo e com o mundo inteiro. Deus Santo, Deus Forte, Deus Imortal, tende piedade de mim e do mundo inteiro. Graça e misericórdia, meu Jesus, nos perigos presentes; cobri-me com Vosso preciosíssimo Sangue. Amém.",
    )
    val HOLY_WOUNDS_LARGE = PrayerReading(
        "Eterno Pai, pelas Santas Chagas",
        "Eterno Pai, nós Vos oferecemos as Santas Chagas de Nosso Senhor Jesus Cristo, para curar as chagas de nossas almas.",
        soloText = "Eterno Pai, eu Vos ofereço as Santas Chagas de Nosso Senhor Jesus Cristo, para curar as chagas de nossas almas.",
    )
    val HOLY_WOUNDS_SMALL = PrayerReading(
        "Meu Jesus, perdão e misericórdia",
        "Meu Jesus, perdão e misericórdia, pelos méritos de Vossas Santas Chagas.",
    )
    val HOLY_WOUNDS_CLOSING = PrayerReading(
        "Consagração às Santas Chagas",
        "Senhor Jesus, pelas Vossas cinco Chagas gloriosas, curai as feridas do nosso coração, fortalecei os que sofrem e conduzi-nos à paz da Vossa Ressurreição. Amém.",
        soloText = "Senhor Jesus, pelas Vossas cinco Chagas gloriosas, curai as feridas do meu coração, fortalecei os que sofrem e conduzi-me à paz da Vossa Ressurreição. Amém.",
    )

    // Terço das Sete Dores de Nossa Senhora (Coroa Servita)
    val SEVEN_SORROWS_OPENING = PrayerReading(
        "Oferecimento das Sete Dores",
        "Virgem das Dores, unimos o nosso coração ao vosso para contemplar as sete dores que atravessaram a vossa alma no seguimento de Jesus. Ensinai-nos a permanecer fiéis ao amor na provação e a consolar quem sofre. Amém.",
        soloText = "Virgem das Dores, uno o meu coração ao vosso para contemplar as sete dores que atravessaram a vossa alma no seguimento de Jesus. Ensinai-me a permanecer fiel ao amor na provação e a consolar quem sofre. Amém.",
    )
    val SEVEN_SORROWS_CLOSING = PrayerReading(
        "Oração final à Mãe das Dores",
        "Rogai por nós, ó Mãe dolorosíssima, para que sejamos dignos das promessas de Cristo.\n\nSenhor Jesus, que associastes Vossa Mãe ao mistério da Cruz, concedei-nos, por sua intercessão, coragem nas dores da vida e esperança firme na Ressurreição. Amém.",
    )

    // Terço de São Miguel Arcanjo (Coroa Angélica — 9 coros)
    val MICHAEL_OPENING = PrayerReading(
        "Invocação inicial",
        "Deus, vinde em nosso auxílio.\nSenhor, socorrei-nos e salvai-nos.\nGlória ao Pai, ao Filho e ao Espírito Santo, como era no princípio, agora e sempre. Amém.",
        soloText = "Deus, vinde em meu auxílio.\nSenhor, apressai-Vos em socorrer-me.\nGlória ao Pai, ao Filho e ao Espírito Santo, como era no princípio, agora e sempre. Amém.",
    )
    val MICHAEL_CLOSING = PrayerReading(
        "Oração a São Miguel Arcanjo",
        "Ó glorioso Príncipe São Miguel, chefe e comandante das milícias celestes, guardião das almas e defensor do povo de Deus: livrai-nos de todo mal e ajudai-nos a servir fielmente ao Senhor todos os dias da nossa vida.\n\nRogai por nós, ó bem-aventurado São Miguel, Príncipe da Igreja de Cristo, para que sejamos dignos de Suas promessas. Amém.",
        soloText = "Ó glorioso Príncipe São Miguel, chefe e comandante das milícias celestes, guardião das almas e defensor do povo de Deus: livrai-me de todo mal e ajudai-me a servir fielmente ao Senhor todos os dias da minha vida.\n\nRogai por nós, ó bem-aventurado São Miguel, Príncipe da Igreja de Cristo, para que sejamos dignos de Suas promessas. Amém.",
    )

    // Via-Sacra (As 14 Estações da Cruz)
    val VIA_SACRA_OPENING = PrayerReading(
        "Oração preparatória da Via-Sacra",
        "Senhor Jesus, que carregastes a cruz por amor a nós, queremos percorrer convosco este caminho de entrega e misericórdia. Abri nossos olhos para reconhecer a Vossa presença em cada pessoa que sofre e ensinai-nos a amar até o fim. Amém.",
        soloText = "Senhor Jesus, que carregastes a cruz por amor a mim, quero percorrer convosco este caminho de entrega e misericórdia. Abri meus olhos para reconhecer a Vossa presença em cada pessoa que sofre e ensinai-me a amar até o fim. Amém.",
    )
    val VIA_SACRA_ADORATION = PrayerReading(
        "Aclamação da Estação",
        "Nós Vos adoramos, ó Cristo, e Vos bendizemos.",
        response = "Porque pela Vossa santa Cruz remistes o mundo.",
    )
    val VIA_SACRA_CLOSING = PrayerReading(
        "Oração final da Via-Sacra",
        "Senhor Jesus Cristo, que atravessastes a dor e a morte para abrir o caminho da vida nova, gravai em nós o amor que mostrastes na Cruz. Que a esperança da Vossa Ressurreição ilumine nossas dores e nos transforme em instrumentos de justiça, perdão e paz. Amém.",
        soloText = "Senhor Jesus Cristo, que atravessastes a dor e a morte para abrir o caminho da vida nova, gravai em mim o amor que mostrastes na Cruz. Que a esperança da Vossa Ressurreição ilumine minhas dores e me transforme em instrumento de justiça, perdão e paz. Amém.",
    )
}

/** The full Litany of Loreto, including the three invocations added in 2020. */
object LitanyOfLoreto {
    val invocations: List<PrayerReading> = buildList {
        fun verse(call: String, response: String) = add(PrayerReading("Ladainha de Nossa Senhora", call, response))
        verse("Senhor, tende piedade de nós.", "Senhor, tende piedade de nós.")
        verse("Cristo, tende piedade de nós.", "Cristo, tende piedade de nós.")
        verse("Senhor, tende piedade de nós.", "Senhor, tende piedade de nós.")
        verse("Cristo, ouvi-nos.", "Cristo, ouvi-nos.")
        verse("Cristo, atendei-nos.", "Cristo, atendei-nos.")
        listOf("Deus Pai do Céu,", "Deus Filho, Redentor do mundo,", "Deus Espírito Santo,", "Santíssima Trindade, que sois um só Deus,").forEach { verse(it, "tende piedade de nós.") }
        listOf(
            "Santa Maria", "Santa Mãe de Deus", "Santa Virgem das virgens",
            "Mãe de Cristo", "Mãe da Igreja", "Mãe de misericórdia", "Mãe da divina graça", "Mãe da esperança",
            "Mãe puríssima", "Mãe castíssima", "Mãe sempre virgem", "Mãe imaculada", "Mãe amável", "Mãe admirável", "Mãe do bom conselho", "Mãe do Criador", "Mãe do Salvador",
            "Virgem prudentíssima", "Virgem venerável", "Virgem louvável", "Virgem poderosa", "Virgem clemente", "Virgem fiel",
            "Espelho de justiça", "Sede da sabedoria", "Causa da nossa alegria", "Vaso espiritual", "Vaso honorífico", "Vaso insigne de devoção", "Rosa mística", "Torre de Davi", "Torre de marfim", "Casa de ouro", "Arca da aliança", "Porta do Céu", "Estrela da manhã",
            "Saúde dos enfermos", "Refúgio dos pecadores", "Conforto dos migrantes", "Consoladora dos aflitos", "Auxílio dos cristãos",
            "Rainha dos anjos", "Rainha dos patriarcas", "Rainha dos profetas", "Rainha dos apóstolos", "Rainha dos mártires", "Rainha dos confessores", "Rainha das virgens", "Rainha de todos os santos", "Rainha concebida sem pecado original", "Rainha assunta ao Céu", "Rainha do santíssimo Rosário", "Rainha da família", "Rainha da paz",
        ).forEach { verse("$it,", "rogai por nós.") }
        verse("Cordeiro de Deus, que tirais o pecado do mundo,", "perdoai-nos, Senhor.")
        verse("Cordeiro de Deus, que tirais o pecado do mundo,", "ouvi-nos, Senhor.")
        verse("Cordeiro de Deus, que tirais o pecado do mundo,", "tende piedade de nós.")
        verse("Rogai por nós, Santa Mãe de Deus,", "para que sejamos dignos das promessas de Cristo.")
    }
}
