package com.example.hisaforce1.ui.catatan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hisaforce1.R

class CatatanAdapter (private val dataSet: ArrayList<CatatanEntity>) :
    RecyclerView.Adapter<CatatanAdapter.ViewHolder>() {

    /**
     * Provide a reference to the type of views that you are using
     * (custom ViewHolder).
     */
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//        val textView: TextView
        private val tanggal: TextView = itemView.findViewById(R.id.tanggal)
        private val catatan: TextView = itemView.findViewById(R.id.catatan)
        private val ivFoto: ImageView = itemView.findViewById(R.id.iv_foto)
        private val ivFoto1: ImageView = itemView.findViewById(R.id.iv_foto1)
        private var cat: CatatanEntity? = null

        init {
            // Define click listener for the ViewHolder's View.
//            textView = view.findViewById(R.id.textView)
        }

        fun bind(catatanEntity: CatatanEntity) {
            cat = catatanEntity

            tanggal.text = cat!!.tanggal

            if (cat!!.catatan.contains("/storage/emulated/0/Android/data/com.example.hisaforce1/files/Pictures/")) {
                Glide.with(itemView.context).load(cat!!.catatan).into(ivFoto1)
            } else {
                Glide.with(itemView.context).load("").into(ivFoto1)
                catatan.text = cat!!.catatan
            }

            if (cat!!.foto != "") {
                Glide.with(itemView.context).load(cat!!.foto).into(ivFoto)
            }

        }
    }

    // Create new views (invoked by the layout manager)
    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        // Create a new view, which defines the UI of the list item
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.item_catatan, viewGroup, false)

        return ViewHolder(view)
    }

    // Replace the contents of a view (invoked by the layout manager)
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {

        // Get element from your dataset at this position and replace the
        // contents of the view with that element
//        viewHolder.textView.text = dataSet[position]

        val cat = getItem(position)
        viewHolder.bind(cat)

    }

    private fun getItem(position: Int): CatatanEntity {
        return dataSet.get(position)
    }

    // Return the size of your dataset (invoked by the layout manager)
    override fun getItemCount() = dataSet.size

}