package com.farmachelo.app

import java.io.Serializable

data class Medicine(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val imageResId: Int,
    val requiresPrescription: Boolean
) : Serializable