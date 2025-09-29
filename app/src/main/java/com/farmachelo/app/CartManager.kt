package com.farmachelo.app

object CartManager {
    private val cartItems = mutableListOf<Medicine>()

    fun addItem(medicine: Medicine) {
        cartItems.add(medicine)
    }

    fun removeItem(medicine: Medicine) {
        cartItems.remove(medicine)
    }

    fun getItems(): List<Medicine> {
        return cartItems.toList()
    }

    fun clearCart() {
        cartItems.clear()
    }

    fun getTotal(): Double {
        return cartItems.sumOf { it.price }
    }

    fun getItemCount(): Int {
        return cartItems.size
    }
}