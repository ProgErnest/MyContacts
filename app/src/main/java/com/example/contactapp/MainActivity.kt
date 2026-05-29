package com.example.contactapp

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.contactapp.AddEditContactActivity
import com.example.contactapp.ContactDetailActivity
import com.example.contactapp.LoginActivity
import com.example.contactapp.R
import com.example.contactapp.adapters.ContactAdapter
import com.example.contactapp.database.ContactDao
import com.example.contactapp.models.Contact
import com.example.contactapp.utils.SessionManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private lateinit var session: SessionManager
    private lateinit var dao: ContactDao
    private lateinit var adapter: ContactAdapter
    private lateinit var llVide: LinearLayout
    private lateinit var etRecherche: EditText
    private lateinit var llFiltres: LinearLayout
    private lateinit var rv: RecyclerView

    private lateinit var tvStatTotal: TextView
    private lateinit var tvStatFavoris: TextView
    private lateinit var tvStatCat: TextView


    private var categorieActive = "Toutes"
    private val categories = listOf("Toutes", "Famille", "Travail", "École", "Ami", "Urgence", "Autre")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        session = SessionManager(this)
        dao = ContactDao(this)

        if (!session.estConnecte()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish(); return
        }

        val tvBonjour = findViewById<TextView>(R.id.tvBonjour)
        val btnLogout = findViewById<ImageButton>(R.id.btnLogout)
        val fab = findViewById<FloatingActionButton>(R.id.fabAjouter)
        rv = findViewById(R.id.rvContacts)
        llVide = findViewById(R.id.llVide)
        etRecherche = findViewById(R.id.etRecherche)
        llFiltres = findViewById(R.id.llFiltres)

        tvStatTotal = findViewById(R.id.tvStatTotal)
        tvStatFavoris = findViewById(R.id.tvStatFavoris)
        tvStatCat = findViewById(R.id.tvStatCat)

        tvBonjour.text = session.getUserNom()

        adapter = ContactAdapter(emptyList()) { contact ->
            val i = Intent(this, ContactDetailActivity::class.java)
            i.putExtra("contact_id", contact.id)
            startActivity(i)
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        configurerSwipe()

        construireFiltres()

        fab.setOnClickListener {
            startActivity(Intent(this, AddEditContactActivity::class.java))
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Déconnexion")
                .setMessage("Voulez-vous vraiment vous déconnecter ?")
                .setPositiveButton("Oui") { _, _ ->
                    session.deconnexion()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
                .setNegativeButton("Annuler", null)
                .show()
        }

        etRecherche.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { charger() }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        charger()
        mettreAJourStats()
    }

    private fun construireFiltres() {
        llFiltres.removeAllViews()
        categories.forEach { categorie ->
            val tv = LayoutInflater.from(this).inflate(R.layout.item_chip_categorie, llFiltres, false) as TextView
            tv.text = categorie

            tv.setBackgroundResource(R.drawable.selector_chip)

            if (categorie == categorieActive) {
                tv.isSelected = true
                tv.setTextColor(Color.WHITE)
            } else {
                tv.isSelected = false
                tv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            }

            tv.setOnClickListener {
                categorieActive = categorie
                construireFiltres()
                charger()
            }
            llFiltres.addView(tv)
        }
    }

    private fun charger() {
        val contacts = dao.listerAvecFiltre(
            session.getUserId(),
            etRecherche.text.toString(),
            categorieActive
        )
        adapter.updateData(contacts)
        llVide.visibility = if (contacts.isEmpty()) View.VISIBLE else View.GONE
    }

//    private fun majStats() {
//        try {
//            val userId = session.getUserId()
//            tvStatTotal.text = dao.compter(userId).toString()
//            tvStatFavoris.text = dao.compterFavoris(userId).toString()
//
//            val contacts = dao.lister(userId)
//            val nbCat = contacts.map { it.categorie }.toSet().size
//            tvStatCat.text = nbCat.toString()
//        } catch (e: Exception) {
//            e.printStackTrace() // Évite le crash si la DB a un souci
//        }
//    }
    private fun mettreAJourStats() {
        try {
            val userId = session.getUserId()
            val stats = dao.getStats(userId)

            tvStatTotal.text = stats.first.toString()
            tvStatFavoris.text = stats.second.toString()
            tvStatCat.text = stats.third.toString()
        } catch (e: Exception) {
            // Si ça crashe encore, on affiche l'erreur dans les logs pour savoir pourquoi
            android.util.Log.e("MainActivity", "Erreur stats: ${e.message}")
        }
    }

    private fun configurerSwipe() {
        val callback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(rv: RecyclerView, vh: RecyclerView.ViewHolder, target: RecyclerView.ViewHolder) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val position = vh.bindingAdapterPosition
                val contacts = dao.listerAvecFiltre(
                    session.getUserId(),
                    etRecherche.text.toString(),
                    categorieActive
                )
                val contactSupp = contacts[position]

                dao.supprimer(contactSupp.id)
                charger()
                mettreAJourStats()

                Snackbar.make(rv, "Contact supprimé", Snackbar.LENGTH_LONG)
                    .setAction("ANNULER") {
                        dao.ajouter(contactSupp)
                        charger()
                        mettreAJourStats()
                    }
                    .setActionTextColor(getColor(R.color.accent))
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(rv)
    }
}