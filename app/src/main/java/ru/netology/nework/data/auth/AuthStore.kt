package ru.netology.nework.data.auth

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore("auth")

class AuthStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    companion object {
        private val ID_KEY = longPreferencesKey("id")
        private val TOKEN_KEY = stringPreferencesKey("token")
        private val AVATAR_KEY = stringPreferencesKey("avatar")
    }

    val auth: Flow<AuthState> = context.dataStore.data.map { prefs ->
        AuthState(
            id = prefs[ID_KEY],
            token = prefs[TOKEN_KEY],
            avatar = prefs[AVATAR_KEY],
        )
    }

    suspend fun save(state: AuthState) {
        context.dataStore.edit { prefs ->
            prefs[ID_KEY] = requireNotNull(state.id)
            prefs[TOKEN_KEY] = requireNotNull(state.token)
            state.avatar?.let { prefs[AVATAR_KEY] = it }
        }
    }

    suspend fun clear() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}