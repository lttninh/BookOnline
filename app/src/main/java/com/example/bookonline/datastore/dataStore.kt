package com.example.bookonline.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


data class User(
    val maNguoiDung: String,
    val hoTen: String,
    val email: String,
    val hinhAnh: String,
    val user_token: String
)

class UserStore (private val context: Context){
    companion object{
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("user")
        private val USER_ID = stringPreferencesKey("ma_nguoi_dung")
        private val USER_NAME = stringPreferencesKey("ho_ten")
        private val USER_EMAIL = stringPreferencesKey("email")
        private val USER_IMAGE = stringPreferencesKey("hinh_anh")
        private val USER_TOKEN_KEY = stringPreferencesKey("user_token")
    }

    suspend fun saveUserInfor(user: User){
        context.dataStore.edit {
            it[USER_ID] = user.maNguoiDung
            it[USER_NAME] = user.hoTen
            it[USER_EMAIL] = user.email
            it[USER_IMAGE] = user.hinhAnh
            it[USER_TOKEN_KEY] = user.user_token
        }
    }

    fun getUser() = context.dataStore.data.map {
        User(
            maNguoiDung = it[USER_ID] ?: "000",
            hoTen = it[USER_NAME] ?: "000",
            email = it[USER_EMAIL] ?: "000",
            hinhAnh = it[USER_IMAGE] ?: "000",
            user_token = it[USER_TOKEN_KEY] ?: "000"
        )
    }

    val getAccessToken: Flow<String> = context.dataStore.data.map {
            preferences -> preferences[USER_TOKEN_KEY] ?: ""
    }

    suspend fun logoutUser(){
        context.dataStore.edit { it.clear() }
    }

}