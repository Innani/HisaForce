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
import com.example.hisaforce1.data.local.entity.KomentarEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.databinding.ItemKomentarBinding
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


class KomentarAdapter(private val onClickListener: OnClickListener) :
    PagedListAdapter<KomentarEntity, KomentarAdapter.KomentarViewHolder>(DIFF_CALLBACK) {

    class OnClickListener(val clickListener: (KomentarEntity: KomentarEntity) -> Unit) {
        fun onClick(KomentarEntity: KomentarEntity) = clickListener(KomentarEntity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KomentarAdapter.KomentarViewHolder {
        val binding = ItemKomentarBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KomentarViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KomentarViewHolder, position: Int) {

        val KomentarEntity = getItem(position)
        if (KomentarEntity != null) {
            holder.bind(KomentarEntity, holder.itemView)
        }
    }

    inner class KomentarViewHolder(private val binding: ItemKomentarBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(komentar: KomentarEntity, itemView: View) {
            with(binding) {
                binding.tvUser.text = komentar.pengguna
                binding.tvKet.text = komentar.keterangan
                binding.tvTanggal.text = komentar.tanggal + " " + komentar.waktu

                if (komentar.foto != "") {
                    Glide.with(itemView.context)
                        .load(komentar.foto)
                        .placeholder(R.drawable.ic_baseline_image_100)
                        .into(binding.ivFoto)
                }

                binding.ivFoto.setOnClickListener {
                    onClickListener.onClick(komentar)
                }

            }
        }
    }
    
    companion object {
        private val DIFF_CALLBACK: DiffUtil.ItemCallback<KomentarEntity> = object : DiffUtil.ItemCallback<KomentarEntity>() {
            override fun areItemsTheSame(oldNote: KomentarEntity, newNote: KomentarEntity): Boolean {
                return oldNote.id == newNote.id
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldNote: KomentarEntity, newNote: KomentarEntity): Boolean {
                return oldNote == newNote
            }
        }
    }

}
