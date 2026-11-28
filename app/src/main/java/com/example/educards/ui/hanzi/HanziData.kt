package com.example.educards.ui.hanzi

data class HanziItem(
    val char: String,
    val pinyin: String,
    val emoji: String,
    val word1: String,
    val word2: String
) {
    val words: List<String> get() = listOf(word1, word2)
}

val HanziItems: List<HanziItem> = listOf(
    HanziItem("一", "yī", "🍎", "一个", "一起"),
    HanziItem("二", "èr", "🍎🍎", "二月", "二十"),
    HanziItem("三", "sān", "🍎🍎🍎", "三天", "三月"),
    HanziItem("上", "shàng", "⬆️", "上面", "上学"),
    HanziItem("下", "xià", "⬇️", "下面", "下雨"),
    HanziItem("人", "rén", "🧒", "大人", "人们"),
    HanziItem("口", "kǒu", "👄", "门口", "开口"),
    HanziItem("手", "shǒu", "✋", "小手", "手心"),
    HanziItem("足", "zú", "🦶", "足球", "手足"),
    HanziItem("目", "mù", "👁️", "目光", "耳目"),
    HanziItem("日", "rì", "☀️", "日出", "生日"),
    HanziItem("月", "yuè", "🌙", "月亮", "月光"),
    HanziItem("山", "shān", "⛰️", "高山", "山水"),
    HanziItem("水", "shuǐ", "💧", "水果", "河水"),
    HanziItem("火", "huǒ", "🔥", "火车", "大火"),
    HanziItem("田", "tián", "🌾", "田地", "水田"),
    HanziItem("木", "mù", "🌳", "木头", "树木"),
    HanziItem("禾", "hé", "🌱", "禾苗", "禾田"),
    HanziItem("鸟", "niǎo", "🐦", "小鸟", "鸟儿"),
    HanziItem("鱼", "yú", "🐟", "金鱼", "鱼儿"),
    HanziItem("花", "huā", "🌸", "花朵", "红花"),
    HanziItem("草", "cǎo", "🌿", "小草", "草地"),
    HanziItem("车", "chē", "🚗", "汽车", "车子"),
    HanziItem("门", "mén", "🚪", "大门", "家门"),
    HanziItem("窗", "chuāng", "🪟", "窗户", "窗外"),
    HanziItem("狗", "gǒu", "🐶", "小狗", "花狗"),
    HanziItem("猫", "māo", "🐱", "小猫", "花猫"),
    HanziItem("马", "mǎ", "🐴", "小马", "马路"),
    HanziItem("牛", "niú", "🐮", "小牛", "牛奶"),
    HanziItem("羊", "yáng", "🐑", "小羊", "山羊"),
    HanziItem("虫", "chóng", "🐛", "小虫", "虫子"),
    HanziItem("雨", "yǔ", "🌧️", "雨天", "雨水")
)
