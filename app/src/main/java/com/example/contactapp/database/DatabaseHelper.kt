package com.example.contactapp.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context):
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION){
    companion object {
        const val DATABASE_NAME = "contactapp.db"
        const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val COL_USER_ID = "id"
        const val COL_USER_NOM = "nom_complet"
        const val COL_USER_EMAIL = "email"
        const val COL_USER_PWD = "mot_de_passe"

        const val TABLE_CONTACTS = "contacts"
        const val COL_C_ID = "id"
        const val COL_C_USER_ID = "user_id"
        const val COL_C_NOM = "nom"
        const val COL_C_TEL = "telephone"
        const val COL_C_EMAIL = "email"
        const val COL_C_CAT = "categorie"
        const val COL_C_CTX = "contexte"
        const val COL_C_FAV = "favori"
        const val COL_C_DATE = "date_creation"
    }
    override fun onCreate(db: SQLiteDatabase) {
        val createUsers = """
            CREATE TABLE $TABLE_USERS (
                $COL_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_USER_NOM TEXT NOT NULL,
                $COL_USER_EMAIL TEXT UNIQUE NOT NULL,
                $COL_USER_PWD TEXT NOT NULL
            )
        """.trimIndent()

        val createContacts = """
            CREATE TABLE $TABLE_CONTACTS (
                $COL_C_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_C_USER_ID INTEGER NOT NULL,
                $COL_C_NOM TEXT NOT NULL,
                $COL_C_TEL TEXT NOT NULL,
                $COL_C_EMAIL TEXT,
                $COL_C_CAT TEXT,
                $COL_C_CTX TEXT,
                $COL_C_FAV INTEGER DEFAULT 0,
                $COL_C_DATE TEXT,
                FOREIGN KEY($COL_C_USER_ID) REFERENCES $TABLE_USERS($COL_USER_ID)
            )
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createContacts)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CONTACTS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

}
