package com.farmachelo.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val cartItems: MutableList<Medicine>,
    private val onRemoveItem: (Medicine) -> Unit,
    private val onTotalChanged: (Double) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.cartItemName)
        val priceTextView: TextView = itemView.findViewById(R.id.cartItemPrice)
        val removeButton: Button = itemView.findViewById(R.id.removeButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val medicine = cartItems[position]

        holder.nameTextView.text = medicine.name
        holder.priceTextView.text = "$${medicine.price}"

        holder.removeButton.setOnClickListener {
            onRemoveItem(medicine)
            cartItems.remove(medicine)
            notifyDataSetChanged() // Actualizar toda la lista
            onTotalChanged(cartItems.sumOf { it.price })
        }
    }

    override fun getItemCount() = cartItems.size
}