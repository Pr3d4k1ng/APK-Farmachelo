package com.farmachelo.app

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

class LoginActivity : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inicializar SessionManager
        SessionManager.initialize(this)

        setupUI()
        setupClickListeners()

        // Si ya está logueado, ir directamente a MainActivity
        if (SessionManager.isLoggedIn()) {
            goToMainActivity()
        }
    }

    private fun setupUI() {
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        loginButton = findViewById(R.id.loginButton)
        registerText = findViewById(R.id.registerText)

        // Agregar usuario demo por defecto en los campos
        emailEditText.setText("admin@farmachelo.com")
        passwordEditText.setText("123456")
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener {
            attemptLogin()
        }

        registerText.setOnClickListener {
            showRegistrationDialog()
        }
    }

    private fun attemptLogin() {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        // Validar campos
        if (email.isEmpty() || password.isEmpty()) {
            showError("Por favor, completa todos los campos")
            return
        }

        if (!isValidEmail(email)) {
            showError("Por favor, ingresa un email válido")
            return
        }

        // Verificar credenciales
        val user = SessionManager.getUserManager().loginUser(email, password)

        if (user != null) {
            // Login exitoso
            SessionManager.loginUser(user.email, user.name)
            showSuccess("¡Bienvenido, ${user.name}!")
            goToMainActivity()
        } else {
            showError("Email o contraseña incorrectos")
        }
    }

    private fun showRegistrationDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_register, null)

        val nameEditText = dialogView.findViewById<EditText>(R.id.registerNameEditText)
        val emailEditText = dialogView.findViewById<EditText>(R.id.registerEmailEditText)
        val passwordEditText = dialogView.findViewById<EditText>(R.id.registerPasswordEditText)
        val confirmPasswordEditText = dialogView.findViewById<EditText>(R.id.registerConfirmPasswordEditText)
        val errorTextView = dialogView.findViewById<TextView>(R.id.errorTextView)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Crear Nueva Cuenta")
            .setView(dialogView)
            .setPositiveButton("Registrar") { dialog, which ->
                // La lógica del registro se maneja en el onClickListener personalizado
            }
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                attemptRegistration(
                    nameEditText,
                    emailEditText,
                    passwordEditText,
                    confirmPasswordEditText,
                    errorTextView,
                    dialog
                )
            }
        }

        dialog.show()
    }

    private fun attemptRegistration(
        nameEditText: EditText,
        emailEditText: EditText,
        passwordEditText: EditText,
        confirmPasswordEditText: EditText,
        errorTextView: TextView,
        dialog: AlertDialog
    ) {
        val name = nameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()

        // Limpiar error anterior
        errorTextView.visibility = TextView.GONE

        // Validaciones
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showErrorInDialog("Todos los campos son obligatorios", errorTextView)
            return
        }

        if (!isValidEmail(email)) {
            showErrorInDialog("Por favor, ingresa un email válido", errorTextView)
            return
        }

        if (password.length < 6) {
            showErrorInDialog("La contraseña debe tener al menos 6 caracteres", errorTextView)
            return
        }

        if (password != confirmPassword) {
            showErrorInDialog("Las contraseñas no coinciden", errorTextView)
            return
        }

        // Intentar registro
        val result = SessionManager.getUserManager().registerUser(name, email, password)

        when (result) {
            is RegistrationResult.Success -> {
                val user = result.user
                showSuccess("¡Cuenta creada exitosamente! Bienvenido, ${user.name}")
                dialog.dismiss()

                // Auto-login después del registro
                SessionManager.loginUser(user.email, user.name)
                goToMainActivity()
            }
            is RegistrationResult.Error -> {
                showErrorInDialog(result.message, errorTextView)
            }
        }
    }

    private fun showErrorInDialog(message: String, errorTextView: TextView) {
        errorTextView.text = message
        errorTextView.visibility = TextView.VISIBLE
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun goToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}