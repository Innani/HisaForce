package com.example.hisaforce1.ui.kategori

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagedListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hisaforce1.data.local.entity.KategoriEntity
import com.example.hisaforce1.databinding.ItemKategoriBinding
import com.example.hisaforce1.ui.task.TaskActivity

class KategoriAdapter(gerai: String, tgl: String, cekinId: Int, kategoriListId: String) :
    ListAdapter<KategoriEntity, KategoriAdapter.KategoriViewHolder>(DIFF_CALLBACK) {

    private var gerai: String = gerai
    private var kategoriListId: String = kategoriListId
    private var tgl: String = tgl
    private var cekinId: Int = cekinId

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KategoriAdapter.KategoriViewHolder {
        val binding = ItemKategoriBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KategoriViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KategoriViewHolder, position: Int) {
        holder.bind(getItem(position) as KategoriEntity, holder.itemView)
    }

    inner class KategoriViewHolder(private val binding: ItemKategoriBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(kategori: KategoriEntity, itemView: View) {
            with(binding) {
                binding.kategori.text = kategori.kategori

                if (kategori.isIsi) {
                    binding.cekKat.visibility = View.VISIBLE
                    binding.arrow.visibility = View.GONE
                    binding.layKat.isEnabled = false
                    binding.layKat.setBackgroundColor(Color.LTGRAY)
                } else {
                    binding.cekKat.visibility = View.GONE
                    binding.arrow.visibility = View.VISIBLE
                    binding.layKat.isEnabled = true
                    binding.layKat.setBackgroundColor(Color.WHITE)
                }
            }

            itemView.setOnClickListener {
                val intent = Intent(itemView.context, TaskActivity::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                intent.putExtra("kategori_id", kategori.id)
                intent.putExtra("kategori_nama", kategori.kategori)
                intent.putExtra("tanggal", tgl)
                intent.putExtra("nama", gerai)
                intent.putExtra("kategori", kategoriListId)
                intent.putExtra("cekin_id", cekinId)
                itemView.context.startActivity(intent)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK: DiffUtil.ItemCallback<KategoriEntity> = object : DiffUtil.ItemCallback<KategoriEntity>() {
            override fun areItemsTheSame(oldNote: KategoriEntity, newNote: KategoriEntity): Boolean {
                return oldNote.id == newNote.id
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldNote: KategoriEntity, newNote: KategoriEntity): Boolean {
                return oldNote == newNote
            }
        }
    }

}
