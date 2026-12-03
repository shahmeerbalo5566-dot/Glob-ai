package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.ChatMessageEntity
import com.example.data.NewsCategory
import com.example.data.UserSettings
import com.example.utils.PreparedAttachment
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "GlobAiService"

data class YouTubeGrowthReport(
    val url: String,
    val detectedTitle: String,
    val detectedChannel: String,
    val videoVerdict: String,
    val titleVerdict: String,
    val titleSuggestion: String,
    val thumbnailSuggestion: String,
    val improvements: List<String>,
    val score: Int,
    val summary: String
)

data class GeneratedLearningItem(
    val title: String,
    val description: String,
    val durationMinutes: Int
)

data class NewsArticle(
    val title: String,
    val summary: String,
    val source: String,
    val publishedAt: String,
    val link: String
)

data class InterviewEvaluation(
    val overallScore: Int,
    val communicationScore: Int,
    val technicalScore: Int,
    val verdict: String,
    val strengths: List<String>,
    val improvements: List<String>
)

class GlobAiService {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val generalModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val imageGenModel: GenerativeModel by lazy {
        val config = generationConfig {
            responseModalities = listOf(ResponseModality.IMAGE)
        }
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = config
        )
    }

    private val youtubeReportModel: GenerativeModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "videoVerdict" to Schema.enumeration(listOf("Good", "Bad", "Needs Improvement")),
                "titleVerdict" to Schema.enumeration(listOf("Good", "Bad", "Needs Improvement")),
                "titleSuggestion" to Schema.string(description = "A higher-CTR improved title"),
                "thumbnailSuggestion" to Schema.string(description = "Specific thumbnail composition, colors, and text overlay advice"),
                "improvements" to Schema.array(items = Schema.string(), description = "Concrete actionable improvements"),
                "score" to Schema.integer(description = "Overall growth readiness score from 0 to 100"),
                "summary" to Schema.string(description = "Concise executive breakdown")
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val learningPlanModel: GenerativeModel by lazy {
        val itemSchema = Schema.obj(
            properties = mapOf(
                "title" to Schema.string(description = "Concise lesson title"),
                "description" to Schema.string(description = "Practical exercise or topic to study"),
                "durationMinutes" to Schema.integer(description = "Estimated study minutes")
            )
        )
        val schema = Schema.obj(
            properties = mapOf(
                "tasks" to Schema.array(items = itemSchema, description = "5 daily learning steps")
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private val interviewEvalModel: GenerativeModel by lazy {
        val schema = Schema.obj(
            properties = mapOf(
                "overallScore" to Schema.integer(description = "Overall interview score 0-100"),
                "communicationScore" to Schema.integer(description = "Communication clarity score 0-100"),
                "technicalScore" to Schema.integer(description = "Role depth & accuracy score 0-100"),
                "verdict" to Schema.string(description = "Hiring recommendation summary"),
                "strengths" to Schema.array(items = Schema.string()),
                "improvements" to Schema.array(items = Schema.string())
            )
        )
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )
    }

    private fun buildSystemInstruction(settings: UserSettings): Content {
        val profileSection = buildString {
            appendLine(settings.personality.systemDirective)
            appendLine("CRITICAL RULE: Never use emojis anywhere in your output.")
            appendLine("Always respond in ${settings.language.label} (unless the user explicitly requests code or another language).")
            if (settings.profileName.isNotBlank()) {
                appendLine("The user's name is ${settings.profileName}. Remember and personalize thoughtfully when natural.")
            }
            if (settings.profileBio.isNotBlank()) {
                appendLine("User background & interests: ${settings.profileBio}")
            }
            appendLine("When writing code, always use markdown fenced code blocks with the language name, e.g. ```kotlin ... ```.")
        }
        return content { text(profileSection) }
    }

    fun streamChatReply(
        settings: UserSettings,
        history: List<ChatMessageEntity>,
        promptText: String,
        attachment: PreparedAttachment?
    ): Flow<String> = flow {
        val sysModel = Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = buildSystemInstruction(settings)
        )

        val historyContents = history
            .filter { it.content.isNotBlank() }
            .takeLast(14)
            .map { msg ->
                val role = if (msg.role == "user") "user" else "model"
                content(role) { text(msg.content) }
            }

        val currentContent = content("user") {
            if (attachment != null) {
                when {
                    attachment.bitmap != null -> {
                        image(attachment.bitmap)
                    }
                    attachment.textSnippet != null -> {
                        text("Attached file (${attachment.name}):\n${attachment.textSnippet}\n")
                    }
                    attachment.bytes != null && attachment.bytes.isNotEmpty() -> {
                        inlineData(attachment.bytes, attachment.mimeType)
                    }
                }
            }
            val finalPrompt = if (promptText.isBlank() && attachment != null) {
                "Analyze this attached ${attachment.name} and explain its key details clearly."
            } else {
                promptText
            }
            text(finalPrompt)
        }

        val chat = sysModel.startChat(history = historyContents)
        withTimeout(60_000L) {
            chat.sendMessageStream(currentContent).collect { chunk ->
                val piece = chunk.text.orEmpty()
                if (piece.isNotEmpty()) {
                    emit(piece)
                }
            }
        }
    }

    suspend fun generateImageFromPrompt(prompt: String): Bitmap? {
        return withTimeout(60_000L) {
            val response = imageGenModel.generateContent(prompt)
            response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<com.google.firebase.ai.type.ImagePart>()
                ?.firstOrNull()?.image
        }
    }

    suspend fun analyzeYouTubeLink(url: String, language: String): YouTubeGrowthReport {
        val cleanUrl = url.trim()
        var title = "Unknown Video Title"
        var channel = "Unknown Channel"

        // Fetch real YouTube oEmbed metadata if reachable
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(cleanUrl, "UTF-8")
                val req = Request.Builder()
                    .url("https://www.youtube.com/oembed?url=$encoded&format=json")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) {
                        val body = resp.body?.string().orEmpty()
                        if (body.isNotBlank()) {
                            val json = JSONObject(body)
                            title = json.optString("title", title)
                            channel = json.optString("author_name", channel)
                        }
                    }
                }
            }
        }

        val analysisPrompt = """
            Analyze this YouTube video for growth, click-through rate, and audience retention.
            Respond in $language with NO emojis.
            URL: $cleanUrl
            Detected Video Title: $title
            Detected Channel: $channel
            Evaluate whether the video positioning and title are Good, Bad, or Needs Improvement, suggest an upgraded title, give concrete thumbnail design advice, list 4 actionable improvements, and score out of 100.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            youtubeReportModel.generateContent(analysisPrompt)
        }
        val raw = response.text ?: throw IllegalStateException("Empty analysis response.")
        val json = JSONObject(raw)
        val improvementsArr = json.optJSONArray("improvements")
        val improvements = buildList {
            if (improvementsArr != null) {
                for (i in 0 until improvementsArr.length()) {
                    add(improvementsArr.optString(i))
                }
            }
        }
        return YouTubeGrowthReport(
            url = cleanUrl,
            detectedTitle = title,
            detectedChannel = channel,
            videoVerdict = json.optString("videoVerdict", "Needs Improvement"),
            titleVerdict = json.optString("titleVerdict", "Needs Improvement"),
            titleSuggestion = json.optString("titleSuggestion", title),
            thumbnailSuggestion = json.optString("thumbnailSuggestion", ""),
            improvements = improvements,
            score = json.optInt("score", 65).coerceIn(0, 100),
            summary = json.optString("summary", "")
        )
    }

    suspend fun generateLearningPlan(
        track: String,
        goal: String,
        language: String
    ): List<GeneratedLearningItem> {
        val prompt = """
            Create a focused daily learning plan of 5 actionable tasks for track: "$track".
            User focus/goal: "${goal.ifBlank { "Build solid daily mastery" }}".
            Language: $language. No emojis.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            learningPlanModel.generateContent(prompt)
        }
        val raw = response.text ?: throw IllegalStateException("Empty learning plan response.")
        val json = JSONObject(raw)
        val arr = json.getJSONArray("tasks")
        return (0 until arr.length()).map { idx ->
            val obj = arr.getJSONObject(idx)
            GeneratedLearningItem(
                title = obj.getString("title"),
                description = obj.getString("description"),
                durationMinutes = obj.optInt("durationMinutes", 20)
            )
        }
    }

    suspend fun nextInterviewTurn(
        role: String,
        transcriptHistory: List<Pair<String, String>>,
        latestCandidateReply: String?,
        language: String
    ): String {
        val model = Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "You are an executive interviewer conducting a live voice interview for the role: $role. " +
                        "Speak naturally in 2 to 4 short sentences in $language. Never use emojis or markdown bullets. " +
                        "Briefly acknowledge the candidate's previous answer if provided, then ask ONE focused interview question."
                )
            }
        )
        val history = transcriptHistory.map { (speaker, line) ->
            content(if (speaker == "You") "user" else "model") { text(line) }
        }
        val chat = model.startChat(history = history)
        val prompt = latestCandidateReply
            ?: "Start the live interview by greeting the candidate warmly and asking the first interview question for $role."
        val response = withTimeout(45_000L) {
            chat.sendMessage(prompt)
        }
        return response.text?.trim().orEmpty()
    }

    suspend fun evaluateInterview(
        role: String,
        transcriptHistory: List<Pair<String, String>>,
        language: String
    ): InterviewEvaluation {
        val transcriptText = transcriptHistory.joinToString("\n") { "${it.first}: ${it.second}" }
        val prompt = """
            Evaluate this completed mock interview for role "$role" in $language. No emojis.
            Transcript:
            $transcriptText
        """.trimIndent()
        val response = withTimeout(60_000L) {
            interviewEvalModel.generateContent(prompt)
        }
        val raw = response.text ?: throw IllegalStateException("Empty evaluation response.")
        val json = JSONObject(raw)
        val strengths = json.optJSONArray("strengths")?.let { arr ->
            (0 until arr.length()).map { arr.optString(it) }
        }.orEmpty()
        val improvements = json.optJSONArray("improvements")?.let { arr ->
            (0 until arr.length()).map { arr.optString(it) }
        }.orEmpty()
        return InterviewEvaluation(
            overallScore = json.optInt("overallScore", 75).coerceIn(0, 100),
            communicationScore = json.optInt("communicationScore", 75).coerceIn(0, 100),
            technicalScore = json.optInt("technicalScore", 75).coerceIn(0, 100),
            verdict = json.optString("verdict", "Solid candidate performance."),
            strengths = strengths,
            improvements = improvements
        )
    }

    suspend fun fetchLiveNews(category: NewsCategory, language: String): List<NewsArticle> {
        val rssUrls = when (category) {
            NewsCategory.PAKISTAN -> listOf(
                "https://www.dawn.com/feeds/home" to "Dawn Pakistan",
                "https://feeds.bbci.co.uk/news/world/asia/rss.xml" to "BBC Asia"
            )
            NewsCategory.WORLD -> listOf(
                "https://feeds.bbci.co.uk/news/world/rss.xml" to "BBC World"
            )
            NewsCategory.SPORTS -> listOf(
                "https://feeds.bbci.co.uk/sport/rss.xml" to "BBC Sport"
            )
            NewsCategory.TECH -> listOf(
                "https://feeds.bbci.co.uk/news/technology/rss.xml" to "BBC Technology"
            )
        }

        val parsed = withContext(Dispatchers.IO) {
            val collected = mutableListOf<NewsArticle>()
            for ((url, sourceName) in rssUrls) {
                runCatching {
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "GlobAI/1.0")
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val xml = resp.body?.string().orEmpty()
                            collected += parseRssFeed(xml, sourceName)
                        }
                    }
                }
                if (collected.size >= 8) break
            }
            collected.take(10)
        }

        if (parsed.isNotEmpty() && language == "English") {
            return parsed
        }
        if (parsed.isNotEmpty()) {
            // Translate/summarize headlines into user's preferred language cleanly via Gemini
            return runCatching {
                val joined = parsed.take(6).mapIndexed { i, a ->
                    "${i + 1}. ${a.title} — ${a.summary}"
                }.joinToString("\n")
                val resp = withTimeout(45_000L) {
                    generalModel.generateContent(
                        "Translate these ${category.label} headlines into $language clearly with no emojis, keeping each numbered 1..6:\n$joined"
                    )
                }
                val lines = resp.text.orEmpty().lines().filter { it.isNotBlank() }
                parsed.take(6).mapIndexed { idx, original ->
                    original.copy(title = lines.getOrNull(idx)?.replace(Regex("^\\d+\\.\\s*"), "") ?: original.title)
                }
            }.getOrElse { parsed }
        }

        throw IllegalStateException("Unable to load live RSS news feed. Check internet connectivity.")
    }

    private fun parseRssFeed(xml: String, sourceName: String): List<NewsArticle> {
        val list = mutableListOf<NewsArticle>()
        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))
        var event = parser.eventType
        var insideItem = false
        var title = ""
        var desc = ""
        var pubDate = ""
        var link = ""

        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> {
                    when (parser.name.lowercase()) {
                        "item" -> {
                            insideItem = true
                            title = ""
                            desc = ""
                            pubDate = ""
                            link = ""
                        }
                        "title" -> if (insideItem) title = runCatching { parser.nextText() }.getOrDefault("")
                        "description" -> if (insideItem) desc = runCatching { parser.nextText() }.getOrDefault("")
                        "pubdate" -> if (insideItem) pubDate = runCatching { parser.nextText() }.getOrDefault("")
                        "link" -> if (insideItem) link = runCatching { parser.nextText() }.getOrDefault("")
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name.equals("item", ignoreCase = true) && insideItem) {
                        insideItem = false
                        val cleanTitle = title.replace(Regex("<[^>]*>"), "").trim()
                        val cleanDesc = desc.replace(Regex("<[^>]*>"), "").trim()
                        if (cleanTitle.isNotBlank()) {
                            list.add(
                                NewsArticle(
                                    title = cleanTitle,
                                    summary = cleanDesc.take(220),
                                    source = sourceName,
                                    publishedAt = pubDate.take(25),
                                    link = link.trim()
                                )
                            )
                        }
                    }
                }
            }
            event = parser.next()
        }
        return list
    }
}
