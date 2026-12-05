package com.shortvideo.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** 使用 DataStore Preferences 保存登录态与当前用户。 */
@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create {
        context.preferencesDataStoreFile("user_prefs")
    }

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        private val USER_ID_KEY = stringPreferencesKey("current_user_id")
    }

    val currentToken: Flow<String?> = dataStore.data.map { it[TOKEN_KEY] }
    val currentRefreshToken: Flow<String?> = dataStore.data.map { it[REFRESH_TOKEN_KEY] }
    val currentUserId: Flow<String?> = dataStore.data.map { it[USER_ID_KEY] }
    val isLoggedIn: Flow<Boolean> = currentToken.map { !it.isNullOrBlank() }

    suspend fun saveToken(token: String) {
        dataStore.edit { it[TOKEN_KEY] = token }
    }

    suspend fun saveSession(accessToken: String, refreshToken: String?, userId: String) {
        dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[REFRESH_TOKEN_KEY] = refreshToken
            }
            prefs[USER_ID_KEY] = userId
        }
    }

    suspend fun saveUserId(id: String) {
        dataStore.edit { it[USER_ID_KEY] = id }
    }

    suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
            prefs.remove(REFRESH_TOKEN_KEY)
            prefs.remove(USER_ID_KEY)
        }
    }
}
