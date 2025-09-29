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
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.CekinEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.databinding.ItemKunjunganBinding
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


class KunjunganAdapter(private val onClickListener: OnClickListener) :
    PagedListAdapter<CekinEntity, KunjunganAdapter.KunjunganViewHolder>(DIFF_CALLBACK) {

    class OnClickListener(val clickListener: (cekinEntity: CekinEntity) -> Unit) {
        fun onClick(cekinEntity: CekinEntity) = clickListener(cekinEntity)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KunjunganAdapter.KunjunganViewHolder {
        val binding = ItemKunjunganBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KunjunganViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KunjunganViewHolder, position: Int) {
//        holder.bind(getItem(position) as CekinEntity, holder.itemView)

        val cekinEntity = getItem(position)
        if (cekinEntity != null) {
            holder.itemView.setOnLongClickListener {
                onClickListener.onClick(cekinEntity)
                true
            }
            holder.bind(cekinEntity, holder.itemView)
        }
    }

    inner class KunjunganViewHolder(private val binding: ItemKunjunganBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(kunjungan: CekinEntity, itemView: View) {
            with(binding) {
                binding.tvTime.text = kunjungan.tanggal + " " + kunjungan.jam
                binding.tvName.text = "Gerai " + kunjungan.gerai
                binding.tvStatus.text = kunjungan.status

                when(kunjungan.status) {
                    "Belum dikirim" -> {
                        binding.tvStatus.setTextColor(Color.parseColor("#9b0000"))
                    }
                    "Sedang dikirim" -> {
                        binding.tvStatus.setTextColor(Color.parseColor("#FF9800"))
                    }
                    "Terkirim" -> {
                        binding.tvStatus.setTextColor(Color.parseColor("#197e08"))
                    }
                }

                itemView.setOnClickListener {
                    val intent = Intent(itemView.context, JawabanActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    intent.putExtra("cekin_id", kunjungan.id)
                    itemView.context.startActivity(intent)
                }

                val act = itemView.context as Activity

//                if (kunjungan.status != "Terkirim") {
//                    itemView.setOnLongClickListener {
//                        val dialogView = act.layoutInflater.inflate(R.layout.dialog_kirim, null)
//
//                        val btYa = dialogView.findViewById<Button>(R.id.bt_ya)
//                        val btBatal = dialogView.findViewById<Button>(R.id.bt_batal)
//
//                        val dialogLanjut = AlertDialog.Builder(itemView.context)
//                            .setView(dialogView)
//                            .create()
//                        dialogLanjut.show()
//
//                        btBatal.setOnClickListener {
//                            dialogLanjut.cancel()
//                        }
//
//                        btYa.setOnClickListener {
//                            dialogLanjut.cancel()
//
//                            jawabanViewModel1.getAllJawaban(kunjungan.id).observe(owner, noteObserver)
//
//                        }
//                        true
//                    }
//                }

//                if (kunjungan.status == "Terkirim") {
//                if (kunjungan.status == "Belum dikirim") {
//                    itemView.setOnLongClickListener {
//                        val dialogView = act.layoutInflater.inflate(R.layout.dialog_hapus, null)
//
//                        val btYa = dialogView.findViewById<Button>(R.id.bt_ya)
//                        val btBatal = dialogView.findViewById<Button>(R.id.bt_batal)
//
//                        val dialogLanjut = AlertDialog.Builder(itemView.context)
//                            .setView(dialogView)
//                            .create()
//                        dialogLanjut.show()
//
//                        btBatal.setOnClickListener {
//                            dialogLanjut.cancel()
//                        }
//
//                        btYa.setOnClickListener {
//                            dialogLanjut.cancel()
//
//                            jawabanViewModel1.getAllJawaban(kunjungan.id).observe(owner, noteObserver)
//
//                        }
//
//                        true
//                    }
//
//                }
            }
        }
    }

    private val DELETE_REQUEST_CODE: Int = 13
    private val noteObserver = androidx.lifecycle.Observer<PagedList<JawabanEntity>> { cekinList ->
        if (cekinList != null) {
            if (cekinList.size > 0) {
                cekinList.forEachIndexed { index, item ->
                    if (item.foto != "") {
                        val root = Environment.getExternalStorageDirectory().toString()
                        val fileFoto: File = File(item.foto)

                        val contentResolver: ContentResolver = context1.contentResolver

                        val uri: Uri? = getContentUriId(Uri.fromFile(fileFoto))
                        Log.d("foto uri", uri.toString())
                        try {
                            deleteAPI28(uri, context1)
                        } catch (e: Exception) {
                            Toast.makeText(context1, "Permission needed", Toast.LENGTH_SHORT).show()
                            try {
                                if (uri != null) {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                        deleteAPI30(uri)
                                    }
                                }
                                //                        notifyItemRemoved(position);
//                        Toast.makeText(context, "Image Deleted successfully", Toast.LENGTH_SHORT).show();
                            } catch (e1: SendIntentException) {
                                e1.printStackTrace()
                            }
                        }

//                        val isExists = fileFoto.exists()
//                        if (isExists) {
//                            fileFoto.delete()
//                        }

//                        try {
//                            contentResolver.delete(Uri.fromFile(fileFoto), null, null)
//                        } catch (e: Exception) {
//                            Log.d("delete file", e.toString())
//                        }

//                        if(fileFoto.exists()){
//                            fileFoto.getCanonicalFile().delete();
//                            if(fileFoto.exists()){
//                                context1.deleteFile(fileFoto.getName());
//                            }
//                        }
                    }
                    if (item.foto_cloud != "") {
                        val fileFoto = File(item.foto_cloud)
                        fileFoto.delete()
                    }
                }
            }
        }
    }

    fun deleteAPI28(uri: Uri?, context: Context): Int {
        val resolver: ContentResolver = context.getContentResolver()
        return resolver.delete(uri!!, null, null)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    @Throws(SendIntentException::class)
    private fun deleteAPI30(imageUri: Uri) {
        val contentResolver: ContentResolver = context1.getContentResolver()
        // API 30
        val uriList = ArrayList<Uri>()
        Collections.addAll(uriList, imageUri)
        val pendingIntent = MediaStore.createDeleteRequest(contentResolver, uriList)
        (context1 as Activity).startIntentSenderForResult(
            pendingIntent.intentSender,
            DELETE_REQUEST_CODE, null, 0,
            0, 0, null
        )
    }

    private fun getContentUriId(imageUri: Uri): Uri? {
        val projections = arrayOf(MediaStore.MediaColumns._ID)
        val cursor: Cursor? = context1.getContentResolver().query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            projections,
            MediaStore.MediaColumns.DATA + "=?", arrayOf(imageUri.path), null
        )
        var id: Long = 0
        if (cursor != null) {
            if (cursor.count > 0) {
                cursor.moveToFirst()
                id = cursor.getLong(cursor.getColumnIndexOrThrow(BaseColumns._ID))
            }
        }
        cursor?.close()
        return Uri.withAppendedPath(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            id.toInt().toString()
        )
    }

    companion object {
        private val DIFF_CALLBACK: DiffUtil.ItemCallback<CekinEntity> = object : DiffUtil.ItemCallback<CekinEntity>() {
            override fun areItemsTheSame(oldNote: CekinEntity, newNote: CekinEntity): Boolean {
                return oldNote.id == newNote.id
            }

            @SuppressLint("DiffUtilEquals")
            override fun areContentsTheSame(oldNote: CekinEntity, newNote: CekinEntity): Boolean {
                return oldNote == newNote
            }
        }
    }

}
