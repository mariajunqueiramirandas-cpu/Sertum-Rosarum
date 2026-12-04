package com.sertumrosarum.domain.lumen

import androidx.lifecycle.SavedStateHandle
import com.sertumrosarum.data.lumen.LumenApiClient
import com.sertumrosarum.data.lumen.LumenRepository
import com.sertumrosarum.domain.prayer.FixedPrayer
import com.sertumrosarum.domain.prayer.MysterySet
import com.sertumrosarum.feature.guides.PrayerGuide
import com.sertumrosarum.feature.prayer.PrayerSessionViewModel
import com.sertumrosarum.feature.prayer.PrayerUiState
import com.sertumrosarum.feature.prayer.restorePrayer
import com.sertumrosarum.feature.prayer.snapshot
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LumenAgentTest {

    @Test
    fun defaultPersonaIsMateusBlendAndAllFourResolve() {
        assertEquals(CatechistPersona.MATEUS, CatechistPersona.DEFAULT)
        assertEquals(4, CatechistPersona.entries.size)
        assertEquals(CatechistPersona.MATEUS, CatechistPersona.byId("mateus"))
        assertEquals(CatechistPersona.LUCAS, CatechistPersona.byId("lucas"))
        assertEquals(CatechistPersona.CLARA, CatechistPersona.byId("clara"))
        assertEquals(CatechistPersona.BENTO, CatechistPersona.byId("bento"))
        assertEquals(CatechistPersona.MATEUS, CatechistPersona.byId("unknown"))
    }

    @Test
    fun prayerResearchClassifiesWordsWithoutReadingThemInsideOtherWords() {
        assertEquals("pelos falecidos e enlutados", LumenRepository.researchTopic("Peço compaixão no meu luto"))
        assertEquals("pela família", LumenRepository.researchTopic("Rezo pelo meu pai"))
        assertEquals("pela família", LumenRepository.researchTopic("Pelos meus filhos"))
        assertEquals("para doentes e saúde", LumenRepository.researchTopic("Tenho cirurgia e medo da morte"))
        assertEquals("pelos falecidos e enlutados", LumenRepository.researchTopic("Consolo após a morte do meu amigo na cirurgia"))
    }

    @Test
    fun mistralRequestTargetsDeepSeekFlashWithJsonFormat() {
        val req = LumenJsonParser.buildMistralChatRequest(
            model = LumenGuardrails.DEEPSEEK_FLASH_MODEL,
            systemPrompt = "Sistema",
            messages = listOf("user" to "Olá, Mateus!"),
        )
        assertTrue(req.contains("\"model\":\"deepseek-v4-1-flash-1017\""))
        assertTrue(req.contains("\"reasoning_effort\":\"low\""))
        assertTrue(req.contains("\"response_format\":{\"type\":\"json_object\"}"))
        assertFalse(req.contains("max_tokens"))
        assertTrue(req.contains("Olá, Mateus!"))
    }

    @Test
    fun parsesMistralConversationTurnWithThinkingAndTextBlocks() {
        val apiResponse = """
            {
              "choices": [
                {
                  "message": {
                    "role": "assistant",
                    "content": [
                      {"type": "thinking", "thinking": [{"type": "text", "text": "internal thought"}]},
                      {"type": "text", "text": "{\"reply\":\"Fica em paz, até Santa Teresa lutava contra distrações.\\n\\nVamos rezar uma dezena calma agora?\",\"reference\":\"CIC §2729 · Santa Teresa\",\"suggestedFollowUp\":\"Quero rezar uma dezena com calma.\",\"action\":{\"type\":\"start_quick_decade\",\"label\":\"Rezar 1º Mistério Doloroso\",\"subtitle\":\"Ritmo leve de um fôlego\",\"mysterySet\":\"SORROWFUL\",\"mysteryIndex\":0}}"}
                    ]
                  }
                }
              ]
            }
        """.trimIndent()
        val content = LumenJsonParser.extractMistralContent(apiResponse)
        assertNotNull(content)
        val turn = LumenJsonParser.parseConversationTurn(requireNotNull(content), MysterySet.JOYFUL)
        assertNotNull(turn)
        assertTrue(turn!!.replyText.contains("Santa Teresa"))
        assertEquals("CIC §2729 · Santa Teresa", turn.reference)
        assertEquals("Quero rezar uma dezena com calma.", turn.suggestedFollowUp)
        assertFalse(turn.isOfflineFallback)
        val action = turn.action as CatechistAction.StartQuickDecade
        assertEquals(MysterySet.SORROWFUL, action.mysterySet)
        assertEquals(0, action.mysteryIndex)
    }

    @Test
    fun catechistOfferIsNeverSentAsASuggestedReply() {
        val offer = "Quer que eu monte um terço personalizado pra hoje?"
        val raw = """{"reply":"$offer","suggestedFollowUp":"$offer"}"""
        val turn = requireNotNull(LumenJsonParser.parseConversationTurn(raw, MysterySet.JOYFUL))
        assertEquals(offer, turn.replyText)
        assertNull(turn.suggestedFollowUp)
    }

    @Test
    fun structuredPrayersUseBundledTextsAndRetainOnlyCitedExternalVersions() {
        val source = CatechistSource("Santuário", "https://example.org/oracao")
        val raw = """
            {
              "reply":"Aqui estão duas opções.",
              "prayers":[
                {"kind":"guide","id":"TEARS","body":"Texto enviado pelo modelo"},
                {"kind":"guide","id":"TEARS"},
                {"kind":"guide","id":"TRADITIONAL"},
                {"kind":"published","title":"Fonte inventada","body":"Oração.","sourceUrl":"https://example.org/outra"},
                {"kind":"published","title":"Prece do santuário","language":"Português","body":"## Primeiro verso\n\nSenhor, ouvi-nos.\n**R.** Amém.","sourceUrl":"${source.url}"}
              ]
            }
        """.trimIndent()
        val turn = requireNotNull(LumenJsonParser.parseConversationTurn(raw, MysterySet.JOYFUL, prayerSources = listOf(source)))
        val (bundled, published) = turn.prayers
        assertEquals(2, turn.prayers.size)
        assertEquals("guide:TEARS", bundled.id)
        assertTrue(bundled.body.contains("## Encerramento"))
        assertFalse(bundled.body.contains("Texto enviado pelo modelo"))
        assertEquals("Português · Santuário", published.attribution)
        assertEquals(source.url, published.sourceUrl)
        assertEquals("## Primeiro verso\n\nSenhor, ouvi-nos.\n**R.** Amém.", published.body)
    }

    @Test
    fun namedDevotionResolvesToItsCompleteBundledPrayer() {
        val context = CatechistContext(MysterySet.JOYFUL)
        val result = OfflineCatechistEngine.reply("Queria a Coroa de Nossa Senhora das Lágrimas inteira, por favor", CatechistPersona.MATEUS, context)
        assertEquals("guide:TEARS", result.prayers.single().id)
        assertEquals(7, Regex("· 7 vezes").findAll(result.prayers.single().body).count())
        assertTrue(result.actions.isEmpty())
        assertNull(CatechistPrayerCatalog.requestedPrayer("Coroa das Lágrimas em inglês"))
    }

    @Test
    fun parsesCustomRosarySupplementJson() {
        val raw = """
            ```json
            {
              "userIntentionSummary": "Pela cirurgia da minha mãe",
              "preparatoryPrayer": "Vinde, Espírito Santo, trazei paz ao nosso coração.",
              "personalizedOffering": "Senhor Jesus, oferecemos esta coroa pela saúde da nossa mãe.",
              "decades": [
                {
                  "mysteryNumber": 1,
                  "adaptedReflection": "No Horto das Oliveiras, Cristo acolhe toda angústia.",
                  "spiritualFruitApplication": "Confiar a cirurgia ao Pai.",
                  "beadMeditations": ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10"],
                  "additionalPrayers": ["Senhor, acolhei esta dezena pela cirurgia."]
                }
              ],
              "finalInvocations": ["Nossa Senhora da Saúde, rogai por nós."],
              "closingPrayer": "Senhor, recebei este terço e concedei serenidade. Amém."
            }
            ```
        """.trimIndent()
        val sup = LumenJsonParser.parseCustomRosarySupplement(
            rawJson = raw,
            mysterySet = MysterySet.SORROWFUL,
            fallbackIntention = "Fallback",
            mood = LumenMood.TIRED,
            persona = CatechistPersona.MATEUS,
        )
        assertNotNull(sup)
        assertEquals("Pela cirurgia da minha mãe", sup!!.userIntentionSummary)
        assertTrue(sup.suggestEyesClosed)
        assertEquals("No Horto das Oliveiras, Cristo acolhe toda angústia.", sup.decadeFor(0)?.adaptedReflection)
        assertEquals("3", sup.beadMeditationFor(0, 2))
        assertEquals(listOf("Senhor, acolhei esta dezena pela cirurgia."), sup.decadeFor(0)?.additionalPrayers)
        assertEquals(listOf("Nossa Senhora da Saúde, rogai por nós."), sup.finalInvocations)
        assertEquals("Senhor, recebei este terço e concedei serenidade. Amém.", sup.closingPrayer)
        assertFalse(sup.isOfflineFallback)
    }

    @Test
    fun customSupplementNeverAltersFixedChurchPrayers() {
        val clock = Clock.fixed(Instant.parse("2026-11-24T12:00:00Z"), ZoneOffset.UTC)
        val vm = PrayerSessionViewModel(SavedStateHandle(), clock)
        val supplement = OfflineCatechistEngine.generateCustomRosary(
            intentionRaw = "Pela recuperação cirúrgica da minha mãe",
            mysterySet = MysterySet.SORROWFUL,
            mood = LumenMood.TIRED,
            persona = CatechistPersona.MATEUS,
        )
        vm.startCustomRosary(supplement)

        // Step through every step in the Rosary and confirm every FixedPrayer matches the immutable binary catalog.
        val state0 = vm.state.value
        assertEquals(supplement, state0.customSupplement)
        assertTrue(state0.meditated)
        assertEquals(115, state0.sequence.size)
        assertEquals(5, state0.sequence.count { it.reading?.title?.startsWith("Jaculatória personalizada") == true })
        val fatimaIndices = state0.sequence.indices.filter { state0.sequence[it].prayer == FixedPrayer.FATIMA }
        assertEquals(5, fatimaIndices.size)
        fatimaIndices.forEach { index ->
            val fatima = state0.sequence[index]
            val personalized = state0.sequence[index + 1]
            assertEquals(FixedPrayer.GLORY_BE, state0.sequence[index - 1].prayer)
            assertEquals(fatima.decadeIndex, personalized.decadeIndex)
            assertTrue(personalized.reading?.title?.startsWith("Jaculatória personalizada") == true)
        }
        assertEquals(4, state0.sequence.count { it.reading?.title?.startsWith("Invocação personalizada") == true })
        assertEquals(1, state0.sequence.count { it.reading?.title == "Oração final personalizada" })
        assertEquals(FixedPrayer.SIGN_OF_CROSS, state0.sequence.last().prayer)

        repeat(20) { vm.next() }
        val savedState = vm.state.value.snapshot()
        val restored = restorePrayer(
            savedState,
            PrayerUiState(today = vm.state.value.today, selectedSet = MysterySet.SORROWFUL),
        )
        assertNotNull(restored)
        assertEquals(supplement, restored!!.customSupplement)
        assertEquals(vm.state.value.stepIndex, restored.stepIndex)
        assertEquals(vm.state.value.sequence.size, restored.sequence.size)
        assertNull(restorePrayer(savedState.replace("formatVersion=2", "formatVersion=1"), restored))

        val extendedSupplement = supplement.copy(decades = supplement.decades + supplement.decades.first())
        val extendedRestore = restorePrayer(
            vm.state.value.copy(customSupplement = extendedSupplement).snapshot(),
            PrayerUiState(today = vm.state.value.today, selectedSet = MysterySet.SORROWFUL),
        )
        assertEquals(6, extendedRestore!!.customSupplement!!.decades.size)

        val chapletBase = PrayerUiState(today = vm.state.value.today, selectedSet = MysterySet.SORROWFUL)
            .copy(sessionGuide = PrayerGuide.DIVINE_MERCY, sessionId = "legacy-chaplet", startedAt = 1L)
        val legacyChaplet = restorePrayer(chapletBase.snapshot().replace("formatVersion=2", "formatVersion=1"), chapletBase)
        assertNotNull(legacyChaplet)

        state0.sequence.forEachIndexed { idx, step ->
            if (step.prayer != null) {
                val expected = step.prayer.textFor(state0.sessionMode)
                val stepState = state0.copy(stepIndex = idx)
                assertEquals("Fixed prayer ${step.prayer} must remain immutable", expected, stepState.prayerText)
                if (step.prayer == FixedPrayer.HAIL_MARY && step.decadeIndex != null && step.beadIndex != null) {
                    assertEquals(
                        supplement.beadMeditationFor(step.decadeIndex, step.beadIndex),
                        stepState.beadMeditation,
                    )
                }
            }
        }
    }

    @Test
    fun repositoryFallsBackGracefullyWhenMistralFailsOrOffline() = runBlocking {
        val failingClient = object : LumenApiClient {
            override suspend fun completeJson(
                apiKey: String,
                systemPrompt: String,
                messages: List<Pair<String, String>>,
                model: String,
                temperature: Double,
            ): Result<String> = Result.failure(RuntimeException("Offline"))
        }
        val repo = LumenRepository(client = failingClient, defaultApiKeyProvider = { "test-key" })
        val ctx = CatechistContext(activeMysterySet = MysterySet.SORROWFUL)

        val turn = repo.sendConversationTurn(
            userMessage = "Estou muito distraído hoje pra rezar",
            history = emptyList(),
            persona = CatechistPersona.CLARA,
            context = ctx,
            onlineEnabled = true,
        )
        assertTrue(turn.isOfflineFallback)
        assertTrue(turn.replyText.contains("São Filipe Néri"))

        val sup = repo.generateCustomRosary(
            intention = "Pela saúde da minha mãe",
            mysterySet = MysterySet.SORROWFUL,
            mood = LumenMood.ANXIOUS,
            persona = CatechistPersona.BENTO,
            onlineEnabled = false,
        )
        assertTrue(sup.isOfflineFallback)
        assertEquals(5, sup.decades.size)
        assertEquals(10, sup.decades.first().beadMeditations.size)
        assertEquals(1, sup.decades.first().additionalPrayers.size)
        assertTrue(sup.finalInvocations.isNotEmpty())
        assertNotNull(sup.closingPrayer)
        val vaultBody = CatechistPrayerCatalog.fromCustomRosary(sup).body
        assertTrue(vaultBody.contains("Jaculatória personalizada"))
        assertTrue(vaultBody.contains("Meditações das contas"))
    }

    @Test
    fun contemplativeMemoryRecallsIntentionsFiveToFourteenDaysOld() {
        val now = 1_795_000_000_000L
        val dayMs = 86_400_000L
        val tooRecent = Triple("1", "Hoje", now - 2 * dayMs)
        val ideal = Triple("2", "Cirurgia da mamãe", now - 7 * dayMs)
        val tooOld = Triple("3", "Mês passado", now - 25 * dayMs)

        assertNull(OfflineCatechistEngine.recallIntention(listOf(tooRecent, tooOld), now))
        val recalled = OfflineCatechistEngine.recallIntention(listOf(tooRecent, ideal, tooOld), now)
        assertNotNull(recalled)
        assertEquals("2", recalled!!.intentionId)
        assertEquals(7, recalled.daysAgo)
        assertTrue(recalled.heading.contains("Cirurgia da mamãe"))
    }

    @Test
    fun agentToolsHaveValidJsonSchemasAndNoTokenCap() {
        val parsed = LumenJsonParser.parseValue(LumenTools.mistralToolsJson) as? List<*>
        assertNotNull(parsed)
        assertEquals(16, parsed!!.size)

        val agentReq = LumenJsonParser.buildMistralAgentRequest(
            model = LumenGuardrails.DEEPSEEK_FLASH_MODEL,
            systemPrompt = "Sistema",
            messages = listOf(MistralWireMessage.Text("user", "Quero rezar agora")),
        )
        assertTrue(agentReq.contains("\"model\":\"deepseek-v4-1-flash-1017\""))
        assertTrue(agentReq.contains("\"reasoning_effort\":\"none\""))
        assertTrue(agentReq.contains("\"tool_choice\":\"auto\""))
        assertTrue(agentReq.contains("build_custom_rosary"))
        assertTrue(agentReq.contains("read_my_garden"))
        assertTrue(agentReq.contains("send_interim_reply"))
        assertTrue(agentReq.contains("search_web_prayers"))
        assertFalse(agentReq.contains("max_tokens"))
    }

    @Test
    fun mistralWebSearchUsesBuiltinSearchAndKeepsOnlyCitedWebLinks() {
        val query = "Angelus em \"português\""
        val request = LumenJsonParser.parseValue(LumenJsonParser.buildMistralWebSearchRequest(query)) as Map<*, *>
        assertEquals(query, request["inputs"])
        assertEquals(false, request["store"])
        assertEquals(listOf(mapOf("type" to "web_search")), request["tools"])

        val response = """
            {
              "outputs": [
                {"type":"tool.execution","name":"web_search","info":"ignored"},
                {"type":"message.output","content":[
                  {"type":"text","text":"O Angelus está disponível em português."},
                  {"type":"tool_reference","title":"Angelus · Vatican News","url":"https://www.vaticannews.va/angelus.html"},
                  {"type":"tool_reference","title":"Repetido","url":"https://www.vaticannews.va/angelus.html"},
                  {"type":"tool_reference","title":"Arquivo","url":"file:///secret"},
                  {"type":"tool_reference","title":"Endereço inválido","url":"https://not-a-source@valid.example"}
                ]}
              ]
            }
        """.trimIndent()
        val result = requireNotNull(LumenJsonParser.parseMistralWebSearch(response))
        assertEquals("O Angelus está disponível em português.", result.summary)
        assertEquals(listOf(CatechistSource("Angelus · Vatican News", "https://www.vaticannews.va/angelus.html")), result.sources)
    }

    @Test
    fun readAndWriteToolsGroundAnswersInRealCatalogsAndMutateGarden() {
        var savedIntentionTitle: String? = null
        var markedThanksgivingId: String? = null
        var savedJournal: String? = null
        var bookmarked: Pair<String, String>? = null

        val bridge = object : LumenToolBridge {
            override fun readGarden() = GardenSnapshot(
                intentions = listOf(
                    GardenIntentionSnapshot("int-1", "Cirurgia da mamãe", "Recuperação", "Saúde", false, "", false, System.currentTimeMillis() - 8 * 86_400_000L),
                ),
            )
            override fun createIntention(title: String, description: String, category: String, thanksgiving: Boolean, selectForNextRosary: Boolean): String {
                savedIntentionTitle = title
                return "int-new"
            }
            override fun markIntentionThanksgiving(intentionId: String, note: String): Boolean {
                markedThanksgivingId = intentionId
                return true
            }
            override fun saveJournalReflection(text: String): Boolean {
                savedJournal = text
                return true
            }
            override fun bookmarkContent(kind: String, itemId: String): Boolean {
                bookmarked = kind to itemId
                return true
            }
        }

        val treasuryRes = LumenTools.execute("search_treasury", "{\"query\":\"Salve Rainha\"}", bridge, CatechistPersona.MATEUS, MysterySet.JOYFUL)
        assertTrue(treasuryRes.resultJson.contains("Salve"))

        val catechismRes = LumenTools.execute("search_catechism", "{\"query\":\"confissao\"}", bridge, CatechistPersona.CLARA, MysterySet.SORROWFUL)
        assertTrue(catechismRes.resultJson.contains("confession"))

        val mysteryRes = LumenTools.execute("read_mystery_study", "{\"mysterySet\":\"SORROWFUL\",\"mysteryNumber\":1}", bridge, CatechistPersona.BENTO, MysterySet.SORROWFUL)
        assertTrue(mysteryRes.resultJson.contains("historicalContext"))
        assertTrue(mysteryRes.resultJson.contains("saintsVoices"))

        val liturgyRes = LumenTools.execute("read_liturgy_and_guides", "{}", bridge, CatechistPersona.MATEUS, MysterySet.JOYFUL)
        assertTrue(liturgyRes.resultJson.contains("DIVINE_MERCY"))

        val gardenRes = LumenTools.execute("read_my_garden", "{}", bridge, CatechistPersona.MATEUS, MysterySet.JOYFUL)
        assertTrue(gardenRes.resultJson.contains("Cirurgia da mamãe"))

        LumenTools.execute("manage_intention", "{\"operation\":\"create\",\"title\":\"Pela paz em casa\",\"category\":\"Família\"}", bridge, CatechistPersona.MATEUS, MysterySet.JOYFUL)
        assertEquals("Pela paz em casa", savedIntentionTitle)

        LumenTools.execute("manage_intention", "{\"operation\":\"mark_thanksgiving\",\"intentionId\":\"int-1\",\"thanksgivingNote\":\"Alta recebida!\"}", bridge, CatechistPersona.MATEUS, MysterySet.JOYFUL)
        assertEquals("int-1", markedThanksgivingId)

        LumenTools.execute("save_journal_reflection", "{\"text\":\"Hoje confiei minhas preocupações a Deus.\"}", bridge, CatechistPersona.BENTO, MysterySet.JOYFUL)
        assertEquals("Hoje confiei minhas preocupações a Deus.", savedJournal)

        LumenTools.execute("bookmark_content", "{\"kind\":\"lesson\",\"itemId\":\"reconciliation\"}", bridge, CatechistPersona.CLARA, MysterySet.JOYFUL)
        assertEquals("lesson" to "reconciliation", bookmarked)

        val guideOut = LumenTools.execute("suggest_prayer_guide", "{\"guideName\":\"DIVINE_MERCY\",\"label\":\"Terço da Divina Misericórdia\"}", bridge, CatechistPersona.LUCAS, MysterySet.JOYFUL)
        assertTrue(guideOut.emittedAction is CatechistAction.LaunchGuide)

        val journeyOut = LumenTools.execute("open_app_content", "{\"targetType\":\"journey\",\"itemId\":\"confession\",\"label\":\"Preparar Confissão\"}", bridge, CatechistPersona.CLARA, MysterySet.JOYFUL)
        assertTrue(journeyOut.emittedAction is CatechistAction.OpenPracticeJourney)
    }

    @Test
    fun multiStepParallelMistralToolLoopExecutesToolsAndReturnsGroundedReply() = runBlocking {
        var stepCount = 0
        var markedId: String? = null
        val progress = mutableListOf<CatechistProgress>()
        val interimReplies = mutableListOf<String>()
        val interimReply = "Vou separar uma oração de agradecimento pela recuperação da sua mãe."

        val multiStepClient = object : LumenApiClient {
            override suspend fun completeJson(
                apiKey: String,
                systemPrompt: String,
                messages: List<Pair<String, String>>,
                model: String,
                temperature: Double,
            ): Result<String> = Result.failure(UnsupportedOperationException())

            override suspend fun completeAgentStep(
                apiKey: String,
                systemPrompt: String,
                messages: List<MistralWireMessage>,
                toolsJson: String,
                model: String,
                temperature: Double,
                onUpdate: (MistralStepUpdate) -> Unit,
            ): Result<MistralStepResponse> {
                assertEquals("deepseek-v4-1-flash-1017", model)
                stepCount++
                return when (stepCount) {
                    1 -> Result.success(
                        MistralStepResponse(
                            textContent = null,
                            toolCalls = listOf(
                                MistralToolCall("tc_1", "read_my_garden", "{}"),
                                MistralToolCall("tc_2", "read_liturgy_and_guides", "{}"),
                            ),
                            finishReason = "tool_calls",
                        ),
                    )
                    2 -> {
                        // Verify both tool results were returned back to Mistral!
                        val toolResults = messages.filterIsInstance<MistralWireMessage.ToolResult>()
                        assertEquals(2, toolResults.size)
                        Result.success(
                            MistralStepResponse(
                                textContent = null,
                                toolCalls = listOf(
                                    MistralToolCall("tc_3", "manage_intention", "{\"operation\":\"mark_thanksgiving\",\"intentionId\":\"int-mom\",\"thanksgivingNote\":\"Alta recebida!\"}"),
                                    MistralToolCall("tc_4", "suggest_prayer_guide", "{\"guideName\":\"DIVINE_MERCY\",\"label\":\"Rezar Divina Misericórdia em gratidão\",\"subtitle\":\"Para celebrar a recuperação da sua mãe\"}"),
                                    MistralToolCall("tc_5", "send_interim_reply", """{"message":"$interimReply"}"""),
                                ),
                                finishReason = "tool_calls",
                            ),
                        )
                    }
                    else -> {
                        assertEquals(listOf(interimReply), interimReplies)
                        assertTrue(messages.filterIsInstance<MistralWireMessage.ToolResult>().any {
                            it.toolCallId == "tc_5" && it.content == """{"ok":true}"""
                        })
                        onUpdate(MistralStepUpdate.Reply("Que notícia abençoada!"))
                        Result.success(
                            MistralStepResponse(
                                textContent = "{\"reply\":\"Que notícia abençoada! Já marquei a intenção pela sua mãe em ação de graças no seu Jardim e separei o Terço da Divina Misericórdia pra gente agradecer agora.\",\"reference\":\"1Ts 5, 18 · CIC §2637\",\"suggestedFollowUp\":\"Quero anotar essa graça no Diário.\"}",
                                toolCalls = emptyList(),
                                finishReason = "stop",
                            ),
                        )
                    }
                }
            }
        }

        val bridge = object : LumenToolBridge {
            override fun readGarden() = GardenSnapshot(
                intentions = listOf(GardenIntentionSnapshot("int-mom", "Cirurgia da mamãe", "", "Saúde", false, "", false, System.currentTimeMillis() - 7 * 86_400_000L)),
            )
            override fun markIntentionThanksgiving(intentionId: String, note: String): Boolean {
                markedId = intentionId
                return true
            }
        }

        val repo = LumenRepository(client = multiStepClient, defaultApiKeyProvider = { "dev-key" })
        val turn = repo.sendConversationTurn(
            userMessage = "Minha mãe teve alta da cirurgia! Quero agradecer rezando.",
            history = emptyList(),
            persona = CatechistPersona.MATEUS,
            context = CatechistContext(activeMysterySet = MysterySet.GLORIOUS),
            toolBridge = bridge,
            onlineEnabled = true,
            onInterimReply = { interimReplies += it },
            onProgress = { progress += it },
        )

        assertEquals(3, stepCount)
        assertEquals("int-mom", markedId)
        assertFalse(turn.isOfflineFallback)
        assertTrue(turn.replyText.contains("ação de graças"))
        assertEquals(1, turn.actions.size)
        assertTrue(turn.actions.first() is CatechistAction.LaunchGuide)
        assertTrue(turn.toolTrace.contains("Consultou o Meu Jardim"))
        assertTrue(turn.toolTrace.contains("Marcou em ação de graças"))
        assertTrue(progress.any { it.status == "Mateus está olhando o seu Jardim…" })
        assertTrue(progress.any { "Consultou o Meu Jardim" in it.toolTrace && it.replyPreview == null })
        assertEquals("Que notícia abençoada!", progress.last().replyPreview)
        assertEquals(turn.toolTrace, progress.last().toolTrace)
    }
}
