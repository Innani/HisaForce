package com.example.hisaforce1.ui.jawaban

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.paging.PagedListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.databinding.ItemJawabanBinding
import com.example.hisaforce1.ui.catatan.CatatanAdapter
import com.example.hisaforce1.ui.catatan.CatatanEntity
import com.example.hisaforce1.utils.Converters
import java.io.File

class JawabanAdapter() :
    PagedListAdapter<JawabanEntity, JawabanAdapter.JawabanViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JawabanAdapter.JawabanViewHolder {
        val binding = ItemJawabanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return JawabanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JawabanViewHolder, position: Int) {
        holder.bind(getItem(position) as JawabanEntity, holder.itemView)
    }

    inner class JawabanViewHolder(private val binding: ItemJawabanBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(jawaban: JawabanEntity, itemView: View) {
            with(binding) {
                binding.perintah.text = jawaban.perintah
                binding.waktu.text = jawaban.tanggal + " " +jawaban.jam
                binding.lokasi.text = jawaban.lat + ", " +jawaban.lon

                if (jawaban.status == "Terkirim") {
                    binding.cek.visibility = View.VISIBLE
                } else {
                    binding.cek.visibility = View.GONE
                }

                Glide.with(itemView.context).load("").into(binding.ivFoto)
                Glide.with(itemView.context).load("").into(binding.ivFoto1)
                try {
                    val catList: ArrayList<CatatanEntity> = Converters.fromString(jawaban.jawaban)
//                    var catatan = ""
//                    for (item in catList) {
//                        catatan += "tanggal = " + item.tanggal + ", catatan = " + item.catatan+ ", foto = " + item.foto + "\n"
//                    }
//                    binding.jawaban.text = catatan
                    binding.rvCatatan.visibility = View.VISIBLE
                    binding.jawaban.visibility = View.GONE

//                    Glide.with(itemView.context).load("").into(binding.ivFoto)

                    val adapter = CatatanAdapter(catList)
                    binding.rvCatatan.adapter = adapter

                } catch (e: Exception) {
                    binding.rvCatatan.visibility = View.GONE
                    binding.jawaban.visibility = View.VISIBLE

//                    Glide.with(itemView.context).load("").into(binding.ivFoto)

                    if (jawaban.tipe == "6") {
                        binding.jawaban.visibility = View.GONE
                        Glide.with(itemView.context).load(jawaban.jawaban).into(binding.ivFoto1)
                    } else {
                        binding.jawaban.text = jawaban.jawaban
                    }

                    if (jawaban.foto != "") {
                        Glide.with(itemView.context).load(jawaban.foto).into(binding.ivFoto)
                    }

                }
            }

        }
    }

    companion object {
        private val DIFF_CALLBACK: DiffUtil.ItemCallback<JawabanEntity> = object : DiffUtil.ItemCallback<JawabanEntity>() {
            override fun areItemsTheSame(oldNote: JawabanEntity, newNote: JawabanEntity): Boolean {
                return oldNote.id == newNote.id
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldNote: JawabanEntity, newNote: JawabanEntity): Boolean {
                return oldNote == newNote
            }
        }
    }

}
