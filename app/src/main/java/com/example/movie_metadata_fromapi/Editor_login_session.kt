package com.example.movie_metadata_fromapi

import android.content.Context

//object Editor_login_session {
//    private const val PREF_NAME = "user_session"
//    private const val KEY_USER_ID = "user_id"
//
//    fun saveUserId(context: Context, userId: Int) {
//        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
//            .edit()
//            .putInt(KEY_USER_ID, userId)
//            .apply()
//    }
//
//    fun getUserId(context: Context): Int {
//        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
//            .getInt(KEY_USER_ID, -1)
//    }
//
//    fun logout(context: Context) {
//        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
//            .edit()
//            .remove(KEY_USER_ID)
//            .apply()
//    }
//
//    fun isLoggedIn(context: Context): Boolean {
//        return getUserId(context) != -1
 //   }
object Editor_login_session {

    private const val PREF_NAME = "user_session"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_ROLE = "user_role"   // ⭐ added

    fun saveUser(context: Context, userId: Int, role: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_USER_ID, userId)
            .putString(KEY_ROLE, role)
            .apply()
    }

    // keep old method (for compatibility)
    fun saveUserId(context: Context, userId: Int, role: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_USER_ID, userId)
            .apply()
    }

    fun getUserId(context: Context): Int {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_USER_ID, -1)
    }

    fun getRole(context: Context): String {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ROLE, "") ?: ""
    }

    fun logout(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }

    fun isLoggedIn(context: Context): Boolean {
        return getUserId(context) != -1
    }
}

