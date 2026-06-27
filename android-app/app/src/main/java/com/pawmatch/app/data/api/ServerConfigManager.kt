package com.pawmatch.app.data.api

import android.content.Context
import android.content.SharedPreferences

object ServerConfigManager {
    private const val PREF_NAME = "pawmatch_server_config"
    private const val KEY_SERVER_URL = "server_url"
    // 默认服务器地址（发布时请修改为实际服务器域名或 IP）
    const val DEFAULT_URL = "http://10.0.2.2:8080/api/"  // Android 模拟器 → 宿主机 localhost

    private var prefs: SharedPreferences? = null

    fun init(ctx: Context) {
        prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    var serverUrl: String
        get() = prefs?.getString(KEY_SERVER_URL, DEFAULT_URL) ?: DEFAULT_URL
        set(value) {
            prefs?.edit()?.putString(KEY_SERVER_URL, value)?.apply()
        }
}
