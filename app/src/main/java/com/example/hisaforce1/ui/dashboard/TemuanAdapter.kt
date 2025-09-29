package com.example.hisaforce1.ui.dashboard

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.IntentSender.SendIntentException
import android.database.Cursor
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.BaseColumns
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.Observer
import androidx.paging.PagedList
import androidx.paging.PagedListAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.TemuanEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.databinding.ItemTemuanBinding
import com.example.hisaforce1.ui.catatan.CatatanEntity
import com.example.hisaforce1.ui.dashboard.DashboardActivity.Companion.context1
import com.example.hisaforce1.ui.dashboard.DashboardActivity.Companion.jawabanViewModel1
import com.example.hisaforce1.ui.dashboard.DashboardActivity.Companion.owner
import com.example.hisaforce1.ui.jawaban.JawabanActivity
import com.example.hisaforce1.utils.Converters
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.util.*


class TemuanAdapter(private val onClickListener: OnClickListener) :
    PagedListAdapter<TemuanEntity, TemuanAdapter.TemuanViewHolder>(DIFF_CALLBACK) {

    class OnClickListener(val clickListener: (TemuanEntity: TemuanEntity) -> Unit) {
        fun onClick(TemuanEntity: TemuanEntity) = clickListener(TemuanEntity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TemuanAdapter.TemuanViewHolder {
        val binding = ItemTemuanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TemuanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TemuanViewHolder, position: Int) {

        val TemuanEntity = getItem(position)
        if (TemuanEntity != null) {
            holder.bind(TemuanEntity, holder.itemView)
        }
    }

    inner class TemuanViewHolder(private val binding: ItemTemuanBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(temuan: TemuanEntity, itemView: View) {
            with(binding) {
                binding.tvGerai.text = "Gerai " + temuan.gerai
                binding.tvKet.text = temuan.keterangan
                binding.tvTanggal.text = "dibuat " + temuan.pengguna + " " + temuan.tanggal + " " + temuan.waktu
                binding.tvKomen.text = temuan.komentar.toString() + " Komentar"

                Glide.with(itemView.context).load(temuan.foto).into(binding.ivFoto)

                binding.tvSelesai.text = temuan.status
                when(temuan.status) {
                    "Belum Selesai" -> {
                        binding.tvSelesai.setTextColor(Color.parseColor("#9b0000"))
                    }
                    "Selesai" -> {
                        binding.tvSelesai.setTextColor(Color.parseColor("#197e08"))
                    }
                }

                itemView.setOnClickListener {
                    onClickListener.onClick(temuan)
                }

            }
        }
    }
    
    companion object {
        private val DIFF_CALLBACK: DiffUtil.ItemCallback<TemuanEntity> = object : DiffUtil.ItemCallback<TemuanEntity>() {
            override fun areItemsTheSame(oldNote: TemuanEntity, newNote: TemuanEntity): Boolean {
                return oldNote.id == newNote.id
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldNote: TemuanEntity, newNote: TemuanEntity): Boolean {
                return oldNote == newNote
            }
        }
    }

}
