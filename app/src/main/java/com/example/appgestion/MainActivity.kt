package com.example.appgestion

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

class MainActivity : AppCompatActivity() {

    private lateinit var editTextUsuario: EditText
    private lateinit var editTextContrasena: EditText
    private lateinit var eyeButton: ImageView
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Log.d("LOGIN_DEBUG", "MainActivity creado")

        // Inicializar Firebase Auth
        auth = Firebase.auth

        // Inicializar vistas
        initViews()

        // Configurar funcionalidades
        setupEyeButton()
        setupLoginButton()
        setupOlvideContrasena()

        // Verificar si ya hay un usuario logueado
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Usuario ya está logueado, ir directamente al Dashboard
            Log.d("LOGIN_DEBUG", "Usuario ya autenticado: ${currentUser.email}")
            goToDashboard()
        }
    }

    private fun initViews() {
        editTextUsuario = findViewById(R.id.usuario)
        editTextContrasena = findViewById(R.id.contrasena)
        eyeButton = findViewById(R.id.eyeButton)
        Log.d("LOGIN_DEBUG", "Vistas inicializadas")
    }

    private fun setupEyeButton() {
        eyeButton.setOnClickListener {
            Log.d("LOGIN_DEBUG", "Botón ojo clickeado")
            if (editTextContrasena.inputType == 129) {
                editTextContrasena.inputType = 1
                eyeButton.setImageResource(R.drawable.ojito)
            } else {
                editTextContrasena.inputType = 129
                eyeButton.setImageResource(R.drawable.ojito)
            }
            editTextContrasena.setSelection(editTextContrasena.text.length)
        }
    }

    private fun setupLoginButton() {
        val btnIngresar = findViewById<android.view.View>(R.id.btn_ingresar)
        Log.d("LOGIN_DEBUG", "Botón ingresar encontrado: $btnIngresar")

        btnIngresar.setOnClickListener {
            Log.d("LOGIN_DEBUG", "Botón ingresar CLICKEADO")
            loginUsuario()
        }
    }

    private fun setupOlvideContrasena() {
        val olvideContrasena = findViewById<android.widget.TextView>(R.id.olvide)
        olvideContrasena.setOnClickListener {
            showBeautifulNotification("Contacte al administrador para recuperar su contraseña", NotificationType.INFO)
        }
    }

    private fun loginUsuario() {
        Log.d("LOGIN_DEBUG", "Método loginUsuario llamado")

        val email = editTextUsuario.text.toString().trim()
        val contrasena = editTextContrasena.text.toString().trim()

        Log.d("LOGIN_DEBUG", "Email: $email, Contraseña: $contrasena")

        // Validaciones básicas
        if (email.isEmpty()) {
            editTextUsuario.error = "Ingrese su email"
            showBeautifulNotification("Por favor, ingrese su email", NotificationType.WARNING)
            Log.d("LOGIN_DEBUG", "Email vacío")
            return
        }

        if (contrasena.isEmpty()) {
            editTextContrasena.error = "Ingrese su contraseña"
            showBeautifulNotification("Por favor, ingrese su contraseña", NotificationType.WARNING)
            Log.d("LOGIN_DEBUG", "Contraseña vacía")
            return
        }

        // Validar formato de email
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editTextUsuario.error = "Ingrese un email válido"
            showBeautifulNotification("El formato del email no es válido", NotificationType.WARNING)
            Log.d("LOGIN_DEBUG", "Email inválido")
            return
        }

        // Mostrar progreso bonito
        showBeautifulNotification("Iniciando sesión...", NotificationType.LOADING)

        // Firebase Authentication
        auth.signInWithEmailAndPassword(email, contrasena)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Login exitoso
                    Log.d("LOGIN_DEBUG", "Login Firebase exitoso")
                    val user = auth.currentUser
                    showBeautifulNotification("¡Bienvenido ${user?.email}!", NotificationType.SUCCESS)
                    goToDashboard()
                } else {
                    // Login fallido
                    Log.w("LOGIN_DEBUG", "Error en login Firebase", task.exception)
                    val errorMessage = when {
                        task.exception?.message?.contains("INVALID_LOGIN_CREDENTIALS") == true ->
                            "Email o contraseña incorrectos"
                        task.exception?.message?.contains("network error") == true ->
                            "Error de conexión. Verifique su internet"
                        task.exception?.message?.contains("too many attempts") == true ->
                            "Demasiados intentos. Espere unos minutos"
                        else -> "Error al iniciar sesión. Verifique sus credenciales"
                    }
                    showBeautifulNotification(errorMessage, NotificationType.ERROR)
                }
            }
    }

    private fun goToDashboard() {
        // Pequeño delay para que se vea el mensaje de bienvenida
        android.os.Handler().postDelayed({
            val intent = Intent(this, Dashboard::class.java)
            startActivity(intent)
            finish() // Cerrar login para no volver atrás
        }, 2000)
    }

    // Enum para tipos de notificación
    enum class NotificationType {
        SUCCESS, ERROR, WARNING, INFO, LOADING
    }

    // Función para mostrar notificaciones bonitas
    private fun showBeautifulNotification(message: String, type: NotificationType) {
        // Inflar el layout personalizado
        val inflater = layoutInflater
        val layout = inflater.inflate(
            R.layout.custom_notification,
            findViewById(R.id.custom_notification_container)
        )

        // Configurar los elementos de la notificación
        val notificationText = layout.findViewById<TextView>(R.id.notification_text)
        val notificationIcon = layout.findViewById<ImageView>(R.id.notification_icon)
        val notificationProgress = layout.findViewById<android.widget.ProgressBar>(R.id.notification_progress)

        notificationText.text = message

        // Configurar según el tipo
        when (type) {
            NotificationType.SUCCESS -> {
                notificationText.setTextColor(Color.parseColor("#4CAF50")) // Verde
                notificationIcon.setImageResource(R.drawable.success) // Tu icono PNG
                notificationIcon.setColorFilter(Color.parseColor("#4CAF50"))
                notificationProgress.visibility = View.GONE
                notificationIcon.visibility = View.VISIBLE
            }
            NotificationType.ERROR -> {
                notificationText.setTextColor(Color.parseColor("#F44336")) // Rojo
                notificationIcon.setImageResource(R.drawable.error) // Tu icono PNG
                notificationIcon.setColorFilter(Color.parseColor("#F44336"))
                notificationProgress.visibility = View.GONE
                notificationIcon.visibility = View.VISIBLE
            }
            NotificationType.WARNING -> {
                notificationText.setTextColor(Color.parseColor("#FF9800")) // Naranja
                notificationIcon.setImageResource(R.drawable.warning) // Tu icono PNG
                notificationIcon.setColorFilter(Color.parseColor("#FF9800"))
                notificationProgress.visibility = View.GONE
                notificationIcon.visibility = View.VISIBLE
            }
            NotificationType.INFO -> {
                notificationText.setTextColor(Color.parseColor("#2196F3")) // Azul
                notificationIcon.setImageResource(R.drawable.info) // Tu icono PNG
                notificationIcon.setColorFilter(Color.parseColor("#2196F3"))
                notificationProgress.visibility = View.GONE
                notificationIcon.visibility = View.VISIBLE
            }
            NotificationType.LOADING -> {
                notificationText.setTextColor(Color.parseColor("#D4AF37")) // Dorado
                notificationProgress.visibility = View.VISIBLE
                notificationIcon.visibility = View.GONE
                notificationProgress.indeterminateTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#D4AF37"))
            }
        }

        // Crear y mostrar el Toast personalizado
        val toast = Toast(this)
        toast.duration = when (type) {
            NotificationType.LOADING -> Toast.LENGTH_SHORT
            NotificationType.SUCCESS -> Toast.LENGTH_SHORT
            else -> Toast.LENGTH_LONG
        }
        toast.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL, 0, 100)
        toast.view = layout
        toast.show()
    }
}