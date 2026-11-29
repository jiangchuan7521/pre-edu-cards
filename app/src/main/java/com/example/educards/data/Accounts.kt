package com.example.educards.data

import android.content.Context

data class Account(
    val id: String,
    val name: String,
    val avatar: String,
    val colorIndex: Int
)

val DefaultAccounts: List<Account> = listOf(
    Account("mabohao", "马伯豪", "🦁", 0),
    Account("maxier", "马熙儿", "🐰", 1),
    Account("malinger", "马灵儿", "🐼", 2)
)

/** 当前账号与账号选择。三个默认账号直接点选进入，不设密码。 */
class AccountStore(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun currentId(): String? = prefs.getString(KEY_CURRENT, null)

    fun current(): Account? = DefaultAccounts.firstOrNull { it.id == currentId() }

    fun select(id: String): Account? {
        val account = DefaultAccounts.firstOrNull { it.id == id } ?: return null
        prefs.edit().putString(KEY_CURRENT, id).apply()
        return account
    }

    companion object {
        private const val PREFS_NAME = "accounts"
        private const val KEY_CURRENT = "current"

        /** 每个账号独立保存学习数据；未登录时落到 guest。 */
        fun scope(context: Context): String =
            AccountStore(context).currentId() ?: "guest"
    }
}
