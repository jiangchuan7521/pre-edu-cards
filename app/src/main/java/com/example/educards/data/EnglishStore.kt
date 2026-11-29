package com.example.educards.data

import android.content.Context
import com.example.educards.ui.english.EnglishLevel
import com.example.educards.ui.english.EnglishWord
import com.example.educards.ui.english.EnglishWords
import com.example.educards.ui.english.wordsOf
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.random.Random

/**
 * 英语单词进度（按账号隔离）：
 * - 每个学段每次学 10 个词，优先没学过的，同一轮不重复；
 * - 收藏用计数器记录次数，答错自动 +1；
 * - 错题榜单按错误次数排序，每日打榜取前 10 个词。
 */
class EnglishStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "english_${AccountStore.scope(context)}",
        Context.MODE_PRIVATE
    )

    // ---------- 已学 ----------

    fun learnedWords(): Set<String> = runCatching {
        val arr = JSONArray(prefs.getString(KEY_LEARNED, "[]"))
        buildSet { for (i in 0 until arr.length()) add(arr.getString(i)) }
    }.getOrDefault(emptySet())

    private fun markLearned(words: Collection<EnglishWord>) {
        if (words.isEmpty()) return
        val learned = learnedWords().toMutableSet()
        words.forEach { learned.add(it.word) }
        prefs.edit().putString(KEY_LEARNED, JSONArray(learned.toList()).toString()).apply()
    }

    fun learnedCount(level: EnglishLevel): Int {
        val learned = learnedWords()
        return wordsOf(level).count { it.word in learned }
    }

    fun totalLearned(): Int = learnedWords().size

    // ---------- 收藏 ----------

    fun favoriteCounts(): Map<String, Int> = readCounts(KEY_FAVORITES)

    fun favoriteCount(word: String): Int = favoriteCounts()[word] ?: 0

    fun favoriteWords(): List<Pair<EnglishWord, Int>> {
        val byWord = EnglishWords.associateBy { it.word }
        return favoriteCounts().entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .mapNotNull { entry -> byWord[entry.key]?.let { it to entry.value } }
    }

    /** 收藏一次，返回累计收藏次数。 */
    fun collect(word: String): Int {
        val counts = favoriteCounts().toMutableMap()
        val next = (counts[word] ?: 0) + 1
        counts[word] = next
        writeCounts(KEY_FAVORITES, counts)
        return next
    }

    fun resetFavoritesToOne(words: Collection<EnglishWord>) {
        if (words.isEmpty()) return
        val counts = favoriteCounts().toMutableMap()
        words.forEach { counts[it.word] = 1 }
        writeCounts(KEY_FAVORITES, counts)
    }

    // ---------- 错题 ----------

    fun wrongCounts(): Map<String, Int> = readCounts(KEY_WRONG)

    fun wrongTotal(): Int = wrongCounts().values.sum()

    /** 答错：错题次数 +1，同时收藏次数 +1。 */
    fun recordWrong(word: String): Int {
        val wrong = wrongCounts().toMutableMap()
        wrong[word] = (wrong[word] ?: 0) + 1
        writeCounts(KEY_WRONG, wrong)
        return collect(word)
    }

    fun topWrong(limit: Int = 20): List<Pair<EnglishWord, Int>> {
        val byWord = EnglishWords.associateBy { it.word }
        return wrongCounts().entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .mapNotNull { entry -> byWord[entry.key]?.let { it to entry.value } }
            .take(limit)
    }

    // ---------- 当前学习任务（10 词） ----------

    fun pendingSession(): Pair<EnglishLevel, List<EnglishWord>>? {
        val raw = prefs.getString(KEY_PENDING, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            val level = EnglishLevel.valueOf(obj.getString("level"))
            val words = parseWords(obj.getJSONArray("words"))
            if (words.isEmpty()) null else level to words
        }.getOrNull()
    }

    fun ensureSession(level: EnglishLevel): List<EnglishWord> {
        pendingSession()?.let { (pendingLevel, words) ->
            if (pendingLevel == level) {
                markLearned(words)
                return words
            }
        }
        val words = planSession(level)
        val payload = JSONObject().apply {
            put("level", level.name)
            put("words", JSONArray(words.map { it.word }))
        }
        prefs.edit().putString(KEY_PENDING, payload.toString()).apply()
        markLearned(words)
        return words
    }

    fun completeSession() {
        prefs.edit().remove(KEY_PENDING).apply()
    }

    private fun planSession(level: EnglishLevel): List<EnglishWord> {
        val learned = learnedWords()
        val favorites = favoriteCounts()
        val pool = wordsOf(level)
        val fresh = pool.filter { it.word !in learned }
        val review = pool.filter { it.word in learned }
            .sortedWith(compareBy<EnglishWord> { favorites[it.word] ?: 0 }.thenBy { it.phonetic })
        val seed = System.currentTimeMillis().toInt() xor level.ordinal
        return (fresh.take(SESSION_SIZE) + review.shuffled(Random(seed)))
            .distinctBy { it.word }
            .take(SESSION_SIZE)
    }

    // ---------- 每日打榜 ----------

    fun isDailyDone(): Boolean = prefs.getString(KEY_DAILY_DATE, "") == today()

    fun dailyScore(): Int = if (isDailyDone()) prefs.getInt(KEY_DAILY_SCORE, 0) else 0

    /** 今日打榜词：错得最多的 10 个，不够时用收藏词和其余单词补齐。 */
    fun dailyWords(): List<EnglishWord> {
        val byWord = EnglishWords.associateBy { it.word }
        val wrong = wrongCounts().entries.sortedByDescending { it.value }
            .mapNotNull { byWord[it.key] }
        val favorites = favoriteCounts().entries.sortedByDescending { it.value }
            .mapNotNull { byWord[it.key] }
        val rest = EnglishWords.shuffled(Random(LocalDate.now().toEpochDay()))
        val picked = LinkedHashMap<String, EnglishWord>()
        (wrong + favorites + rest).forEach { word ->
            if (picked.size < DAILY_SIZE) picked.putIfAbsent(word.word, word)
        }
        return picked.values.toList()
    }

    /** 打榜通过：这 10 个词的收藏次数统一变为 1，并记录今日成绩。 */
    fun finishDaily(words: Collection<EnglishWord>, score: Int) {
        resetFavoritesToOne(words)
        prefs.edit()
            .putString(KEY_DAILY_DATE, today())
            .putInt(KEY_DAILY_SCORE, score)
            .apply()
    }

    // ---------- 内部 ----------

    private fun parseWords(arr: JSONArray): List<EnglishWord> {
        val byWord = EnglishWords.associateBy { it.word }
        return List(arr.length()) { arr.getString(it) }.mapNotNull { byWord[it] }
    }

    private fun readCounts(key: String): Map<String, Int> = runCatching {
        val raw = prefs.getString(key, null) ?: return emptyMap()
        val obj = JSONObject(raw)
        val map = mutableMapOf<String, Int>()
        obj.keys().forEach { word ->
            val count = obj.optInt(word)
            if (count > 0) map[word] = count
        }
        map
    }.getOrDefault(emptyMap())

    private fun writeCounts(key: String, counts: Map<String, Int>) {
        val obj = JSONObject()
        counts.forEach { (word, count) -> if (count > 0) obj.put(word, count) }
        prefs.edit().putString(key, obj.toString()).apply()
    }

    private fun today(): String = LocalDate.now().toString()

    companion object {
        const val SESSION_SIZE = 10
        const val DAILY_SIZE = 10
        private const val KEY_LEARNED = "learned"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_WRONG = "wrong"
        private const val KEY_PENDING = "pending"
        private const val KEY_DAILY_DATE = "daily_date"
        private const val KEY_DAILY_SCORE = "daily_score"
    }
}
