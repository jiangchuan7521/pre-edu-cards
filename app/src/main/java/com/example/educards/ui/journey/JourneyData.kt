package com.example.educards.ui.journey

data class Mountain(
    val name: String,
    val animal: String,
    val animalName: String,
    val steps: Int,
    val foods: List<String>
)

val Mountains: List<Mountain> = listOf(
    Mountain("猴山", "🐒", "小猴子", 12, listOf("🍌", "🍎", "🥜")),
    Mountain("小松鼠山", "🐿️", "小松鼠", 12, listOf("🌰", "🍄", "🍒")),
    Mountain("小猪山", "🐷", "小猪", 12, listOf("🍠", "🌽", "🍎")),
    Mountain("小羊山", "🐑", "小羊", 12, listOf("🥬", "🥕", "🍓")),
    Mountain("小马山", "🐴", "小马", 12, listOf("🍎", "🥕", "🌾")),
    Mountain("老虎山", "🐯", "小老虎", 15, listOf("🍉", "🍇", "🍊"))
)

val TotalSteps: Int = Mountains.sumOf { it.steps }

data class Location(
    val mountainIndex: Int,
    val stepsDone: Int,
    val finishedAll: Boolean
) {
    val mountain: Mountain get() = Mountains[mountainIndex]
}

fun locate(totalSteps: Int): Location {
    var remaining = totalSteps
    Mountains.forEachIndexed { index, mountain ->
        if (remaining < mountain.steps) return Location(index, remaining, false)
        remaining -= mountain.steps
    }
    return Location(Mountains.lastIndex, Mountains.last().steps, true)
}

fun cumulativeEnd(index: Int): Int = Mountains.take(index + 1).sumOf { it.steps }

/** 第 3、6、9… 个台阶是奖励台阶，返回该台阶对应的食物（没有则 null）。 */
fun rewardFoodFor(mountain: Mountain, stepNumber: Int): String? {
    if (stepNumber <= 0 || stepNumber >= mountain.steps) return null
    if (stepNumber % 3 != 0) return null
    val order = stepNumber / 3 - 1
    return mountain.foods[order.mod(mountain.foods.size)]
}

private val FoodNames = mapOf(
    "🍌" to "香蕉", "🍎" to "苹果", "🥜" to "花生",
    "🌰" to "松果", "🍄" to "蘑菇", "🍒" to "樱桃",
    "🍠" to "红薯", "🌽" to "玉米",
    "🥬" to "青菜", "🥕" to "胡萝卜", "🍓" to "草莓",
    "🌾" to "谷穗",
    "🍉" to "西瓜", "🍇" to "葡萄", "🍊" to "橘子"
)

fun foodName(food: String): String = FoodNames[food] ?: "好吃的"