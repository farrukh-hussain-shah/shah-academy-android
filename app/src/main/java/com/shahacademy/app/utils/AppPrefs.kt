package com.shahacademy.app.utils

import android.content.Context
import android.content.SharedPreferences
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

object AppPrefs {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    private val ready get() = ::prefs.isInitialized

    var isOnboardingCompleted by boolean(false)
    var isLoggedIn by boolean(false)
    var isSetupCompleted by boolean(false)
    var languageCode by string("en")
    var authToken by string("")
    var phone by string("")
    var userName by string("")
    var userEmail by string("")
    var commissionId by int(0)
    var commissionCode by string("")
    var postId by int(0)
    var postTitle by string("")
    var referralSource by string("")
    var gender by string("")
    var dateOfBirth by string("")
    var city by string("")
    var targetExamYear by int(0)
    var avatarUri by string("")

    val currentLanguageCode: String
        get() = if (ready) languageCode else "en"

    private fun boolean(default: Boolean) = object : ReadWriteProperty<AppPrefs, Boolean> {
        override fun getValue(thisRef: AppPrefs, property: KProperty<*>) = prefs.getBoolean(property.name, default)
        override fun setValue(thisRef: AppPrefs, property: KProperty<*>, value: Boolean) =
            prefs.edit().putBoolean(property.name, value).apply()
    }

    private fun int(default: Int) = object : ReadWriteProperty<AppPrefs, Int> {
        override fun getValue(thisRef: AppPrefs, property: KProperty<*>) = prefs.getInt(property.name, default)
        override fun setValue(thisRef: AppPrefs, property: KProperty<*>, value: Int) =
            prefs.edit().putInt(property.name, value).apply()
    }

    private fun string(default: String) = object : ReadWriteProperty<AppPrefs, String> {
        override fun getValue(thisRef: AppPrefs, property: KProperty<*>) = prefs.getString(property.name, default) ?: default
        override fun setValue(thisRef: AppPrefs, property: KProperty<*>, value: String) =
            prefs.edit().putString(property.name, value).apply()
    }
}
