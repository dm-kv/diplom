package ru.netology.nework.data.auth

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore


interface AuthStore {
    val token: Flow<String?>
    val id: Flow<Long?>
    suspend fun saveToken(token: String)
    suspend fun saveId(id: Long)
    suspend fun clear()
}

private val Context.authDataStore by preferencesDataStore(name = "auth")
class AuthStoreImpl(private val context: Context) : AuthStore {

    private val TOKEN_KEY = stringPreferencesKey("token")
    private val ID_KEY = longPreferencesKey("id")

    override val token: Flow<String?> =
        context.authDataStore.data.map { it[TOKEN_KEY] }

    override val id: Flow<Long?> =
        context.authDataStore.data.map { it[ID_KEY] }

    override suspend fun saveToken(token: String) {
        context.authDataStore.edit { it[TOKEN_KEY] = token }
    }

    override suspend fun saveId(id: Long) {
        context.authDataStore.edit { it[ID_KEY] = id }
    }

    override suspend fun clear() {
        context.authDataStore.edit {
            it.remove(TOKEN_KEY)
            it.remove(ID_KEY)
        }
    }
}