package com.farmachelo.app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CartActivity : AppCompatActivity() {

    private lateinit var cartRecyclerView: RecyclerView
    private lateinit var totalTextView: TextView
    private lateinit var checkoutButton: Button
    private lateinit var backButton: Button
    private lateinit var emptyCartText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        setupUI()
        setupRecyclerView()
        updateUI()
    }

    private fun setupUI() {
        cartRecyclerView = findViewById(R.id.cartRecyclerView)
        totalTextView = findViewById(R.id.totalText)
        checkoutButton = findViewById(R.id.checkoutButton)
        backButton = findViewById(R.id.backButton)
        emptyCartText = findViewById(R.id.emptyCartText)

        checkoutButton.setOnClickListener {
            checkout()
        }

        backButton.setOnClickListener {
            finish() // Regresar a MainActivity
        }
    }

    private fun setupRecyclerView() {
        val cartItems = CartManager.getItems().toMutableList()

        val adapter = CartAdapter(
            cartItems,
            onRemoveItem = { medicine ->
                CartManager.removeItem(medicine)
                updateUI()

                // Si el carrito queda vacío, actualizar el RecyclerView
                if (CartManager.getItems().isEmpty()) {
                    cartRecyclerView.adapter?.notifyDataSetChanged()
                }
            },
            onTotalChanged = { total ->
                totalTextView.text = "Total: $${String.format("%.2f", total)}"
            }
        )

        cartRecyclerView.layoutManager = LinearLayoutManager(this)
        cartRecyclerView.adapter = adapter
    }

    private fun updateUI() {
        val total = CartManager.getTotal()
        val cartItems = CartManager.getItems()

        totalTextView.text = "Total: $${String.format("%.2f", total)}"

        if (cartItems.isEmpty()) {
            emptyCartText.visibility = TextView.VISIBLE
            cartRecyclerView.visibility = RecyclerView.GONE
            checkoutButton.isEnabled = false
            checkoutButton.text = "Carrito Vacío"
        } else {
            emptyCartText.visibility = TextView.GONE
            cartRecyclerView.visibility = RecyclerView.VISIBLE
            checkoutButton.isEnabled = true
            checkoutButton.text = "Finalizar Compra"
        }
    }

    private fun checkout() {
        val total = CartManager.getTotal()
        val itemCount = CartManager.getItemCount()

        Toast.makeText(this, "¡Compra exitosa! $itemCount productos - Total: $${String.format("%.2f", total)}", Toast.LENGTH_LONG).show()

        // Limpiar el carrito
        CartManager.clearCart()

        // Regresar al MainActivity
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        finish()
    }
}