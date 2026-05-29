package com.example.contactapp.utils

import android.content.Context
import android.graphics.drawable.GradientDrawable
import com.example.contactapp.R

object AvatarHelper {

    private val couleurs = listOf(
        R.color.avatar_1, R.color.avatar_2, R.color.avatar_3, R.color.avatar_4,
        R.color.avatar_5, R.color.avatar_6, R.color.avatar_7, R.color.avatar_8
    )

    fun couleurPour(context: Context, nom: String): Int {
        val index = if (nom.isEmpty()) 0 else Math.abs(nom.hashCode()) % couleurs.size
        return context.getColor(couleurs[index])
    }

    fun creerAvatar(context: Context, nom: String): GradientDrawable {
        val drawable = GradientDrawable()
        drawable.shape = GradientDrawable.OVAL
        drawable.setColor(couleurPour(context, nom))
        return drawable
    }

    fun initiales(nom: String): String {
        val mots = nom.trim().split(" ").filter { it.isNotBlank() }
        return when {
            mots.isEmpty() -> "?"
            mots.size == 1 -> mots[0].take(1).uppercase()
            else -> (mots[0].take(1) + mots.last().take(1)).uppercase()
        }
    }
}