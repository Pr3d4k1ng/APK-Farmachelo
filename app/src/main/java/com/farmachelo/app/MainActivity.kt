package com.farmachelo.app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var cartButton: Button
    private lateinit var medicinesRecyclerView: RecyclerView
    private lateinit var welcomeText: TextView
    private lateinit var userInfoText: TextView
    private lateinit var logoutButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Verificar si el usuario está logueado
        if (!SessionManager.isLoggedIn()) {
            goToLoginActivity()
            return
        }

        setupUI()
        setupRecyclerView()
        updateUI()
    }

    private fun setupUI() {
        cartButton = findViewById(R.id.cartButton)
        medicinesRecyclerView = findViewById(R.id.medicinesRecyclerView)

        // Crear elementos de la interfaz de usuario
        welcomeText = TextView(this).apply {
            textSize = 20f
            setTextColor(resources.getColor(android.R.color.black))
            setPadding(0, 0, 0, 10)
        }

        userInfoText = TextView(this).apply {
            textSize = 14f
            setTextColor(resources.getColor(android.R.color.darker_gray))
            setPadding(0, 0, 0, 20)
        }

        logoutButton = Button(this).apply {
            text = "Cerrar Sesión"
            setOnClickListener { logout() }
            setBackgroundColor(resources.getColor(android.R.color.holo_red_light))
            setTextColor(resources.getColor(android.R.color.white))
            setPadding(30, 10, 30, 10)
        }

        // Modificar el layout principal para agregar estos elementos
        val mainLayout = findViewById<LinearLayout>(R.id.mainLayout)
        mainLayout?.apply {
            // Agregar elementos al inicio del layout
            addView(createHeaderLayout(), 0)
        }

        cartButton.setOnClickListener {
            openCart()
        }
    }

    private fun createHeaderLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, 20)

            addView(welcomeText)
            addView(userInfoText)
            addView(logoutButton)
        }
    }

    private fun setupRecyclerView() {
        val medicines = getSampleMedicines()
        val adapter = MedicineAdapter(medicines) { medicine ->
            addToCart(medicine)
        }

        medicinesRecyclerView.layoutManager = LinearLayoutManager(this)
        medicinesRecyclerView.adapter = adapter
    }

    private fun getSampleMedicines(): List<Medicine> {
        return listOf(
            Medicine(1, "Paracetamol 500mg", "Alivia el dolor y reduce la fiebre", 5.99, android.R.drawable.ic_menu_add, false),
            Medicine(2, "Ibuprofeno 400mg", "Antiinflamatorio para dolores musculares", 8.50, android.R.drawable.ic_menu_add, false),
            Medicine(3, "Amoxicilina 500mg", "Antibiótico para infecciones bacterianas", 15.75, android.R.drawable.ic_menu_add, true),
            Medicine(4, "Omeprazol 20mg", "Protector gástrico", 12.25, android.R.drawable.ic_menu_add, false),
            Medicine(5, "Loratadina 10mg", "Antialérgico para rinitis y urticaria", 7.80, android.R.drawable.ic_menu_add, false)
        )
    }

    private fun addToCart(medicine: Medicine) {
        if (medicine.requiresPrescription) {
            Toast.makeText(this, "⚠️ ${medicine.name} requiere receta médica", Toast.LENGTH_LONG).show()
            return
        }

        CartManager.addItem(medicine)
        updateCartButton()
        Toast.makeText(this, "✅ ${medicine.name} agregado al carrito", Toast.LENGTH_SHORT).show()
    }

    private fun updateCartButton() {
        val total = CartManager.getTotal()
        val itemCount = CartManager.getItemCount()
        cartButton.text = "Ver Carrito ($itemCount) - Total: $${String.format("%.2f", total)}"
    }

    private fun updateUI() {
        val currentUser = SessionManager.getCurrentUser()
        val userName = SessionManager.getUserFullName()
        val userEmail = SessionManager.getUserEmail()

        welcomeText.text = "¡Bienvenido, $userName!"
        userInfoText.text = "Sesión: $userEmail"
        updateCartButton()

        // Mostrar mensaje personalizado para usuarios nuevos
        if (userEmail != "admin@farmachelo.com") {
            Toast.makeText(this, "¡Hola $userName! Disfruta de tu experiencia en Farmachelo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCart() {
        if (CartManager.getItems().isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, CartActivity::class.java)
        startActivity(intent)
    }

    private fun logout() {
        SessionManager.logoutUser()
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
        goToLoginActivity()
    }

    private fun goToLoginActivity() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        updateUI()
    }
}