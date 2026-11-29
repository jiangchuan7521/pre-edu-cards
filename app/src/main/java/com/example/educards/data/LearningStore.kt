package com.example.educards.data

import android.content.Context
import com.example.educards.ui.hanzi.HanziItem
import com.example.educards.ui.hanzi.HanziItems
import org.json.JSONArray
import org.json.JSONObject

data class CharStat(
    val learned: Boolean = false,
    val tests: Int = 0,
    val correct: Int = 0,
    val mastered: Boolean = false,
    val lastSeen: Long = 0L
)

class LearningStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "learning_progress_${AccountStore.scope(context)}",
        Context.MODE_PRIVATE
    )

    fun stats(): Map<String, CharStat> {
        val map = mutableMapOf<String, CharStat>()
        val raw = prefs.getString(KEY_STATS, null) ?: return map
        runCatching {
            val obj = JSONObject(raw)
            obj.keys().forEach { char ->
                val o = obj.getJSONObject(char)
                map[char] = CharStat(
                    learned = o.optBoolean("l"),
                    tests = o.optInt("t"),
                    correct = o.optInt("c"),
                    mastered = o.optBoolean("m"),
                    lastSeen = o.optLong("s")
                )
            }
        }
        return map
    }

    fun stat(char: String): CharStat = stats()[char] ?: CharStat()

    private fun saveStats(map: Map<String, CharStat>) {
        val obj = JSONObject()
        map.forEach { (char, s) ->
            obj.put(
                char,
                JSONObject().apply {
                    put("l", s.learned)
                    put("t", s.tests)
                    put("c", s.correct)
                    put("m", s.mastered)
                    put("s", s.lastSeen)
                }
            )
        }
        prefs.edit().putString(KEY_STATS, obj.toString()).apply()
    }

    fun markLearned(chars: Collection<String>) {
        if (chars.isEmpty()) return
        val now = System.currentTimeMillis()
        val map = stats().toMutableMap()
        chars.forEach { char ->
            val s = map[char] ?: CharStat()
            map[char] = s.copy(learned = true, lastSeen = now)
        }
        saveStats(map)
    }

    fun recordTest(char: String, correct: Boolean) {
        val map = stats().toMutableMap()
        val s = map[char] ?: CharStat()
        val tests = s.tests + 1
        val rights = s.correct + if (correct) 1 else 0
        map[char] = s.copy(
            learned = true,
            tests = tests,
            correct = rights,
            mastered = s.mastered || rights >= MASTER_CORRECT,
            lastSeen = System.currentTimeMillis()
        )
        saveStats(map)
    }

    fun steps(): Int = prefs.getInt(KEY_STEPS, 0)

    fun rewards(): Int = prefs.getInt(KEY_REWARDS, 0)

    fun addStep(): Int {
        val next = steps() + 1
        prefs.edit().putInt(KEY_STEPS, next).apply()
        return next
    }

    fun addReward() {
        prefs.edit().putInt(KEY_REWARDS, rewards() + 1).apply()
    }

    fun pendingChars(): List<String> = runCatching {
        val arr = JSONArray(prefs.getString(KEY_PENDING, "[]"))
        List(arr.length()) { arr.getString(it) }
    }.getOrDefault(emptyList())

    /** 每个台阶（全局第 N 阶）学过的字，用于历史回顾。 */
    fun stepChars(): Map<Int, List<String>> {
        val raw = prefs.getString(KEY_STEP_CHARS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val map = mutableMapOf<Int, List<String>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val arr = obj.getJSONArray(key)
                map[key.toInt()] = List(arr.length()) { arr.getString(it) }
            }
            map
        }.getOrDefault(emptyMap())
    }

    fun saveStepChars(step: Int, chars: List<String>) {
        if (step <= 0 || chars.isEmpty()) return
        val obj = runCatching { JSONObject(prefs.getString(KEY_STEP_CHARS, "{}") ?: "{}") }
            .getOrDefault(JSONObject())
        obj.put(step.toString(), JSONArray(chars))
        prefs.edit().putString(KEY_STEP_CHARS, obj.toString()).apply()
    }

    /**
     * 旧版本没保存每步的卡片：按小考时间把学过的字聚成场次（间隔超过 5 分钟算新的一场，
     * 同一场里的字 lastSeen 很接近），把最近的场次按顺序落到最新的台阶上。
     * 已存在真实记录时不做任何事。
     */
    fun ensureStepCharsHistory(totalSteps: Int) {
        if (totalSteps <= 0 || stepChars().isNotEmpty()) return
        val learned = stats().filterValues { it.learned }
            .entries
            .sortedBy { it.value.lastSeen }
            .map { it.key to it.value.lastSeen }
        if (learned.isEmpty()) return
        val groups = mutableListOf<MutableList<String>>()
        var lastTs = 0L
        for ((char, ts) in learned) {
            if (groups.isEmpty() || ts - lastTs > SESSION_GAP_MS) groups.add(mutableListOf())
            groups.last() += char
            lastTs = ts
        }
        val recent = if (groups.size > totalSteps) groups.takeLast(totalSteps) else groups
        val start = totalSteps - recent.size + 1
        val obj = JSONObject()
        recent.forEachIndexed { i, chars ->
            obj.put((start + i).toString(), JSONArray(chars.take(SESSION_SIZE)))
        }
        prefs.edit().putString(KEY_STEP_CHARS, obj.toString()).apply()
    }

    fun savePending(chars: List<String>) {
        prefs.edit().putString(KEY_PENDING, JSONArray(chars).toString()).apply()
    }

    fun clearPending() {
        prefs.edit().remove(KEY_PENDING).apply()
    }

    /** 5 个新字 + 5 个快遗忘的字；不够时用另一类补齐。 */
    fun planChars(): List<String> {
        val stats = stats()
        val newPool = HanziItems.filter { stats[it.char]?.learned != true }
        val reviewPool = HanziItems
            .filter {
                val s = stats[it.char] ?: return@filter false
                s.learned && !s.mastered && s.tests < MAX_TESTS
            }
            .sortedWith(
                compareBy<HanziItem> { stats[it.char]!!.correct - stats[it.char]!!.tests }
                    .thenBy { stats[it.char]!!.lastSeen }
            )

        val picks = mutableListOf<HanziItem>()
        val picked = mutableSetOf<String>()
        fun addFrom(list: List<HanziItem>, limit: Int) {
            var added = 0
            for (item in list) {
                if (added >= limit || picks.size >= SESSION_SIZE) break
                if (picked.add(item.char)) {
                    picks += item
                    added++
                }
            }
        }
        addFrom(newPool, 5)
        addFrom(reviewPool, 5)
        addFrom(newPool, SESSION_SIZE)
        addFrom(reviewPool, SESSION_SIZE)

        if (picks.isEmpty()) {
            // 所有字都已掌握或测满 5 次：挑最久没见的一组做巩固复习轮
            val reset = HanziItems.sortedBy { stats[it.char]?.lastSeen ?: 0L }.take(SESSION_SIZE)
            val map = stats.toMutableMap()
            reset.forEach {
                map[it.char] = CharStat(learned = true, lastSeen = 0L)
            }
            saveStats(map)
            return reset.map { it.char }
        }
        return picks.map { it.char }
    }

    /** 取（或新建）本次待测字组，并把这些字标记为已学。 */
    fun ensureSession(): List<HanziItem> {
        var chars = pendingChars()
        if (chars.isEmpty()) {
            chars = planChars()
            savePending(chars)
        }
        markLearned(chars)
        val byChar = HanziItems.associateBy { it.char }
        return chars.mapNotNull { byChar[it] }
    }

    companion object {
        const val SESSION_SIZE = 10
        const val MAX_TESTS = 5
        const val MASTER_CORRECT = 2
        private const val KEY_STATS = "stats"
        private const val KEY_STEPS = "steps"
        private const val KEY_REWARDS = "rewards"
        private const val KEY_PENDING = "pending"
        private const val KEY_STEP_CHARS = "step_chars"
        private const val SESSION_GAP_MS = 5 * 60 * 1000L
    }
}