package com.example.contactapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.contactapp.database.ContactDao
import com.example.contactapp.models.Contact
import com.example.contactapp.utils.SessionManager

class AddEditContactActivity : AppCompatActivity() {
    private val categories = listOf("Famille", "Travail", "École", "Ami", "Urgence", "Autre")
    private var contactId: Int = -1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_contact)
        val tvTitre = findViewById<TextView>(R.id.tvTitre)
        val etNom = findViewById<EditText>(R.id.etNom)
        val etTel = findViewById<EditText>(R.id.etTel)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etContexte = findViewById<EditText>(R.id.etContexte)
        val spCategorie = findViewById<AutoCompleteTextView>(R.id.spCategorie)
        val cbFavori = findViewById<CheckBox>(R.id.cbFavori)
        val btn = findViewById<Button>(R.id.btnSauvegarder)

        val adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, categories
        )
        spCategorie.setAdapter(adapter)

        val dao = ContactDao(this)
        val session = SessionManager(this)

        contactId = intent.getIntExtra("contact_id", -1)
        if (contactId != -1) {
            val c = dao.getById(contactId)
            if (c != null) {
                tvTitre.text = "Modifier le contact"
                etNom.setText(c.nom)
                etTel.setText(c.telephone)
                etEmail.setText(c.email)
                etContexte.setText(c.contexte)
                cbFavori.isChecked = c.favori
                spCategorie.setText(c.categorie, false)
                btn.text = "Mettre à jour"
            }
        }

        btn.setOnClickListener {
            val nom = etNom.text.toString().trim()
            val tel = etTel.text.toString().trim()

            if (nom.isEmpty() || tel.isEmpty()) {
                Toast.makeText(this, "Nom et téléphone sont obligatoires", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val categorieSelectionnee = spCategorie.text.toString()
            val contact = Contact(
                id = if (contactId == -1) 0 else contactId,
                userId = session.getUserId(),
                nom = nom,
                telephone = tel,
                email = etEmail.text.toString().trim(),
                categorie = if (categorieSelectionnee.isEmpty()) "Autre" else categorieSelectionnee,
                contexte = etContexte.text.toString().trim(),
                favori = cbFavori.isChecked
            )

            val ok = if (contactId == -1) dao.ajouter(contact) > 0
            else dao.modifier(contact) > 0

            if (ok) {
                Toast.makeText(this, "Contact enregistré avec succes", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_SHORT).show()
            }
        }
    }
}