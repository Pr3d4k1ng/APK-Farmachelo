package com.farmachelo.app

import android.content.Context
import android.content.SharedPreferences

// Esta clase maneja el inicio y cierre de sesión
object SessionManager {

    private const val PREF_NAME = "FarmacheloPref"
    private const val KEY_IS_LOGGED_IN = "isLoggedIn"
    private const val KEY_USER_EMAIL = "userEmail"
    private const val KEY_USER_NAME = "userName"
    private const val KEY_USER_FULL_NAME = "userFullName"

    private lateinit var preferences: SharedPreferences
    private lateinit var userManager: UserManager

    // Inicializar en LoginActivity
    fun initialize(context: Context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        userManager = UserManager(context)
    }

    // Obtener UserManager
    fun getUserManager(): UserManager {
        return userManager
    }

    // Guardar datos de sesión
    fun loginUser(email: String, name: String) {
        val user = userManager.getUserByEmail(email)
        val fullName = user?.name ?: name

        preferences.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_FULL_NAME, fullName)
            apply()
        }
    }

    // Cerrar sesión
    fun logoutUser() {
        preferences.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, false)
            remove(KEY_USER_EMAIL)
            remove(KEY_USER_NAME)
            remove(KEY_USER_FULL_NAME)
            apply()
        }
        CartManager.clearCart() // Limpiar carrito al cerrar sesión
    }

    // Verificar si hay sesión activa
    fun isLoggedIn(): Boolean {
        return preferences.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    // Obtener email del usuario
    fun getUserEmail(): String {
        return preferences.getString(KEY_USER_EMAIL, "") ?: ""
    }

    // Obtener nombre del usuario (para mostrar)
    fun getUserName(): String {
        return preferences.getString(KEY_USER_NAME, "Cliente") ?: "Cliente"
    }

    // Obtener nombre completo del usuario
    fun getUserFullName(): String {
        return preferences.getString(KEY_USER_FULL_NAME, "Cliente Farmachelo") ?: "Cliente Farmachelo"
    }

    // Obtener datos completos del usuario
    fun getCurrentUser(): User? {
        val email = getUserEmail()
        return if (email.isNotEmpty()) userManager.getUserByEmail(email) else null
    }
}