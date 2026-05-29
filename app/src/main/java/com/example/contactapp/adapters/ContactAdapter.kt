package com.example.contactapp.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.contactapp.R
import com.example.contactapp.models.Contact
import com.example.contactapp.utils.AvatarHelper

class ContactAdapter(
    private var contacts: List<Contact>,
    private val onClick: (Contact) -> Unit
) : RecyclerView.Adapter<ContactAdapter.ContactVH>() {

    inner class ContactVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvInitiale: TextView = view.findViewById(R.id.tvInitiale)
        val tvNom: TextView = view.findViewById(R.id.tvNom)
        val tvTel: TextView = view.findViewById(R.id.tvTel)
        val tvCategorie: TextView = view.findViewById(R.id.tvCategorie)
        val tvFavori: TextView = view.findViewById(R.id.tvFavori)
        val btnAppel: ImageButton = view.findViewById(R.id.btnAppelRapide)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contact, parent, false)
        return ContactVH(view)
    }

    override fun onBindViewHolder(holder: ContactVH, position: Int) {
        val c = contacts[position]
        val ctx = holder.itemView.context

        holder.tvNom.text = c.nom
        holder.tvTel.text = c.telephone
        holder.tvCategorie.text = c.categorie
        holder.tvInitiale.text = AvatarHelper.initiales(c.nom)
        holder.tvInitiale.background = AvatarHelper.creerAvatar(ctx, c.nom)
        holder.tvFavori.visibility = if (c.favori) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener { onClick(c) }

        holder.btnAppel.setOnClickListener {
            ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${c.telephone}")))
        }
    }

    override fun getItemCount() = contacts.size

    fun updateData(nouveaux: List<Contact>) {
        contacts = nouveaux
        notifyDataSetChanged()
    }
}