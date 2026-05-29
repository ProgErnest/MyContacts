package com.example.contactapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.contactapp.MainActivity
import com.example.contactapp.database.UserDao
import com.example.contactapp.utils.SessionManager

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val session = SessionManager(this)
        if (session.estConnecte()) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }
        setContentView(R.layout.activity_login)

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPwd = findViewById<EditText>(R.id.etPassword)
        val btn = findViewById<Button>(R.id.btnLogin)
        val tvGo = findViewById<TextView>(R.id.tvGoRegister)

        btn.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pwd = etPwd.text.toString()

            if (email.isEmpty() || pwd.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val user = UserDao(this).connecter(email, pwd)
            if (user != null) {
                session.sauvegarderSession(user.id, user.nomComplet)
                Toast.makeText(this, "Bienvenue ${user.nomComplet}", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show()
            }
        }

        tvGo.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}