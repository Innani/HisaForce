package com.example.hisaforce1.ui.dashboard

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.TemuanEntity
import com.example.hisaforce1.data.local.entity.TemuanLokalEntity
import com.example.hisaforce1.data.remote.ApiNetworkReal
import com.example.hisaforce1.data.remote.request.TaskUploadPhone
import com.example.hisaforce1.data.remote.request.TemuanTambahData
import com.example.hisaforce1.data.remote.request.TemuanTambahPhone
import com.example.hisaforce1.data.remote.request.TemuanTambahRequest
import com.example.hisaforce1.data.remote.response.AbsensiUploadResponse
import com.example.hisaforce1.data.remote.response.SessionResponse
import com.example.hisaforce1.data.remote.response.TaskUploadResponse
import com.example.hisaforce1.data.remote.response.TemuanTambahResponse
import com.example.hisaforce1.databinding.ActivityTambahTemuanBinding
import com.example.hisaforce1.ui.catatan.CatatanEntity
import com.example.hisaforce1.ui.login.LoginActivity
import com.example.hisaforce1.utils.Converters
import com.example.hisaforce1.viewmodel.ViewModelFactory
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.default
import id.zelory.compressor.constraint.destination
import id.zelory.compressor.constraint.quality
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class TambahTemuanActivity: AppCompatActivity() {

    private lateinit var binding: ActivityTambahTemuanBinding
    private lateinit var tambahTemuanViewModel: TambahTemuanViewModel
    private lateinit var temuanViewModel: TemuanViewModel
    private lateinit var temuanLokalViewModel: TemuanLokalViewModel

    private var gerai: String = ""
    private var qrCode: String = ""

    val REQUEST_IMAGE_CAPTURE = 1
    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(viewModelJob + Dispatchers.Main)

    private lateinit var signInDialog: AlertDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahTemuanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initActionBar()
        initViewModel()
        initCamera()
        initBtKirim()

    }

    fun dateToString(date: Date): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        return dateFormat.format(date)
    }

    fun timeToString(date: Date): String {
        val dateFormat = SimpleDateFormat("HH:mm:ss")
        return dateFormat.format(date)
    }

    private fun initBtKirim() {

        signInDialog = AlertDialog.Builder(this)
            .setView(R.layout.my_progress_upload_foto)
            .setCancelable(false)
            .create()

        binding.btKirim.setOnClickListener {
            var isValidate = true

//            if (tambahTemuanViewModel.currentPhotoPath.value!!.equals("")) {
//                isValidate = false
//            }
            if (binding.inputsingle.text.toString().equals("")) {
                isValidate = false
            }
            if (!isValidate) {
                Toast.makeText(this, "Mohon lengkapi form", Toast.LENGTH_SHORT).show()
            } else {
                signInDialog.show()
                kirimData()
            }
        }

    }

    private fun kirimData() {

            val keterangan = binding.inputsingle.text.toString()
            val foto = tambahTemuanViewModel.currentPhotoPath.value.toString()
            val c = Calendar.getInstance()
            val tanggal = dateToString(c.time)
            val jam = timeToString(c.time)

//                onBackPressed()

            val cal = Calendar.getInstance().time
            val tgl = Converters.dateToString(cal)

            val sharedPref = getSharedPreferences(
                getString(R.string.preference_login), Context.MODE_PRIVATE
            )
            val token = sharedPref.getString("token", "")

            if (token != null) {
                ApiNetworkReal.service.postSession(
                    token
                ).enqueue(object : Callback<SessionResponse> {
                    override fun onResponse(
                        call: Call<SessionResponse>,
                        response: Response<SessionResponse>
                    ) {
                        if (response.body()!!.status == "ERROR") {
                            with(sharedPref.edit()) {
                                putBoolean("status", false)
                                putString("token", "")
                                putBoolean("cat_done", false)
                                commit()
                            }
                            val intent =
                                Intent(this@TambahTemuanActivity, LoginActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            finish()
                        } else {
                            if (foto != "") {

                                val photoFile = File(foto)
                                val type = "image/*"

                                viewModelScope.launch {
                                    val compressedImageFile =
                                        Compressor.compress(this@TambahTemuanActivity, photoFile) {
                                            quality(80)
                                        }
//                    val size = compressedImageFile.length() / 1024
                                    val requestFile: RequestBody = RequestBody.create(
                                        MediaType.parse(type),
                                        compressedImageFile
                                    )
                                    val fileFoto = MultipartBody.Part.createFormData(
                                        "foto",
                                        foto,
                                        requestFile
                                    )

                                    ApiNetworkReal.service.uploadAbsensiAsync(
                                        tgl,
                                        "hisaforce",
                                        fileFoto
                                    ).enqueue(object : Callback<AbsensiUploadResponse> {
                                        override fun onResponse(
                                            call: Call<AbsensiUploadResponse>,
                                            response: Response<AbsensiUploadResponse>
                                        ) {
                                            val fid = response.body()!!.fid
                                            signInDialog.cancel()

                                            if (fid != "") {
                                                Log.d("fotoupload", "ok")
                                                Log.d("cloudcoba", fid)

                                                val deviceId = Settings.Secure.getString(
                                                    getContentResolver(),
                                                    Settings.Secure.ANDROID_ID
                                                )
                                                val deviceModel = android.os.Build.MODEL
                                                val deviceUser = android.os.Build.USER
                                                val deviceProduct = android.os.Build.PRODUCT
                                                val deviceHardware = android.os.Build.HARDWARE
                                                val deviceBrand = android.os.Build.BRAND
                                                val deviceRelease = android.os.Build.VERSION.RELEASE
                                                val deviceSdk = "" + android.os.Build.VERSION.SDK_INT

                                                val temuanTambahPhone = TemuanTambahPhone()

                                                temuanTambahPhone.device_id = deviceId
                                                temuanTambahPhone.device_model = deviceModel
                                                temuanTambahPhone.device_user = deviceUser
                                                temuanTambahPhone.device_product = deviceProduct
                                                temuanTambahPhone.device_hardware = deviceHardware
                                                temuanTambahPhone.device_brand = deviceBrand
                                                temuanTambahPhone.device_release = deviceRelease
                                                temuanTambahPhone.device_sdk = deviceSdk

                                                val temuanTambahRequest = TemuanTambahRequest(
                                                    data = TemuanTambahData(
                                                        gerai = gerai,
                                                        qrcode = qrCode,
                                                        keterangan = keterangan,
                                                        foto = fid,
                                                        tanggal = tanggal,
                                                        jam = jam,
                                                        phone = temuanTambahPhone
                                                    )
                                                )

                                                if (token != null) {
                                                    ApiNetworkReal.service.postTemuanTambah(
                                                        token,
                                                        temuanTambahRequest
                                                    ).enqueue(object :
                                                        Callback<TemuanTambahResponse> {
                                                        override fun onResponse(
                                                            call: Call<TemuanTambahResponse>,
                                                            response: Response<TemuanTambahResponse>
                                                        ) {
                                                            response.body().let {
                                                                if (it != null) {
                                                                    signInDialog.cancel()

                                                                    if (it.status == "SUKSES") {
                                                                        initDialogSukses(
                                                                            it.message[0].title,
                                                                            it.message[0].description
                                                                        )

                                                                        val temuan = TemuanLokalEntity(
                                                                            gerai = gerai,
                                                                            qrcode = qrCode,
                                                                            keterangan = keterangan,
                                                                            foto = foto,
                                                                            tanggal = tanggal,
                                                                            waktu = jam,
                                                                            status = "Terkirim"
                                                                        )
                                                                        temuanLokalViewModel.insert(temuan)
                                                                    } else {
                                                                        initDialogGagal(
                                                                            it.message[0].title,
                                                                            it.message[0].description
                                                                        )

                                                                        val temuan = TemuanLokalEntity(
                                                                            gerai = gerai,
                                                                            qrcode = qrCode,
                                                                            keterangan = keterangan,
                                                                            foto = foto,
                                                                            tanggal = tanggal,
                                                                            waktu = jam,
                                                                            status = "Gagal kirim"
                                                                        )
                                                                        temuanLokalViewModel.insert(temuan)

                                                                        signInDialog.cancel()
                                                                        binding.btKirim.isEnabled = true
                                                                    }

                                                                }
                                                            }
                                                        }

                                                        override fun onFailure(
                                                            call: Call<TemuanTambahResponse>,
                                                            t: Throwable
                                                        ) {
                                                            signInDialog.cancel()
                                                            binding.btKirim.isEnabled = true

                                                            val temuan = TemuanLokalEntity(
                                                                gerai = gerai,
                                                                qrcode = qrCode,
                                                                keterangan = keterangan,
                                                                foto = foto,
                                                                tanggal = tanggal,
                                                                waktu = jam,
                                                                status = "Gagal kirim"
                                                            )
                                                            temuanLokalViewModel.insert(temuan)

                                                            initDialogGagal("Informasi", t.message.toString())

                                                        }

                                                    })
                                                }

                                            } else {
                                                Log.d("fotoupload", "Upload  foto gagal")
                                                Toast.makeText(
                                                    this@TambahTemuanActivity,
                                                    "Upload  foto gagal",
                                                    Toast.LENGTH_SHORT
                                                ).show()

                                                signInDialog.cancel()
                                                binding.btKirim.isEnabled = true

                                                val temuan = TemuanLokalEntity(
                                                    gerai = gerai,
                                                    qrcode = qrCode,
                                                    keterangan = keterangan,
                                                    foto = foto,
                                                    tanggal = tanggal,
                                                    waktu = jam,
                                                    status = "Gagal upload"
                                                )
                                                temuanLokalViewModel.insert(temuan)

                                                initDialogGagal("Informasi", "Upload foto gagal")
                                            }
                                        }

                                        override fun onFailure(
                                            call: Call<AbsensiUploadResponse>,
                                            error: Throwable
                                        ) {
                                            Log.d("fotoupload", error.toString() + error!!.message.toString())
                                            Toast.makeText(
                                                this@TambahTemuanActivity,
                                                error.toString(),
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            val temuan = TemuanLokalEntity(
                                                gerai = gerai,
                                                qrcode = qrCode,
                                                keterangan = keterangan,
                                                foto = foto,
                                                tanggal = tanggal,
                                                waktu = jam,
                                                status = "Gagal upload"
                                            )
                                            temuanLokalViewModel.insert(temuan)

                                            signInDialog.cancel()
                                            binding.btKirim.isEnabled = true

                                            initDialogGagal("Informasi", "Upload foto gagal")
                                        }
                                    })
                                }
                            } else {
                                val deviceId = Settings.Secure.getString(
                                    getContentResolver(),
                                    Settings.Secure.ANDROID_ID
                                )
                                val deviceModel = android.os.Build.MODEL
                                val deviceUser = android.os.Build.USER
                                val deviceProduct = android.os.Build.PRODUCT
                                val deviceHardware = android.os.Build.HARDWARE
                                val deviceBrand = android.os.Build.BRAND
                                val deviceRelease = android.os.Build.VERSION.RELEASE
                                val deviceSdk = "" + android.os.Build.VERSION.SDK_INT

                                val temuanTambahPhone = TemuanTambahPhone()

                                temuanTambahPhone.device_id = deviceId
                                temuanTambahPhone.device_model = deviceModel
                                temuanTambahPhone.device_user = deviceUser
                                temuanTambahPhone.device_product = deviceProduct
                                temuanTambahPhone.device_hardware = deviceHardware
                                temuanTambahPhone.device_brand = deviceBrand
                                temuanTambahPhone.device_release = deviceRelease
                                temuanTambahPhone.device_sdk = deviceSdk

                                val temuanTambahRequest = TemuanTambahRequest(
                                    data = TemuanTambahData(
                                        gerai = gerai,
                                        qrcode = qrCode,
                                        keterangan = keterangan,
                                        foto = "",
                                        tanggal = tanggal,
                                        jam = jam,
                                        phone = temuanTambahPhone
                                    )
                                )

                                if (token != null) {
                                    ApiNetworkReal.service.postTemuanTambah(
                                        token,
                                        temuanTambahRequest
                                    ).enqueue(object :
                                        Callback<TemuanTambahResponse> {
                                        override fun onResponse(
                                            call: Call<TemuanTambahResponse>,
                                            response: Response<TemuanTambahResponse>
                                        ) {
                                            response.body().let {
                                                if (it != null) {
                                                    signInDialog.cancel()

                                                    if (it.status == "SUKSES") {
                                                        initDialogSukses(
                                                            it.message[0].title,
                                                            it.message[0].description
                                                        )

                                                        val temuan = TemuanLokalEntity(
                                                            gerai = gerai,
                                                            qrcode = qrCode,
                                                            keterangan = keterangan,
                                                            foto = foto,
                                                            tanggal = tanggal,
                                                            waktu = jam,
                                                            status = "Terkirim"
                                                        )
                                                        temuanLokalViewModel.insert(temuan)
                                                    } else {
                                                        initDialogGagal(
                                                            it.message[0].title,
                                                            it.message[0].description
                                                        )
                                                        signInDialog.cancel()
                                                        binding.btKirim.isEnabled = true

                                                        val temuan = TemuanLokalEntity(
                                                            gerai = gerai,
                                                            qrcode = qrCode,
                                                            keterangan = keterangan,
                                                            foto = foto,
                                                            tanggal = tanggal,
                                                            waktu = jam,
                                                            status = "Gagal kirim"
                                                        )
                                                        temuanLokalViewModel.insert(temuan)
                                                    }

                                                }
                                            }
                                        }

                                        override fun onFailure(
                                            call: Call<TemuanTambahResponse>,
                                            t: Throwable
                                        ) {
                                            signInDialog.cancel()
                                            binding.btKirim.isEnabled = true

                                            initDialogGagal("Informasi", t.message.toString())

                                            val temuan = TemuanLokalEntity(
                                                gerai = gerai,
                                                qrcode = qrCode,
                                                keterangan = keterangan,
                                                foto = foto,
                                                tanggal = tanggal,
                                                waktu = jam,
                                                status = "Gagal kirim"
                                            )
                                            temuanLokalViewModel.insert(temuan)

                                        }

                                    })
                                }
                            }
                        }
                    }

                    override fun onFailure(call: Call<SessionResponse>, t: Throwable) {
                        if (t.message.toString().contains("unexpected end of stream")) {
                            kirimData()
                        } else {
                            signInDialog.cancel()
                            binding.btKirim.isEnabled = true

                            initDialogGagal("Informasi", t.message.toString())
                        }
                    }
                })
            }
    }

    private fun initDialogSukses(info: String, desc: String) {
        val dialogView =
            layoutInflater.inflate(R.layout.dialog_sukses, null)

        val btLanjut = dialogView.findViewById<Button>(R.id.bt_lanjutkan)
        val labelLanjutkan =
            dialogView.findViewById<TextView>(R.id.label_lanjutkan)
        val labelDesc =
            dialogView.findViewById<TextView>(R.id.label_desc)

        labelLanjutkan.text = info
        labelDesc.text = desc

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
//            onBackPressed()
            val intent = Intent(this, DashboardActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.putExtra("tab", "temuan")
            startActivity(intent)
        }
    }

    private fun initDialogGagal(info: String, desc: String) {
        val dialogView =
            layoutInflater.inflate(R.layout.dialog_gagal, null)

        val btLanjut = dialogView.findViewById<Button>(R.id.bt_lanjutkan)
        val labelLanjutkan =
            dialogView.findViewById<TextView>(R.id.label_lanjutkan)
        val labelDesc =
            dialogView.findViewById<TextView>(R.id.label_desc)

        labelLanjutkan.text = info
        labelDesc.text = desc

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()

            val intent = Intent(this, DashboardActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            intent.putExtra("tab", "temuan")
            startActivity(intent)
        }
    }

    private fun initViewModel() {
        tambahTemuanViewModel = obtainViewModelTambahTemuan(this)
        temuanViewModel = obtainViewModelTemuan(this)
        temuanLokalViewModel = obtainViewModelTemuanLokal(this)

    }

    private fun obtainViewModelTemuan(activity: FragmentActivity): TemuanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TemuanViewModel::class.java]
    }

    private fun obtainViewModelTemuanLokal(activity: FragmentActivity): TemuanLokalViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TemuanLokalViewModel::class.java]
    }

    private fun obtainViewModelTambahTemuan(activity: FragmentActivity): TambahTemuanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TambahTemuanViewModel::class.java]
    }

    private fun initActionBar() {
        supportActionBar?.title = "Tambah Temuan"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        gerai = intent.getStringExtra("gerai").toString()
        binding.gerai.setText(gerai)
        qrCode = intent.getStringExtra("qrCode").toString()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun initCamera() {
        if (tambahTemuanViewModel.currentPhotoPath.value == null) {
            tambahTemuanViewModel.setCurrentPhotoPath("")
        }

        binding.ibFoto1.setOnClickListener {
            dispatchTakePictureIntent()
        }
    }

    private fun dispatchTakePictureIntent() {
        Intent(MediaStore.ACTION_IMAGE_CAPTURE).also { takePictureIntent ->
            // Ensure that there's a camera activity to handle the intent
            takePictureIntent.resolveActivity(packageManager)?.also {
                // Create the File where the photo should go
                val photoFile: File? = try {
                    createImageFile()
                } catch (ex: IOException) {
                    // Error occurred while creating the File
                    null
                }
                // Continue only if the File was successfully created
                photoFile?.also {

                    val photoURI: Uri = FileProvider.getUriForFile(
                        this,
                        "com.example.hisaforce1.fileprovider",
                        it
                    )

                    takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                    startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE)
                }
            }
        }
    }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        // Create an image file name
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val storageDir: File = getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
        return File.createTempFile(
            "JPEG_${timeStamp}_", /* prefix */
            ".jpg", /* suffix */
            storageDir /* directory */
        ).apply {
            // Save a file: path for use with ACTION_VIEW intents
//            currentPhotoPath = absolutePath
            tambahTemuanViewModel.setCurrentPhotoPath(absolutePath)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_IMAGE_CAPTURE -> when (resultCode) {
                RESULT_OK -> {

                    // Compress
                    try {
                        viewModelScope.launch {
                            val file = File(tambahTemuanViewModel.currentPhotoPath.value.toString())
                            val compressedImageFile =
                                Compressor.compress(this@TambahTemuanActivity, file) {
                                    default()
                                    destination(file)
                                }

                            Log.d("fotocompress", file.length().toString())
                        }
                    } catch (e: Exception) {
                        Log.d("fotocompress", e.message.toString())
                    }

                    Glide.with(this).load(tambahTemuanViewModel.currentPhotoPath.value)
                        .into(binding.ivFoto1)

                }
                RESULT_CANCELED -> {
                    tambahTemuanViewModel.setCurrentPhotoPath("")
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()

        if (tambahTemuanViewModel.currentPhotoPath.value != null)
            Glide.with(this).load(tambahTemuanViewModel.currentPhotoPath.value)
                .into(binding.ivFoto1)
    }

}