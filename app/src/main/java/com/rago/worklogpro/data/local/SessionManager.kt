package com.rago.worklogpro.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rago.worklogpro.domain.model.User
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

@Singleton
class SessionManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    companion object {
        private val USER_ID = stringPreferencesKey("user_id")
        private val FULL_NAME = stringPreferencesKey("full_name")
        private val EMAIL = stringPreferencesKey("email")
        private val TOKEN = stringPreferencesKey("token")
    }

    val user: Flow<User?> = context.dataStore.data.map { preferences ->
        val id = preferences[USER_ID]
        val fullName = preferences[FULL_NAME]
        val email = preferences[EMAIL]
        val token = preferences[TOKEN]

        if (id != null && fullName != null && email != null) {
            User(id, fullName, email, token)
        } else {
            null
        }
    }

    suspend fun saveSession(user: User) {
        context.dataStore.edit { preferences ->
            preferences[USER_ID] = user.id
            preferences[FULL_NAME] = user.fullName
            preferences[EMAIL] = user.email
            user.token?.let { preferences[TOKEN] = it }
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
