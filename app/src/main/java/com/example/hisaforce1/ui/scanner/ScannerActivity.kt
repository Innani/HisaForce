package com.example.hisaforce1.ui.scanner

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Location
import android.net.ConnectivityManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.budiyev.android.codescanner.*
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.tasks.Task
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.CekinEntity
import com.example.hisaforce1.data.local.entity.FakegpsEntity
import com.example.hisaforce1.data.local.entity.GeraiEntity
import com.example.hisaforce1.data.remote.ApiNetworkWorldTime
import com.example.hisaforce1.data.remote.request.TimezoneData
import com.example.hisaforce1.data.remote.request.TimezoneRequest
import com.example.hisaforce1.data.remote.response.WorldTimeResponse
import com.example.hisaforce1.databinding.ActivityScannerBinding
import com.example.hisaforce1.ui.dashboard.CekinViewModel
import com.example.hisaforce1.ui.dashboard.DashboardActivity
import com.example.hisaforce1.ui.dashboard.FakegpsViewModel
import com.example.hisaforce1.ui.kategori.KategoriActivity
import com.example.hisaforce1.ui.kategori.KategoriViewModel
import com.example.hisaforce1.ui.login.LoginActivity
import com.example.hisaforce1.utils.Converters
import com.example.hisaforce1.viewmodel.OtpViewModelFactory
import com.example.hisaforce1.viewmodel.ViewModelFactory
import com.example.hisaforce1.vo.Status
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.lang.Math.abs
import java.text.SimpleDateFormat
import java.util.*

class ScannerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScannerBinding

    private lateinit var codeScanner: CodeScanner
    private val RC_PERMISSION = 10
    private var mPermissionGranted = false
    private lateinit var qrCode: String

    private lateinit var geraiViewModel: GeraiViewModel
    private lateinit var cekinViewModel: CekinViewModel
    private lateinit var fakegpsViewModel: FakegpsViewModel
    private lateinit var kategoriViewModel: KategoriViewModel

    private var countGetGerai: Int = 0

    private var jarakOk: Boolean = false

    private var requestingLocationUpdates: Boolean = true
    private val REQUESTING_LOCATION_UPDATES_KEY: String = "LOCATION_UPDATES"
    val REQUEST_CHECK_SETTINGS = 4
    private val REQUIRED_PERMISSIONS =
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    private val REQUEST_CAMERA_CODE_PERMISSIONS = 11

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    lateinit var locationRequest: LocationRequest
    lateinit var myLocation: Location

    private var isFakeGps = false

    private var namaGerai: String = ""
    private var kategori: String = ""
    
    private lateinit var timezoneViewModel: TimezoneViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScannerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initActionBar()
        initLokasi()

        initViewModel()
    }

    private fun initViewModel() {
        geraiViewModel = obtainViewModel(this)
        cekinViewModel = obtainViewModelCekin(this)
        fakegpsViewModel = obtainViewModelFakegps(this)
        kategoriViewModel = obtainViewModelKategori(this)
        timezoneViewModel = obtainViewModelTimezone(this)
    }

    private fun obtainViewModel(activity: FragmentActivity): GeraiViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[GeraiViewModel::class.java]
    }

    private fun obtainViewModelCekin(activity: FragmentActivity): CekinViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[CekinViewModel::class.java]
    }

    private fun obtainViewModelFakegps(activity: FragmentActivity): FakegpsViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[FakegpsViewModel::class.java]
    }

    private fun obtainViewModelKategori(activity: FragmentActivity): KategoriViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[KategoriViewModel::class.java]
    }

    private fun obtainViewModelTimezone(activity: FragmentActivity): TimezoneViewModel {
        val factory1 = OtpViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory1)[TimezoneViewModel::class.java]
    }

    private val noteObserver = Observer<PagedList<GeraiEntity>> { geraiList ->
        if (geraiList != null) {
            countGetGerai++
            if (geraiList.size > 0) {
                try {
                    namaGerai = geraiList[0]!!.nama
                    kategori = geraiList[0]!!.kategori
                    cekMaksJarak(geraiList[0]!!.lat, geraiList[0]!!.lon, geraiList[0]!!.nama)
                } catch (e: Exception) {
                    Log.e("Scanner", e.toString())
//                    Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show()
                }
            } else {
                if (countGetGerai > 1) {
                    val infoDialog = AlertDialog.Builder(this)
                        .setMessage("Tidak ada data")
                        .setPositiveButton("OK", { dialog, i ->
                            onBackPressed()
                        })
                        .create()
                    infoDialog.show()
                }
            }
        }
    }

    private fun initActionBar() {
        supportActionBar?.title = "QR Code Scanner"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        val intent = Intent(this, DashboardActivity::class.java)
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        intent.putExtra("tab", "kunjungan")
        startActivity(intent)
        return true
    }

    private fun initScanner() {
        val scannerView = binding.scannerView

        codeScanner = CodeScanner(this, scannerView)

        // Parameters (default values)
        codeScanner.camera = CodeScanner.CAMERA_BACK // or CAMERA_FRONT or specific camera id
        codeScanner.formats = CodeScanner.ALL_FORMATS // list of type BarcodeFormat,
        // ex. listOf(BarcodeFormat.QR_CODE)
        codeScanner.autoFocusMode = AutoFocusMode.SAFE // or CONTINUOUS
        codeScanner.scanMode = ScanMode.SINGLE // or CONTINUOUS or PREVIEW
        codeScanner.isAutoFocusEnabled = true // Whether to enable auto focus or not
        codeScanner.isFlashEnabled = false // Whether to enable flash or not

        codeScanner.decodeCallback = DecodeCallback {
            runOnUiThread {
//                Toast.makeText(this@ScannerActivity, it.text, Toast.LENGTH_LONG).show()

                qrCode = it.text
                geraiViewModel.getGerai(it.text).observe(this, noteObserver)

            }
        }
        codeScanner.errorCallback = ErrorCallback { // or ErrorCallback.SUPPRESS
            runOnUiThread {
                Toast.makeText(
                    this, "Camera initialization error: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.CAMERA) !== PackageManager.PERMISSION_GRANTED) {
                mPermissionGranted = false
                requestPermissions(
                    arrayOf(Manifest.permission.CAMERA),
                    RC_PERMISSION
                )
            } else {
                mPermissionGranted = true
            }
        } else {
            mPermissionGranted = true
        }
    }

    private fun initDialogLanjutkan(namaGerai: String) {
        val dialogView =
            layoutInflater.inflate(com.example.hisaforce1.R.layout.dialog_scanner, null)

        val btLanjut = dialogView.findViewById<Button>(com.example.hisaforce1.R.id.bt_lanjutkan)
        val labelLanjutkan =
            dialogView.findViewById<TextView>(com.example.hisaforce1.R.id.label_lanjutkan)

        labelLanjutkan.text = "Anda akan melakukan\npencatatan di Gerai " + namaGerai + " ?"

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialogLanjut.show()

        val tgl = Calendar.getInstance()

        btLanjut.setOnClickListener {

            try {
                if (myLocation != null) {

                    dialogLanjut.dismiss()

                    val sharedPref = getSharedPreferences(
                        getString(com.example.hisaforce1.R.string.preference_login), Context.MODE_PRIVATE
                    )
                    val geraiTemp = sharedPref.getString("gerai_temp", "")
                    val cekinTemp = sharedPref.getInt("cekin_temp", 0)

                    if (geraiTemp != namaGerai) {

                        val cekinId: Long = cekinViewModel.insert(
                            CekinEntity(
                                kodeQr = qrCode,
                                gerai = namaGerai,
                                tanggal = dateToStringTgl(tgl.time),
                                jam = dateToStringWkt(tgl.time),
                                lat = myLocation.latitude.toString(),
                                lon = myLocation.longitude.toString(),
                                status = "Belum dikirim"
                            )
                        )

                        kategoriViewModel.resetIsiKategori()

                        val intent = Intent(this, KategoriActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        intent.putExtra("cekin_id", cekinId.toInt())
                        intent.putExtra("kode", qrCode)
                        intent.putExtra("nama", namaGerai)
                        intent.putExtra("kategori", kategori)
                        intent.putExtra("tanggal", dateToString(tgl.time))
                        startActivity(intent)
                        finish()

                    } else {
                        val dialogView1 =
                            layoutInflater.inflate(com.example.hisaforce1.R.layout.dialog_reload, null)

                        val btYa = dialogView1.findViewById<Button>(com.example.hisaforce1.R.id.bt_ya)
                        val btBatal = dialogView1.findViewById<Button>(com.example.hisaforce1.R.id.bt_batal)

                        val dialogLanjut1 = AlertDialog.Builder(this)
                            .setView(dialogView1)
                            .setCancelable(false)
                            .create()
                        dialogLanjut1.show()

                        btBatal.setOnClickListener {
                            dialogLanjut1.dismiss()

                            val cekinId: Long = cekinViewModel.insert(
                                CekinEntity(
                                    kodeQr = qrCode,
                                    gerai = namaGerai,
                                    tanggal = dateToStringTgl(tgl.time),
                                    jam = dateToStringWkt(tgl.time),
                                    lat = myLocation.latitude.toString(),
                                    lon = myLocation.longitude.toString(),
                                    status = "Belum dikirim"
                                )
                            )

                            kategoriViewModel.resetIsiKategori()

                            with(sharedPref.edit()) {
                                putString("gerai_temp", "")
                                commit()
                            }

                            val intent = Intent(this, KategoriActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            intent.putExtra("cekin_id", cekinId.toInt())
                            intent.putExtra("kode", qrCode)
                            intent.putExtra("nama", namaGerai)
                            intent.putExtra("kategori", kategori)
                            intent.putExtra("tanggal", dateToString(tgl.time))
                            startActivity(intent)
                            finish()
                        }

                        btYa.setOnClickListener {
                            dialogLanjut1.dismiss()

                            cekinViewModel.updateCekin(
                                CekinEntity(
                                    id = cekinTemp,
                                    kodeQr = qrCode,
                                    gerai = namaGerai,
                                    tanggal = dateToStringTgl(tgl.time),
                                    jam = dateToStringWkt(tgl.time),
                                    lat = myLocation.latitude.toString(),
                                    lon = myLocation.longitude.toString(),
                                    status = "Belum dikirim"
                                )
                            )

                            val intent = Intent(this, KategoriActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            intent.putExtra("cekin_id", cekinTemp)
                            intent.putExtra("kode", qrCode)
                            intent.putExtra("nama", namaGerai)
                            intent.putExtra("kategori", kategori)
                            intent.putExtra("tanggal", dateToString(tgl.time))
                            startActivity(intent)
                            finish()
                        }
                    }
                } else {
                    initDialogGagal("Informasi", "location has not been initialized")
                    initLocation()
                }
            } catch (e: Exception) {
                initDialogGagal("Informasi", e.message.toString())
            }
        }
    }

    private fun initDialogGagal(info: String, desc: String) {
        val dialogView =
            layoutInflater.inflate(com.example.hisaforce1.R.layout.dialog_gagal, null)

        val btLanjut = dialogView.findViewById<Button>(com.example.hisaforce1.R.id.bt_lanjutkan)
        val labelLanjutkan =
            dialogView.findViewById<TextView>(com.example.hisaforce1.R.id.label_lanjutkan)
        val labelDesc =
            dialogView.findViewById<TextView>(com.example.hisaforce1.R.id.label_desc)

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

    private fun initDialogGagalWaktu(info: String, desc: String) {
        val dialogView =
            layoutInflater.inflate(com.example.hisaforce1.R.layout.dialog_gagal, null)

        val btLanjut = dialogView.findViewById<Button>(com.example.hisaforce1.R.id.bt_lanjutkan)
        val labelLanjutkan =
            dialogView.findViewById<TextView>(com.example.hisaforce1.R.id.label_lanjutkan)
        val labelDesc =
            dialogView.findViewById<TextView>(com.example.hisaforce1.R.id.label_desc)

        labelLanjutkan.text = info
        labelDesc.text = desc

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
            val intent = Intent(this, DashboardActivity::class.java)
            intent.putExtra("tab", "kunjungan")
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
            finish()
        }
    }

    fun dateToString(date: Date): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy HH:mm")
        return dateFormat.format(date)
    }

    fun dateToStringTgl(date: Date): String {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        return dateFormat.format(date)
    }

    fun dateToStringWkt(date: Date): String {
        val dateFormat = SimpleDateFormat("HH:mm")
        return dateFormat.format(date)
    }

    override fun onResume() {
        super.onResume()
        if (mPermissionGranted) {
            codeScanner.startPreview()
        }
        if (requestingLocationUpdates) startLocationUpdates()
    }

    override fun onPause() {
        try {
            codeScanner.releaseResources()
        } catch (e: Exception) {
//            Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show()
        }
        super.onPause()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            RC_PERMISSION -> {
                if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    mPermissionGranted = true
                    codeScanner.startPreview()
                } else {
                    mPermissionGranted = false
                }
            }
            REQUEST_CAMERA_CODE_PERMISSIONS -> {
                if (allPermissionsGranted()) {
                    initLocation()
                    initScanner()
                }
            }
            else -> {
                // Ignore all other requests.
            }
        }
    }

    private fun initLokasi() {
        if (allPermissionsGranted()) {
            initLocation()
            initScanner()
        } else {
            ActivityCompat.requestPermissions(
                this, REQUIRED_PERMISSIONS, REQUEST_CAMERA_CODE_PERMISSIONS
            )
        }

        locationRequest = LocationRequest.create()
            ?.apply {
                interval = 1000
                fastestInterval = 500
                priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            }!!
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun initLocation() {

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                p0 ?: return
                for (location in p0.locations) {
                    // Update UI with location data
                    // ...
                    myLocation = location

//                    val timeNow = dateToStringWkt(Date(location.time))
//                    Toast.makeText(this@ScannerActivity, timeNow, Toast.LENGTH_LONG).show()

                    Log.d("LOCATION", location.toString())
                    if (myLocation.isFromMockProvider && !isFakeGps) {
                        isFakeGps = true

                        Toast.makeText(
                            this@ScannerActivity,
                            "Mock GPS is detected !!!",
                            Toast.LENGTH_SHORT
                        ).show()

                        val cal = Calendar.getInstance()
                        val tgl = Converters.dateToStringTgl(cal.time)
                        val wkt = Converters.dateToStringWkt(cal.time)

                        fakegpsViewModel.insert(FakegpsEntity(
                            tanggal = tgl,
                            jam = wkt,
                            lat = myLocation.latitude.toString(),
                            lon = myLocation.longitude.toString()
                        ))
                    }
                }
            }
        }

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                // Got last known location. In some rare situations this can be null.
                if (location == null) {
                    createLocationRequest()
                } else {
                    myLocation = location

//                    val timeNow = dateToStringWkt(Date(location.time))
//                    Toast.makeText(this@ScannerActivity, timeNow, Toast.LENGTH_LONG).show()

                    Log.d("LOCATION", location.toString())
//                    if (myLocation.isFromMockProvider() && !isFakeGps) {
//                        isFakeGps = true
//                        Toast.makeText(this, "Mock GPS is detected !!!", Toast.LENGTH_SHORT)
//                            .show()
//
//
//                        val cal = Calendar.getInstance()
//                        val tgl = Converters.dateToStringTgl(cal.time)
//                        val wkt = Converters.dateToStringWkt(cal.time)
//
//                        fakegpsViewModel.insert(FakegpsEntity(
//                            tanggal = tgl,
//                            jam = wkt,
//                            lat = myLocation.latitude.toString(),
//                            lon = myLocation.longitude.toString()
//                        ))
//                    }
                }
            }
    }

    fun createLocationRequest() {

        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
        val client: SettingsClient = LocationServices.getSettingsClient(this)
        val task: Task<LocationSettingsResponse> = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener { locationSettingsResponse ->
            // All location settings are satisfied. The client can initialize
            // location requests here.
            // ...
            Log.d("lokasi", "")
        }

        task.addOnFailureListener { exception ->
            if (exception is ResolvableApiException) {
                // Location settings are not satisfied, but this can be fixed
                // by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult(),
                    // and check the result in onActivityResult().
                    exception.startResolutionForResult(
                        this,
                        REQUEST_CHECK_SETTINGS
                    )
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
//                    Toast.makeText(this, sendEx.toString(), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean(REQUESTING_LOCATION_UPDATES_KEY, requestingLocationUpdates)
        super.onSaveInstanceState(outState)
    }

    private fun startLocationUpdates() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    null /* Looper */
                )
            } catch (e: Exception) {
//                initLocation()
//                Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun updateValuesFromBundle(savedInstanceState: Bundle?) {
        savedInstanceState ?: return

        // Update the value of requestingLocationUpdates from the Bundle.
        if (savedInstanceState.keySet().contains(REQUESTING_LOCATION_UPDATES_KEY)) {
            requestingLocationUpdates = savedInstanceState.getBoolean(
                REQUESTING_LOCATION_UPDATES_KEY
            )
        }

    }

    override fun onStop() {
        super.onStop()
        stopLocationUpdates()
    }

    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    private fun cekMaksJarak(lat: Double, lon: Double, nama: String) {
        var jarak: Float = 0F

        val sharedPref = getSharedPreferences(
            getString(com.example.hisaforce1.R.string.preference_login), Context.MODE_PRIVATE
        )

        val maksJarak = sharedPref.getInt("limit", 0)?.toFloat() ?: 0F
//        val maksJarak = 0

        if (maksJarak.toInt() == 0) {
            jarakOk = true
            cekInternet(nama)
        } else {
            if (lat == 0.0 && lon == 0.0) {
                jarakOk = true
                cekInternet(nama)
            } else {
                val loc1 = Location("")
                loc1.latitude = myLocation.latitude
                loc1.longitude = myLocation.longitude
                val loc2 = Location("")
                loc2.latitude = lat
                loc2.longitude = lon
                jarak = loc1.distanceTo(loc2)

                if (jarak > maksJarak) {
                    jarakOk = false
                    try {
                        initDialogGagalWaktu("Informasi","Mohon maaf, lokasi Anda diluar jangkauan dari titik yang sudah ditentukan")
                    } catch (e: java.lang.Exception) {
//                Toast.makeText(this, e.toString(), Toast.LENGTH_LONG).show()
                    }
                } else {
                    jarakOk = true
//                    initDialogLanjutkan(nama)
                    cekInternet(nama)
                }
            }
        }
    }

    private fun cekInternet(nama: String) {
        val conMgr = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val netInfo = conMgr.activeNetworkInfo
        if (netInfo == null) {
            initDialogGagalWaktu("Informasi","Mohon maaf, Anda tidak tersambung ke internet")
        } else {
            val signInDialog = AlertDialog.Builder(this)
                .setView(R.layout.my_progress_view)
                .setCancelable(false)
                .create()
            signInDialog.show()
            getWorldTime1(signInDialog)
        }
    }

    private fun getWorldTime(signInDialog: AlertDialog) {

        val sharedPref = getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        var timezone = "Asia/Jakarta"
        val timezoneServer = sharedPref.getString("timezone", "")
        if (timezoneServer != "") {
            timezone = timezoneServer.toString()
        }

        ApiNetworkWorldTime.instance.getWorldTime(timezone).enqueue(object: Callback<WorldTimeResponse> {
            override fun onResponse(call: Call<WorldTimeResponse>, response: Response<WorldTimeResponse>) {
                response.body().let {
                    if (it != null) {
                        signInDialog.cancel()
//                        Toast.makeText(applicationContext, response.toString(), Toast.LENGTH_LONG).show()
                        hitungWaktu(response.body()!!.datetime)
                    }
                }
            }

            override fun onFailure(call: Call<WorldTimeResponse>, t: Throwable) {
                if (t.message == "Connection reset" || t.message!!.contains("end of stream")) {
                    getWorldTime(signInDialog)
                } else {
                    signInDialog.cancel()
                    Toast.makeText(applicationContext, t.message, Toast.LENGTH_LONG).show()
                }
            }

        })
    }

    private fun getWorldTime1(signInDialog: AlertDialog) {

        val sharedPref = getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        var timezone = "Asia/Jakarta"
        val timezoneServer = sharedPref.getString("timezone", "")
        if (timezoneServer != "") {
            timezone = timezoneServer.toString()
        }

        val token = sharedPref.getString("token", "")
        val timezoneRequest = TimezoneRequest(TimezoneData(timezone))

        if (token != null) {
            timezoneViewModel.setToken(token)
        }
        timezoneViewModel.setReqTimezone(timezoneRequest)

        timezoneViewModel.timezone.observeOnce(this, Observer {
            it?.let {

                if (it.status == Status.SUCCESS) {
                    signInDialog.cancel()
                    if (it.data!!.status == "SUKSES") {
                        hitungWaktu(it.data.message[0].description)
                    } else {
                        Toast.makeText(applicationContext,it.data!!.status, Toast.LENGTH_LONG).show()
                    }
                } else {
                    signInDialog.cancel()
                    Toast.makeText(applicationContext,it.message, Toast.LENGTH_LONG).show()
                }
            }
        })
    }

    fun <T> LiveData<T>.observeOnce(lifecycleOwner: LifecycleOwner, observer: Observer<T>) {
        observe(lifecycleOwner, object : Observer<T> {
            override fun onChanged(value: T) {
                observer.onChanged(value)
                removeObserver(this)
            }
        })
    }

    private fun hitungWaktu(dateTime: String) {
        val c = Calendar.getInstance()
        val timeHp = c.timeInMillis

        val cGlobal = Calendar.getInstance()
        cGlobal.time = Converters.stringUtcToDate(dateTime)
        val timeGlobal = cGlobal.timeInMillis

        val timeHpJamMenit = Converters.dateToString(c.time)
        val timeGlobalJamMenit = Converters.dateToString(cGlobal.time)

        val difTime = abs(timeHp - timeGlobal)
        val difTimeMinute = difTime / 1000 / 60

        val sharedPref = getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        var toleransiMenit = 10
        val toleransiMenitServer = sharedPref.getString("toleransi_menit", "")
        if (toleransiMenitServer != "") {
            toleransiMenit = toleransiMenitServer!!.toInt()
        }

        if (difTimeMinute > toleransiMenit) {
            initDialogGagalWaktu("Mohon maaf, jam di device Anda tidak sesuai","Jam device $timeHpJamMenit \nSeharusnya $timeGlobalJamMenit \nPerbedaan waktu $difTimeMinute menit\nToleransi $toleransiMenit menit")
        } else {
            initDialogLanjutkan(namaGerai)
        }
    }

}