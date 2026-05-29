package com.example.contactapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.contactapp.R
import com.example.contactapp.database.ContactDao
import com.example.contactapp.utils.AvatarHelper
import androidx.core.net.toUri

class ContactDetailActivity : AppCompatActivity() {

    private var contactId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contact_detail)

        contactId = intent.getIntExtra("contact_id", -1)
        if (contactId == -1) { finish(); return }

        afficher()

        findViewById<Button>(R.id.btnModifier).setOnClickListener {
            val i = Intent(this, AddEditContactActivity::class.java)
            i.putExtra("contact_id", contactId)
            startActivity(i)
        }

        findViewById<Button>(R.id.btnSupprimer).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Supprimer ce contact ?")
                .setMessage("Cette action est définitive.")
                .setPositiveButton("Supprimer") { _, _ ->
                    ContactDao(this).supprimer(contactId)
                    Toast.makeText(this, "Contact supprimé", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("Annuler", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        afficher()
    }

    private fun afficher() {
        val c = ContactDao(this).getById(contactId) ?: run { finish(); return }

        val tvAvatar = findViewById<TextView>(R.id.tvAvatar)
        tvAvatar.text = AvatarHelper.initiales(c.nom)
        tvAvatar.background = AvatarHelper.creerAvatar(this, c.nom)

        findViewById<TextView>(R.id.tvNom).text = if (c.favori) "${c.nom} ⭐" else c.nom
        findViewById<TextView>(R.id.tvCategorie).text = c.categorie
        findViewById<TextView>(R.id.tvTel).text = c.telephone
        findViewById<TextView>(R.id.tvEmail).text = c.email.ifBlank { "—" }
        findViewById<TextView>(R.id.tvContexte).text =
            c.contexte.ifBlank { "Aucun contexte renseigné" }
        findViewById<TextView>(R.id.tvDate).text = c.dateCreation

        findViewById<LinearLayout>(R.id.btnAppeler).setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, "tel:${c.telephone}".toUri()))
        }

        findViewById<LinearLayout>(R.id.btnSms).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, "sms:${c.telephone}".toUri()))
        }

        val btnEmail = findViewById<LinearLayout>(R.id.btnEmail)
        if (c.email.isBlank()) {
            btnEmail.alpha = 0.4f
            btnEmail.setOnClickListener {
                Toast.makeText(this, "Aucun email enregistré", Toast.LENGTH_SHORT).show()
            }
        } else {
            btnEmail.alpha = 1f
            btnEmail.setOnClickListener {
                val i = Intent(Intent.ACTION_SENDTO, "mailto:${c.email}".toUri())
                startActivity(i)
            }
        }

        findViewById<LinearLayout>(R.id.btnPartager).setOnClickListener {
            val texte = buildString {
                append("Contact partagé depuis MyContacts+\n\n")
                append("${c.nom}\n")
                append(" ${c.telephone}\n")
                if (c.email.isNotBlank()) append("${c.email}\n")
                append("${c.categorie}\n")
                if (c.contexte.isNotBlank()) append("${c.contexte}\n")
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, texte)
            }
            startActivity(Intent.createChooser(intent, "Partager via"))
        }
    }
}