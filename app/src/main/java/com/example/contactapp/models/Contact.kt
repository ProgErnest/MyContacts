package com.example.contactapp.models

data class Contact(
    val id: Int = 0,
    val userId: Int,
    val nom: String,
    val telephone: String,
    val email: String = "",
    val categorie: String = "Autre",
    val contexte: String = "",
    val favori: Boolean = false,
    val dateCreation: String = ""
)
