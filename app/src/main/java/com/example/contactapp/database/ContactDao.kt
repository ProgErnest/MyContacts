package com.example.contactapp.database

import android.content.ContentValues
import android.content.Context
import com.example.contactapp.models.Contact
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ContactDao(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    fun ajouter(contact: Contact): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_C_USER_ID, contact.userId)
            put(DatabaseHelper.COL_C_NOM, contact.nom)
            put(DatabaseHelper.COL_C_TEL, contact.telephone)
            put(DatabaseHelper.COL_C_EMAIL, contact.email)
            put(DatabaseHelper.COL_C_CAT, contact.categorie)
            put(DatabaseHelper.COL_C_CTX, contact.contexte)
            put(DatabaseHelper.COL_C_FAV, if (contact.favori) 1 else 0)
            put(DatabaseHelper.COL_C_DATE,
                SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date()))
        }
        val id = db.insert(DatabaseHelper.TABLE_CONTACTS, null, values)
        db.close()
        return id
    }

    fun lister(userId: Int, recherche: String = ""): List<Contact> {
        val list = mutableListOf<Contact>()
        val db = dbHelper.readableDatabase

        val (where, args) = if (recherche.isBlank()) {
            "${DatabaseHelper.COL_C_USER_ID}=?" to arrayOf(userId.toString())
        } else {
            "${DatabaseHelper.COL_C_USER_ID}=? AND (${DatabaseHelper.COL_C_NOM} LIKE ? OR ${DatabaseHelper.COL_C_TEL} LIKE ?)" to
                    arrayOf(userId.toString(), "%$recherche%", "%$recherche%")
        }

        val cursor = db.query(
            DatabaseHelper.TABLE_CONTACTS, null, where, args,
            null, null, "${DatabaseHelper.COL_C_FAV} DESC, ${DatabaseHelper.COL_C_NOM} ASC"
        )

        while (cursor.moveToNext()) {
            list.add(cursorToContact(cursor))
        }
        cursor.close()
        db.close()
        return list
    }

    fun getById(id: Int): Contact? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_CONTACTS, null,
            "${DatabaseHelper.COL_C_ID}=?", arrayOf(id.toString()),
            null, null, null
        )
        var contact: Contact? = null
        if (cursor.moveToFirst()) contact = cursorToContact(cursor)
        cursor.close()
        db.close()
        return contact
    }

    // Modifier un contact
    fun modifier(contact: Contact): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_C_NOM, contact.nom)
            put(DatabaseHelper.COL_C_TEL, contact.telephone)
            put(DatabaseHelper.COL_C_EMAIL, contact.email)
            put(DatabaseHelper.COL_C_CAT, contact.categorie)
            put(DatabaseHelper.COL_C_CTX, contact.contexte)
            put(DatabaseHelper.COL_C_FAV, if (contact.favori) 1 else 0)
        }
        val rows = db.update(
            DatabaseHelper.TABLE_CONTACTS, values,
            "${DatabaseHelper.COL_C_ID}=?", arrayOf(contact.id.toString())
        )
        db.close()
        return rows
    }

    fun supprimer(id: Int): Int {
        val db = dbHelper.writableDatabase
        val rows = db.delete(
            DatabaseHelper.TABLE_CONTACTS,
            "${DatabaseHelper.COL_C_ID}=?", arrayOf(id.toString())
        )
        db.close()
        return rows
    }

    fun basculerFavori(id: Int, favori: Boolean) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_C_FAV, if (favori) 1 else 0)
        }
        db.update(
            DatabaseHelper.TABLE_CONTACTS, values,
            "${DatabaseHelper.COL_C_ID}=?", arrayOf(id.toString())
        )
        db.close()
    }

    private fun cursorToContact(c: android.database.Cursor): Contact {
        return Contact(
            id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_ID)),
            userId = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_USER_ID)),
            nom = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_NOM)),
            telephone = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_TEL)),
            email = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_EMAIL)) ?: "",
            categorie = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_CAT)) ?: "Autre",
            contexte = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_CTX)) ?: "",
            favori = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_FAV)) == 1,
            dateCreation = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_C_DATE)) ?: ""
        )
    }
    fun listerAvecFiltre(userId: Int, recherche: String = "", categorie: String = "Toutes"): List<Contact> {
        val all = lister(userId, recherche)
        return if (categorie == "Toutes") all else all.filter { it.categorie == categorie }
    }

    fun getStats(userId: Int): Triple<Int, Int, Int> {
        val db = dbHelper.readableDatabase
        var total = 0
        var favoris = 0
        var categories = 0

        try {
            // 1. Compter total (Utilisation des constantes pour éviter les erreurs de nom)
            val cTotal = db.rawQuery(
                "SELECT COUNT(*) FROM ${DatabaseHelper.TABLE_CONTACTS} WHERE ${DatabaseHelper.COL_C_USER_ID} = ?",
                arrayOf(userId.toString())
            )
            if (cTotal.moveToFirst()) total = cTotal.getInt(0)
            cTotal.close()

            // 2. Compter favoris
            val cFav = db.rawQuery(
                "SELECT COUNT(*) FROM ${DatabaseHelper.TABLE_CONTACTS} WHERE ${DatabaseHelper.COL_C_USER_ID} = ? AND ${DatabaseHelper.COL_C_FAV} = 1",
                arrayOf(userId.toString())
            )
            if (cFav.moveToFirst()) favoris = cFav.getInt(0)
            cFav.close()

            val cCat = db.rawQuery(
                "SELECT COUNT(DISTINCT ${DatabaseHelper.COL_C_CAT}) FROM ${DatabaseHelper.TABLE_CONTACTS} WHERE ${DatabaseHelper.COL_C_USER_ID} = ?",
                arrayOf(userId.toString())
            )
            if (cCat.moveToFirst()) categories = cCat.getInt(0)
            cCat.close()

        } catch (e: Exception) {
            android.util.Log.e("ContactDao", "Erreur SQL Stats: ${e.message}")
        }

        return Triple(total, favoris, categories)
    }


}