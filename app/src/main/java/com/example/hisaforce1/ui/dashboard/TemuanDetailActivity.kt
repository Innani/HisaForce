package com.example.hisaforce1.ui.dashboard

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.bumptech.glide.Glide
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.KomentarEntity
import com.example.hisaforce1.data.remote.ApiNetworkReal
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.*
import com.example.hisaforce1.databinding.AppbarTemuanDetailBinding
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

class TemuanDetailActivity: AppCompatActivity() {

//    private lateinit var binding: ActivityTemuanDetailBinding
    private lateinit var binding: AppbarTemuanDetailBinding

    private lateinit var komentarViewModel: KomentarViewModel
    private lateinit var komentarAdapter: KomentarAdapter

    private var idTemuan: Int = 0
    private var sizeKomentar: Int = 0

    val REQUEST_IMAGE_CAPTURE = 1
    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(viewModelJob + Dispatchers.Main)

    private lateinit var temuanKomentarPhone: TemuanKomentarPhone

    private lateinit var signInDialog: AlertDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AppbarTemuanDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        binding = layoutInflater.inflate(R.layout.activity_temuan_detail, null)

        try {
            initActionBar()
            initViewModel()
            idTemuan = intent.getIntExtra("id", 0)
            setUpList(idTemuan)
            initExtras()

            initCamera()
            initBtKirim()
            initPhone()
        }  catch (e: Exception) {
            Log.d("temuan detail", e.message.toString())
        }
    }

    private fun initPhone() {

        val deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID)
        val deviceModel = android.os.Build.MODEL
        val deviceUser = android.os.Build.USER
        val deviceProduct = android.os.Build.PRODUCT
        val deviceHardware = android.os.Build.HARDWARE
        val deviceBrand = android.os.Build.BRAND
        val deviceRelease = android.os.Build.VERSION.RELEASE
        val deviceSdk = "" + android.os.Build.VERSION.SDK_INT

        temuanKomentarPhone = TemuanKomentarPhone()

        temuanKomentarPhone.device_id = deviceId
        temuanKomentarPhone.device_model = deviceModel
        temuanKomentarPhone.device_user = deviceUser
        temuanKomentarPhone.device_product = deviceProduct
        temuanKomentarPhone.device_hardware = deviceHardware
        temuanKomentarPhone.device_brand = deviceBrand
        temuanKomentarPhone.device_release = deviceRelease
        temuanKomentarPhone.device_sdk = deviceSdk
    }

    private fun initViewModel() {
        komentarViewModel = obtainViewModelKomentar(this)
    }

    private fun obtainViewModelKomentar(activity: FragmentActivity): KomentarViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[KomentarViewModel::class.java]
    }

    private fun initExtras() {

        val id = intent.getIntExtra("id", 0)

//        val ket = intent.getStringExtra("keterangan")
//        val tanggal = intent.getStringExtra("tanggal")
//        val waktu = intent.getStringExtra("waktu")
//        val foto = intent.getStringExtra("foto")
//        val status = intent.getStringExtra("status")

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
                            Intent(this@TemuanDetailActivity, LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finish()
                    } else {
                        if (token != null) {
                            ApiNetworkReal.service.getTemuanListDetail(
                                token,
                                id.toString()
                            ).enqueue(object : Callback<KomentarListResponse> {
                                override fun onResponse(
                                    call: Call<KomentarListResponse>,
                                    response: Response<KomentarListResponse>
                                ) {
                                    response.body().let {
                                        try {
                                        if (it != null) {
                                            val temuan = it.message[0]
                                            binding.tvKet.text = temuan.keterangan
                                            binding.tvTanggal.text = temuan.tanggal + " " + temuan.jam
                                            binding.tvGerai.text = "Gerai " + temuan.gerai
                                            Glide.with(applicationContext).load(temuan.foto)
                                                .into(binding.ivFoto)

                                            binding.tvSelesai.text = temuan.status
                                            when (temuan.status) {
                                                "Belum Selesai" -> {
                                                    binding.tvSelesai.setTextColor(Color.parseColor("#9b0000"))
                                                }
                                                "Selesai" -> {
                                                    binding.tvSelesai.setTextColor(Color.parseColor("#197e08"))
                                                }
                                            }

                                            komentarViewModel.deleteAll()
                                            val komentar = temuan.komentar
                                            for (item in komentar) {
                                                val komentarEntity = KomentarEntity(
                                                    id = item.id.toInt(),
                                                    id_temuan = id,
                                                    tanggal = item.tanggal,
                                                    waktu = item.jam,
                                                    keterangan = item.keterangan,
                                                    foto = item.foto,
                                                    pengguna = item.pengguna
                                                )
                                                komentarViewModel.insert(komentarEntity)
                                            }

                                        } else {

                                        }
                                        } catch (e: Exception) {
                                           Log.d("temuan detail", e.message.toString())
                                        }
                                    }
                                }

                                override fun onFailure(call: Call<KomentarListResponse>, t: Throwable) {
//                                    signInDialog.cancel()
                                    initDialogGagal("Informasi", t.message.toString())
                                }

                            })
                        }
                    }
                }

                override fun onFailure(call: Call<SessionResponse>, t: Throwable) {
                    if (t.message.toString().contains("unexpected end of stream")) {
                        initExtras()
                    } else {
                        initDialogGagal("Informasi", t.message.toString())
                    }
                }
            })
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
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
        }
    }

    private fun initActionBar() {

        setSupportActionBar(binding.toolbar)

        supportActionBar?.setTitle("Detail")
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun setUpList(idTemuan: Int) {

        komentarAdapter = KomentarAdapter(KomentarAdapter.OnClickListener { komentar ->
            val dialogView =
                layoutInflater.inflate(R.layout.dialog_foto_zoom, null)

            val fotoZoom =
                dialogView.findViewById<ImageView>(R.id.iv_foto_zoom)

            Glide.with(this)
                .load(komentar.foto)
                .placeholder(R.drawable.ic_baseline_image_100)
                .into(fotoZoom)

            val dialogLanjut = AlertDialog.Builder(this)
                .setView(dialogView)
                .create()
            dialogLanjut.show()
        })
        binding.rvKomentar.adapter = komentarAdapter
        binding.rvKomentar.scrollToPosition(0)

        komentarViewModel = obtainViewModelKomentar(this)

//        komentarViewModel.deleteAll()
//        komentarViewModel.insert(KomentarEntity(
//            id_temuan = idTemuan, pengguna = "Ahmad", keterangan = "Lampu neonbox mati 1", tanggal = "13-03-2024", waktu = "16:17"
//        ))
//        komentarViewModel.insert(KomentarEntity(
//            id_temuan = idTemuan, pengguna = "Abdul", keterangan = "Meja makan rusak 1", tanggal = "12-03-2024", waktu = "12:10"
//        ))

        komentarViewModel.getAllKomentar(idTemuan).observe(this, komentarObserver)

    }

    private val komentarObserver = Observer<PagedList<KomentarEntity>> { komentarList ->
        if (komentarList != null) {
            komentarAdapter.submitList(komentarList)
            sizeKomentar = komentarList.size
        }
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
        binding.btSend.setOnClickListener {
            if (binding.inputsingle.text.toString() != "") {
                val infoDialog = AlertDialog.Builder(this)
                    .setMessage("Lanjutkan mengirim komentar?")
                    .setPositiveButton("Ya", { dialog, i ->
                        initBtKirim1()
                    })
                    .setNegativeButton("Batal", { dialog, i ->
                        dialog.cancel()
                    })
                    .create()
                infoDialog.show()
            }
        }
    }

    private fun initBtKirim1() {

        signInDialog = AlertDialog.Builder(this)
            .setView(R.layout.my_progress_upload_foto)
            .setCancelable(false)
            .create()

//        binding.btSend.setOnClickListener {
            signInDialog.show()

            kirimKomentar()



//            komentarViewModel.insert(komentar)
//
//            komentarViewModel.setCurrentPhotoPath("")
//            Glide.with(this).load(komentarViewModel.currentPhotoPath.value)
//                .into(binding.ivFoto1)
//            binding.inputsingle.setText("")
//
//            this.currentFocus?.let { view ->
//                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
//                imm?.hideSoftInputFromWindow(view.windowToken, 0)
//            }
//
//            Handler().postDelayed(Runnable {
//                val size = sizeKomentar
//                binding.rvKomentar.scrollToPosition(sizeKomentar-1)
//
//            }, 200)

//        }

    }

    private fun kirimKomentar() {
        val keterangan = binding.inputsingle.text.toString()
        val foto = komentarViewModel.currentPhotoPath.value.toString()
        val c = Calendar.getInstance()
        val tanggal = dateToString(c.time)
        val jam = timeToString(c.time)

//            val komentar = KomentarEntity(
//                id_temuan = idTemuan,
//                pengguna = "Ali",
//                keterangan = keterangan,
//                foto = foto,
//                tanggal = tanggal,
//                waktu = jam
//            )

        this.currentFocus?.let { view ->
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(view.windowToken, 0)
        }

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
                        val sharedPref = getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putBoolean("status", false)
                            putString("token", "")
                            putBoolean("cat_done", false)
                            commit()
                        }
                        val intent = Intent(this@TemuanDetailActivity, LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        finish()
                    } else {
                        if (foto != "") {

                            val cal = Calendar.getInstance().time
                            val tgl = Converters.dateToString(cal)

                            val photoFile = File(foto)
                            val type = "image/*"

                            viewModelScope.launch {
                                val compressedImageFile =
                                    Compressor.compress(this@TemuanDetailActivity, photoFile) {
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

                                            val temuanKomentarData = TemuanKomentarData(
                                                id = idTemuan.toString(),
                                                foto = fid,
                                                komentar = keterangan,
                                                tanggal = tanggal,
                                                jam = jam,
                                                phone = temuanKomentarPhone
                                            )

                                            val temuanKomentarRequest = TemuanKomentarRequest(
                                                data = temuanKomentarData
                                            )

                                            if (token != null) {
                                                ApiNetworkReal.service.postTemuanKomentar(
                                                    token,
                                                    temuanKomentarRequest
                                                ).enqueue(object : Callback<TemuanKomentarResponse> {
                                                    override fun onResponse(
                                                        call: Call<TemuanKomentarResponse>,
                                                        response: Response<TemuanKomentarResponse>
                                                    ) {
                                                        response.body().let {
                                                            if (it != null) {
                                                                if (it.status == "SUKSES") {
                                                                    initDialogSukses(it.message[0].title, it.message[0].description)
                                                                    binding.inputsingle.setText("")
                                                                    komentarViewModel.setCurrentPhotoPath("")
                                                                    Glide.with(this@TemuanDetailActivity).load(komentarViewModel.currentPhotoPath.value)
                                                                        .into(binding.ivFoto1)
                                                                    initExtras()

                                                                } else {
                                                                    initDialogGagal(it.message[0].title, it.message[0].description)
                                                                }
                                                            }
                                                        }
                                                    }

                                                    override fun onFailure(call: Call<TemuanKomentarResponse>, t: Throwable) {
                                                        initDialogGagal("Informasi", t.message.toString())
                                                    }

                                                })
                                            }


                                        } else {
                                            Log.d("fotoupload", "Upload  foto gagal")
                                            Toast.makeText(
                                                this@TemuanDetailActivity,
                                                "Upload  foto gagal",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            signInDialog.cancel()
                                            binding.btSend.isEnabled = true

                                            initDialogGagal("Informasi", "Upload foto gagal")
                                        }
                                    }

                                    override fun onFailure(
                                        call: Call<AbsensiUploadResponse>,
                                        error: Throwable
                                    ) {
                                        Log.d("fotoupload", error.toString() + error!!.message.toString())
                                        Toast.makeText(
                                            this@TemuanDetailActivity,
                                            error.toString(),
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        signInDialog.cancel()
                                        binding.btSend.isEnabled = true

                                        initDialogGagal("Informasi", "Upload foto gagal")
                                    }
                                })
                            }
                        } else {

                            val temuanKomentarData = TemuanKomentarData(
                                id = idTemuan.toString(),
                                foto = "",
                                komentar = keterangan,
                                tanggal = tanggal,
                                jam = jam,
                                phone = temuanKomentarPhone
                            )

                            val temuanKomentarRequest = TemuanKomentarRequest(
                                data = temuanKomentarData
                            )

                            if (token != null) {
                                ApiNetworkReal.service.postTemuanKomentar(
                                    token,
                                    temuanKomentarRequest
                                ).enqueue(object : Callback<TemuanKomentarResponse> {
                                    override fun onResponse(
                                        call: Call<TemuanKomentarResponse>,
                                        response: Response<TemuanKomentarResponse>
                                    ) {
                                        response.body().let {
                                            if (it != null) {
                                                signInDialog.cancel()
                                                if (it.status == "SUKSES") {
                                                    initDialogSukses(
                                                        it.message[0].title,
                                                        it.message[0].description
                                                    )
                                                    binding.inputsingle.setText("")
                                                    komentarViewModel.setCurrentPhotoPath("")
                                                    Glide.with(this@TemuanDetailActivity).load(komentarViewModel.currentPhotoPath.value)
                                                        .into(binding.ivFoto1)
                                                    initExtras()

                                                } else {
                                                    initDialogGagal(
                                                        it.message[0].title,
                                                        it.message[0].description
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    override fun onFailure(call: Call<TemuanKomentarResponse>, t: Throwable) {
                                        signInDialog.cancel()
                                        initDialogGagal("Informasi", t.message.toString())
                                    }

                                })
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<SessionResponse>, t: Throwable) {
                    if (t.message.toString().contains("unexpected end of stream")) {
                        kirimKomentar()
                    } else {
                        signInDialog.cancel()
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
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
        }
    }

    private fun initCamera() {
        if (komentarViewModel.currentPhotoPath.value == null) {
            komentarViewModel.setCurrentPhotoPath("")
        }

        binding.btKamera.setOnClickListener {
            try {
                dispatchTakePictureIntent()
            }  catch (e: Exception) {
                Log.d("temuan detail", e.message.toString())
            }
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
            komentarViewModel.setCurrentPhotoPath(absolutePath)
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
                            val file = File(komentarViewModel.currentPhotoPath.value.toString())
                            val compressedImageFile =
                                Compressor.compress(this@TemuanDetailActivity, file) {
                                    default()
                                    destination(file)
                                }

                            Log.d("fotocompress", file.length().toString())
                        }
                    } catch (e: Exception) {
                        Log.d("fotocompress", e.message.toString())
                    }

                    Glide.with(this).load(komentarViewModel.currentPhotoPath.value)
                        .into(binding.ivFoto1)

                }
                RESULT_CANCELED -> {
                    try {
                        komentarViewModel.setCurrentPhotoPath("")
                    } catch (e: Exception) {
                        Log.d("temuan detail", e.message.toString())
                    }
                }
            }
        }
    }

    override fun onResume() {
        try {
            super.onResume()
            if (komentarViewModel.currentPhotoPath.value != null)
                Glide.with(this).load(komentarViewModel.currentPhotoPath.value)
                    .into(binding.ivFoto1)
        } catch (e: Exception) {
            Log.d("temuan detail", e.message.toString())
        }

    }

}