package ru.netology.nework.data.auth

import android.content.Context
import androidx.core.content.edit

class AuthStore(private val context: Context) {

    companion object {
        private const val PREFS = "auth"
        private const val KEY_TOKEN = "token"
        private const val KEY_ID = "id"
    }

    var token: String?
        get() = "QooQ5YN9A+vN+SokwhT/BhARu6EjrCjXF46vseBGp6Ji2xYD9aAADGek4LzTJM9fNGmgzXsi3pbGMye8WwkBDd2kM3w+D3Z3+wtdH/CRxHksgBYzIvSEGNgHfSb6V30nPtWXlf85tJMsc+totqrdZe1kr4copA4f6TZf3GcyujM"
        set(value) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putString(KEY_TOKEN, value) }

    var id: Long
        get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getLong(KEY_ID, 0)
        set(value) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit { putLong(KEY_ID, value) }
}