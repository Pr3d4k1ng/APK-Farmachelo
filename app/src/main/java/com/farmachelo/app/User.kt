package com.farmachelo.app

import java.io.Serializable

// Clase para representar un usuario
data class User(
    val email: String,
    val password: String,
    val name: String = "Cliente Farmachelo"
) : Serializable