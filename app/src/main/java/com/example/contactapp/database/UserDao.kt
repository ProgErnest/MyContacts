package com.example.contactapp.database

import android.content.ContentValues
import android.content.Context
import com.example.contactapp.database.DatabaseHelper
import com.example.contactapp.models.User
import java.security.MessageDigest


class UserDao(context: Context) {

    private val dbHelper = DatabaseHelper(context)

    private fun hash(pwd: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(pwd.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun inscrire(user: User): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_USER_NOM, user.nomComplet)
            put(DatabaseHelper.COL_USER_EMAIL, user.email)
            put(DatabaseHelper.COL_USER_PWD, hash(user.motDePasse))
        }
        val id = db.insert(DatabaseHelper.TABLE_USERS, null, values)
        db.close()
        return id
    }

    fun connecter(email: String, motDePasse: String): User? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_USERS, null,
            "${DatabaseHelper.COL_USER_EMAIL}=? AND ${DatabaseHelper.COL_USER_PWD}=?",
            arrayOf(email, hash(motDePasse)),
            null, null, null
        )
        var user: User? = null
        if (cursor.moveToFirst()) {
            user = User(
                id = cursor.getInt(0),
                nomComplet = cursor.getString(1),
                email = cursor.getString(2),
                motDePasse = ""
            )
        }
        cursor.close()
        db.close()
        return user
    }
}