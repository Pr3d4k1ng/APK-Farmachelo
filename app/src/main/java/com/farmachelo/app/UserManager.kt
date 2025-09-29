package com.farmachelo.app

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Esta clase maneja el registro y login de usuarios de forma persistente
class UserManager(private val context: Context) {

    private val preferences: SharedPreferences = context.getSharedPreferences("UsersPref", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val keyUsers = "registered_users"

    // Obtener lista de usuarios registrados
    private fun getUsers(): MutableList<User> {
        val usersJson = preferences.getString(keyUsers, "[]")
        val type = object : TypeToken<MutableList<User>>() {}.type
        return gson.fromJson(usersJson, type) ?: mutableListOf()
    }

    // Guardar lista de usuarios
    private fun saveUsers(users: List<User>) {
        val usersJson = gson.toJson(users)
        preferences.edit().putString(keyUsers, usersJson).apply()
    }

    // Registrar nuevo usuario
    fun registerUser(name: String, email: String, password: String): RegistrationResult {
        // Validaciones
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            return RegistrationResult.Error("Todos los campos son obligatorios")
        }

        if (!isValidEmail(email)) {
            return RegistrationResult.Error("Por favor, ingresa un email válido")
        }

        if (password.length < 6) {
            return RegistrationResult.Error("La contraseña debe tener al menos 6 caracteres")
        }

        if (emailExists(email)) {
            return RegistrationResult.Error("Este email ya está registrado")
        }

        // Crear y guardar nuevo usuario
        val newUser = User(email, password, name)
        val users = getUsers()
        users.add(newUser)
        saveUsers(users)

        return RegistrationResult.Success(newUser)
    }

    // Verificar credenciales de login
    fun loginUser(email: String, password: String): User? {
        val users = getUsers()
        return users.find { it.email == email && it.password == password }
    }

    // Verificar si email existe
    fun emailExists(email: String): Boolean {
        val users = getUsers()
        return users.any { it.email == email }
    }

    // Obtener usuario por email
    fun getUserByEmail(email: String): User? {
        val users = getUsers()
        return users.find { it.email == email }
    }

    // Validar formato de email
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    // Obtener todos los usuarios (para debug)
    fun getAllUsers(): List<User> {
        return getUsers()
    }
}

// Resultado del registro
sealed class RegistrationResult {
    data class Success(val user: User) : RegistrationResult()
    data class Error(val message: String) : RegistrationResult()
}