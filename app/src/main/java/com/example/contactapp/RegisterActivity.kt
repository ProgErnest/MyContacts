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
import com.example.contactapp.database.UserDao
import com.example.contactapp.models.User

class RegisterActivity : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        val etNom = findViewById<EditText>(R.id.etNom)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPwd = findViewById<EditText>(R.id.etPassword)
        val etConfirm = findViewById<EditText>(R.id.etConfirm)
        val btn = findViewById<Button>(R.id.btnRegister)
        val tvGo = findViewById<TextView>(R.id.tvGoLogin)

        btn.setOnClickListener {
            val nom = etNom.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pwd = etPwd.text.toString()
            val confirm = etConfirm.text.toString()

            when {
                nom.isEmpty() || email.isEmpty() || pwd.isEmpty() ->
                    toast("Veuillez remplir tous les champs")
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    toast("Email invalide")
                pwd.length < 6 ->
                    toast("Le mot de passe doit faire au moins 6 caractères")
                pwd != confirm ->
                    toast("Les mots de passe ne correspondent pas")
                else -> {
                    val dao = UserDao(this)
                    val id = dao.inscrire(User(nomComplet = nom, email = email, motDePasse = pwd))
                    if (id > 0) {
                        toast("Inscription réussie !")
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        toast("Email déjà utilisé")
                    }
                }
            }
        }

        tvGo.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
