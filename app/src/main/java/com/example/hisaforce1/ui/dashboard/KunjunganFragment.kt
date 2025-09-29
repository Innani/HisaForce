package com.example.hisaforce1.ui.dashboard

import android.Manifest
import android.R.attr.bitmap
import android.R.attr.path
import android.accounts.AccountManager
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.util.Patterns
import android.view.*
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.example.hisaforce1.BuildConfig
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.CekinEntity
import com.example.hisaforce1.data.local.entity.FakegpsEntity
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.data.local.entity.TimecanEntity
import com.example.hisaforce1.data.remote.ApiNetworkReal
import com.example.hisaforce1.data.remote.request.*
import com.example.hisaforce1.data.remote.response.AbsensiUploadResponse
import com.example.hisaforce1.data.remote.response.TaskUploadResponse
import com.example.hisaforce1.databinding.FragmentKunjunganBinding
import com.example.hisaforce1.ui.catatan.CatatanEntity
import com.example.hisaforce1.ui.login.LoginActivity
import com.example.hisaforce1.ui.scanner.ScannerActivity
import com.example.hisaforce1.ui.task.JawabanViewModel
import com.example.hisaforce1.utils.Converters
import com.example.hisaforce1.viewmodel.OtpViewModelFactory
import com.example.hisaforce1.viewmodel.ViewModelFactory
import com.example.hisaforce1.vo.Status
import id.zelory.compressor.Compressor
import id.zelory.compressor.constraint.format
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
import java.io.FileOutputStream
import java.util.*
import java.util.regex.Pattern


class KunjunganFragment : Fragment() {

    private var _binding: FragmentKunjunganBinding? = null
    private val binding get() = _binding!!

    private lateinit var kunjunganAdapter: KunjunganAdapter
    private lateinit var cekinViewModel: CekinViewModel
    private lateinit var jawabanViewModel: JawabanViewModel
    private lateinit var timecanViewModel: TimecanViewModel
    private lateinit var fakegpsViewModel: FakegpsViewModel

    private lateinit var sessionViewModel: SessionViewModel

    private var cekinUploadList: ArrayList<TaskUploadCheckin> = ArrayList()
    private var cekinIdUploadList: ArrayList<Int> = ArrayList()
    private var cekinUploadListTask: ArrayList<TaskUploadTask> = ArrayList()
    private var cekinUploadListTaskRaw: ArrayList<JawabanEntity> = ArrayList()
    private var timecanUploadList: ArrayList<TaskUploadTimeChange> = ArrayList()
    private var fakegpsUploadList: ArrayList<TaskUploadFakeGps> = ArrayList()
    private var taskUploadPhone: TaskUploadPhone = TaskUploadPhone()
    private var isLastCekin = false
    private var isLastJawaban = false
    private var isUploadingImages = false
    private var isUploadingData = false
    private var isMMInitialized = false
    private var lastCekinId: Int = 0

    private var isSuccess = false

    private lateinit var uploadViewModel: UploadViewModel

    private lateinit var signInDialog: AlertDialog
    private lateinit var uploadImagesDialog: AlertDialog

    private var uploadedFoto: Int = 0
    private var fotoCount: Int = 0
    private var countCekin: Int = 0
    private var countTimeChange: Int = 0
    private var taskListCount: Int = 0
    private var countFakeGps: Int = 0
    private var countTask: Int = 0
    private var countTaskIndex: Int = 0

    private var deviceId: String = ""
    private var deviceModel: String = ""
    private var deviceUser: String = ""
    private var deviceProduct: String = ""
    private var deviceHardware: String = ""
    private var deviceBrand: String = ""
    private var deviceRelease: String = ""
    private var deviceSdk: String = ""

    private val REQUIRED_PERMISSIONS =
        arrayOf(Manifest.permission.GET_ACCOUNTS)
    private val REQUEST_ACCOUNTS_CODE_PERMISSIONS = 10

    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(viewModelJob + Dispatchers.Main)

    private var timeStart: Long = 0
    private var timeEnd: Long = 0

    companion object {
        lateinit var jawabanViewModel1: JawabanViewModel

        lateinit var owner: LifecycleOwner
        lateinit var context1: Context
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentKunjunganBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        owner = this
        context1 = requireContext()

        initViewModel()

        cekSession()

        setUpList()
        initBtScan()

        updateApk()

        initDataPhone()

        uploadImagesDialog = AlertDialog.Builder(requireContext())
            .setView(R.layout.my_progress_image)
            .setCancelable(false)
            .create()

        signInDialog = AlertDialog.Builder(requireContext())
            .setView(R.layout.my_progress_upload)
            .setCancelable(false)
            .create()

        try {
            initBtKirim()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), e.toString(), Toast.LENGTH_SHORT).show()
        }
    }

    private fun initViewModel() {
        jawabanViewModel = obtainViewModel1(requireActivity())

        val factory = OtpViewModelFactory.getInstance(requireContext())
        uploadViewModel = ViewModelProvider(
            this,
            factory
        ).get(UploadViewModel::class.java)


        val factory1 = OtpViewModelFactory.getInstance(requireContext())
        sessionViewModel = ViewModelProvider(
            this,
            factory1
        ).get(SessionViewModel::class.java)
    }

    private fun initDataPhone() {
//        val tm = baseContext.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        deviceId = Settings.Secure.getString(requireActivity().getContentResolver(), Settings.Secure.ANDROID_ID)
        deviceModel = android.os.Build.MODEL
        deviceUser = android.os.Build.USER
        deviceProduct = android.os.Build.PRODUCT
        deviceHardware = android.os.Build.HARDWARE
        deviceBrand = android.os.Build.BRAND
        deviceRelease = android.os.Build.VERSION.RELEASE
        deviceSdk = "" + android.os.Build.VERSION.SDK_INT

        taskUploadPhone = TaskUploadPhone()

        taskUploadPhone.device_id = deviceId
        taskUploadPhone.device_model = deviceModel
        taskUploadPhone.device_user = deviceUser
        taskUploadPhone.device_product = deviceProduct
        taskUploadPhone.device_hardware = deviceHardware
        taskUploadPhone.device_brand = deviceBrand
        taskUploadPhone.device_release = deviceRelease
        taskUploadPhone.device_sdk = deviceSdk

    }

    private fun getDevEmail() {
        val gmailPattern : Pattern = Patterns.EMAIL_ADDRESS
        val accounts = AccountManager.get(requireContext()).accounts
        for (account in accounts) {
            if (gmailPattern.matcher(account.name).matches()) {
                taskUploadPhone.device_email = account.name
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<String>, grantResults:
        IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_ACCOUNTS_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                getDevEmail()
            }
        }
    }

    fun <T> LiveData<T>.observeOnce(lifecycleOwner: LifecycleOwner, observer: Observer<T>) {
        observe(lifecycleOwner, object : Observer<T> {
            override fun onChanged(value: T) {
                observer.onChanged(value)
                removeObserver(this)
            }
        })
    }

    private fun cekSession() {

        val cal = Calendar.getInstance()
        val tgl = Converters.dateToStringTgl(cal.time)

        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val token = sharedPref.getString("token", "")
        val tglLogin = sharedPref.getString("tgl", "")

        if (token != null) {
            sessionViewModel.setToken(token)

            if (tglLogin != null) {
                if (tgl.equals(tglLogin) == false) {
                    with(sharedPref.edit()) {
                        putBoolean("status", false)
                        putString("token", "")
                        putBoolean("cat_done", false)
                        commit()
                    }
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
        }

        sessionViewModel.session.observeOnce(this, Observer {
            it?.let {

                if (it.status == Status.SUCCESS) {

                    if (it.data!!.status == "ERROR") {
                        val sharedPref = requireActivity().getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putBoolean("status", false)
                            putString("token", "")
                            putBoolean("cat_done", false)
                            commit()
                        }
                        val intent = Intent(requireContext(), LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        requireActivity().finish()
                    }
                }
            }
        })
    }

    private fun initBtKirim() {

        cekinViewModel.getAllCekinByStatus().removeObservers(this)
        uploadViewModel.upload.removeObservers(this)

        binding.btnKirim.setOnClickListener {
            signInDialog.show()
            sessionCheck1()

        }
    }

    private fun sessionCheck1() {
        val cal = Calendar.getInstance()
        val tgl = Converters.dateToStringTgl(cal.time)

        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val token = sharedPref.getString("token", "")
        val tglLogin = sharedPref.getString("tgl", "")

        if (token != null) {
            sessionViewModel.setToken(token)

            if (tglLogin != null) {
                if (tgl.equals(tglLogin) == false) {
                    with(sharedPref.edit()) {
                        putBoolean("status", false)
                        putString("token", "")
                        putBoolean("cat_done", false)
                        commit()
                    }
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
        }

        sessionViewModel.session.observeOnce(this, Observer {
            it?.let {

                if (it.status == Status.SUCCESS) {

                    if (it.data!!.status == "ERROR") {
                        val sharedPref = requireActivity().getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putBoolean("status", false)
                            putString("token", "")
                            putBoolean("cat_done", false)
                            commit()
                        }
                        val intent = Intent(requireContext(), LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        cloudCheck()
                    }
                } else {
                    signInDialog.dismiss()
                    initDialogGagal("Informasi", "Upload gagal")
                }
            }
        })
    }

    private fun cloudCheck() {
        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val hp = sharedPref.getString("hp", "")
        val otp = sharedPref.getString("otp", "")
        val cdnRequest = CdnRequest(hp= hp.toString(), otp=otp.toString())

        sessionViewModel.setReqCdn(cdnRequest)

        sessionViewModel.cdn.observeOnce(this, Observer {
            it?.let {

                if (it.status == Status.SUCCESS) {
                    val sharedPref = requireActivity().getSharedPreferences(
                        getString(R.string.preference_login), Context.MODE_PRIVATE
                    )
                    val cdnData =
                        it.data!!.message[0].cloudinary
                    with(sharedPref.edit()) {
                        putString("cloud_name", cdnData.cloud_name)
                        putString("api_key", cdnData.api_key)
                        putString("api_secret", cdnData.api_secret)
                        commit()
                    }

                    Log.d("fotoupload", "button click")
                    timeStart = Calendar.getInstance().timeInMillis
//            Toast.makeText(this@DashboardActivity, "Menyiapkan data", Toast.LENGTH_SHORT).show()
                    try {
                        binding.btnKirim.isEnabled = false

                        countCekin = 0
                        countTimeChange = 0
                        countFakeGps = 0
                        countTask = 0
                        countTaskIndex = 0
                        taskListCount = 0
                        isLastJawaban = false
                        isUploadingImages = false
                        isSuccess = false
                        isUploadingData = false
//            isMMInitialized = false
                        uploadedFoto = 0
                        fotoCount = 0

                        cekinUploadList = ArrayList()
                        cekinIdUploadList = ArrayList()
                        cekinUploadListTask = ArrayList()
                        cekinUploadListTaskRaw = ArrayList()
                        timecanUploadList = ArrayList()
                        fakegpsUploadList = ArrayList()

                        signInDialog.show()

                        cekinViewModel.getAllCekinByStatus().observe(requireActivity(), noteObserver1)
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), e.toString(), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    signInDialog.dismiss()
                    initDialogGagal("Informasi", "Upload gagal")
                }
            }
        })

    }

    private fun sessionCheck2(item: CekinEntity) {
        val cal = Calendar.getInstance()
        val tgl = Converters.dateToStringTgl(cal.time)

        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val token = sharedPref.getString("token", "")
        val tglLogin = sharedPref.getString("tgl", "")

        if (token != null) {
            sessionViewModel.setToken(token)

            if (tglLogin != null) {
                if (tgl.equals(tglLogin) == false) {
                    with(sharedPref.edit()) {
                        putBoolean("status", false)
                        putString("token", "")
                        putBoolean("cat_done", false)
                        commit()
                    }
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
        }

        sessionViewModel.session.observeOnce(this, Observer {
            it?.let {

                if (it.status == Status.SUCCESS) {

                    if (it.data!!.status == "ERROR") {
                        val sharedPref = requireActivity().getSharedPreferences(
                            getString(R.string.preference_login), Context.MODE_PRIVATE
                        )
                        with(sharedPref.edit()) {
                            putBoolean("status", false)
                            putString("token", "")
                            putBoolean("cat_done", false)
                            commit()
                        }
                        val intent = Intent(requireContext(), LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        cloudCheck2(item)
                    }
                } else {
                    signInDialog.dismiss()
                    initDialogGagal("Informasi", "Upload gagal")
                }
            }
        })
    }

    private fun cloudCheck2(item: CekinEntity) {
        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val hp = sharedPref.getString("hp", "")
        val otp = sharedPref.getString("otp", "")
        val cdnRequest = CdnRequest(hp= hp.toString(), otp=otp.toString())

        sessionViewModel.setReqCdn(cdnRequest)

        sessionViewModel.cdn.observeOnce(this, Observer {
            it?.let {

                if (it.status == Status.SUCCESS) {
                    val sharedPref = requireActivity().getSharedPreferences(
                        getString(R.string.preference_login), Context.MODE_PRIVATE
                    )
                    val cdnData =
                        it.data!!.message[0].cloudinary
                    with(sharedPref.edit()) {
                        putString("cloud_name", cdnData.cloud_name)
                        putString("api_key", cdnData.api_key)
                        putString("api_secret", cdnData.api_secret)
                        commit()
                    }

                    timeStart = Calendar.getInstance().timeInMillis
                    Log.d("fotoupload", "button click")
                    try {

                        countCekin = 0
                        countTimeChange = 0
                        countFakeGps = 0
                        countTask = 0
                        countTaskIndex = 0
                        taskListCount = 0
                        isLastJawaban = false
                        isUploadingImages = false
                        isSuccess = false
                        isUploadingData = false
                        uploadedFoto = 0
                        fotoCount = 0

                        cekinUploadList = ArrayList()
                        cekinIdUploadList = ArrayList()
                        cekinUploadListTask = ArrayList()
                        cekinUploadListTaskRaw = ArrayList()
                        timecanUploadList = ArrayList()
                        fakegpsUploadList = ArrayList()

                        signInDialog.show()

                        cekinIdUploadList.add(item.id)
                        val uploadCekin = TaskUploadCheckin(
                            id = item.id.toString(),
                            qrcode = item.kodeQr,
                            tanggal = item.tanggal,
                            jam = item.jam,
                            lat = item.lat,
                            lng = item.lon
                        )
                        cekinUploadList.add(uploadCekin)


                        val cal = Calendar.getInstance()
                        val tgl = Converters.dateToStringTgl(cal.time)

                        cekinViewModel.getAllCekinByStatus().removeObservers(this)

                        timecanViewModel.getAllTimecan(tgl).observe(requireActivity(), noteObserverTimecan)
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), e.toString(), Toast.LENGTH_SHORT).show()
                    }
                } else {
                    signInDialog.dismiss()
                    initDialogGagal("Informasi", "Upload gagal")
                }
            }
        })

    }

    private fun initBtScan() {
        binding.btnScan.setOnClickListener {
            val intent = Intent(requireContext(), ScannerActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)

        }
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            requireContext(), it
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun obtainViewModelJawaban(activity: FragmentActivity): JawabanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[JawabanViewModel::class.java]
    }

    private fun setUpList() {
        jawabanViewModel1 = obtainViewModelJawaban(requireActivity())

        kunjunganAdapter = KunjunganAdapter(KunjunganAdapter.OnClickListener { cekin ->
            if (cekin.status != "Terkirim") {
                val dialogView = layoutInflater.inflate(R.layout.dialog_kirim, null)

                val btYa = dialogView.findViewById<Button>(R.id.bt_ya)
                val btBatal = dialogView.findViewById<Button>(R.id.bt_batal)

                val dialogLanjut = AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .create()
                dialogLanjut.show()

                btBatal.setOnClickListener {
                    dialogLanjut.cancel()
                }

                btYa.setOnClickListener {
                    dialogLanjut.cancel()
                    upload1Data(cekin)
                }
            }
        })
        binding.rvKunjungan.adapter = kunjunganAdapter
        binding.rvKunjungan.scrollToPosition(0)

        cekinViewModel = obtainViewModel(requireActivity())
        cekinViewModel.getAllCekin().observe(requireActivity(), noteObserver)

        timecanViewModel = obtainViewModelTimecan(requireActivity())
        fakegpsViewModel = obtainViewModelFakegps(requireActivity())

    }

    private fun upload1Data(item: CekinEntity) {
        signInDialog.show()
        sessionCheck2(item)

    }

    private fun obtainViewModel(activity: FragmentActivity): CekinViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[CekinViewModel::class.java]
    }

    private fun obtainViewModelTimecan(activity: FragmentActivity): TimecanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TimecanViewModel::class.java]
    }

    private fun obtainViewModelFakegps(activity: FragmentActivity): FakegpsViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[FakegpsViewModel::class.java]
    }

    private fun obtainViewModel1(activity: FragmentActivity): JawabanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[JawabanViewModel::class.java]
    }

    private val noteObserver = Observer<PagedList<CekinEntity>> { kunjunganList ->
        if (kunjunganList != null) {
            kunjunganAdapter.submitList(kunjunganList)

        }
    }

    override fun onPause() {
        cekinViewModel.getAllCekinByStatus().removeObservers(this)
        uploadViewModel.upload.removeObservers(this)
//        isMMInitialized = false
        super.onPause()
    }

    override fun onResume() {
        cekinViewModel.getAllCekinByStatus().removeObservers(this)
        uploadViewModel.upload.removeObservers(this)
        super.onResume()
    }

    override fun onDestroy() {
        cekinViewModel.getAllCekinByStatus().removeObservers(this)
        uploadViewModel.upload.removeObservers(this)
//        isMMInitialized = false
        super.onDestroy()
    }

    private val noteObserver1 = Observer<PagedList<CekinEntity>> { cekinList ->
        if (cekinList != null) {

            if (cekinList.size > 0 && cekinUploadList.size == 0) {
                cekinList.forEachIndexed { index, item ->
                    cekinIdUploadList.add(item.id)
                    val uploadCekin = TaskUploadCheckin(
                        id = item.id.toString(),
                        qrcode = item.kodeQr,
                        tanggal = item.tanggal,
                        jam = item.jam,
                        lat = item.lat,
                        lng = item.lon
                    )
                    cekinUploadList.add(uploadCekin)
//                    jawabanViewModel.getAllJawaban(item.id).observe(this, noteObserver2)
//                    if (index == cekinList.size - 1) {
//                        isLastCekin = true
//                    }
                }

                val cal = Calendar.getInstance()
                val tgl = Converters.dateToStringTgl(cal.time)

                cekinViewModel.getAllCekinByStatus().removeObservers(this)

                timecanViewModel.getAllTimecan(tgl).observe(this, noteObserverTimecan)
            } else {
                countCekin++
                if (countCekin == 2 && !isLastJawaban) {
                    signInDialog.cancel()
                    binding.btnKirim.isEnabled = true

                    cekinViewModel.getAllCekinByStatus().removeObservers(this)
                }
            }
        }
    }

    private val noteObserverTimecan = Observer<PagedList<TimecanEntity>> { cekinList ->
        if (cekinList != null) {
            if (cekinList.size > 0) {
                cekinList.forEachIndexed { index, item ->
                    val uploadCekin = TaskUploadTimeChange(
                        tanggal = item.tanggal,
                        jam = item.jam
                    )
                    timecanUploadList.add(uploadCekin)
                }

                val cal = Calendar.getInstance()
                val tgl = Converters.dateToStringTgl(cal.time)

//                cekinViewModel.getAllJawabanByStatus().observe(this, noteObserver3)

                cekinViewModel.getAllCekinByStatus().removeObservers(this)

                fakegpsViewModel.getAllFakegps(tgl).observe(this, noteObserverFakegps)
            } else {
                countTimeChange++
                if (countTimeChange == 2) {

                    val cal = Calendar.getInstance()
                    val tgl = Converters.dateToStringTgl(cal.time)

//                    cekinViewModel.getAllJawabanByStatus().observe(this, noteObserver3)

                    cekinViewModel.getAllCekinByStatus().removeObservers(this)

                    fakegpsViewModel.getAllFakegps(tgl).observe(this, noteObserverFakegps)
                }
            }
        }
    }

    private val noteObserverFakegps = Observer<PagedList<FakegpsEntity>> { cekinList ->
        if (cekinList != null) {
            if (cekinList.size > 0) {
                cekinList.forEachIndexed { index, item ->
                    val uploadCekin = TaskUploadFakeGps(
                        tanggal = item.tanggal,
                        jam = item.jam,
                        lat = item.lat,
                        lng = item.lon
                    )
                    fakegpsUploadList.add(uploadCekin)
                }

                cekinViewModel.getAllCekinByStatus().removeObservers(this)

                cekinViewModel.getAllJawabanByStatus().observe(this, noteObserver3)
            } else {
                countFakeGps++
                if (countFakeGps == 2) {

                    cekinViewModel.getAllCekinByStatus().removeObservers(this)

                    cekinViewModel.getAllJawabanByStatus().observe(this, noteObserver3)
                }
            }
        }
    }

    private fun doUpload(indexLast: Int) {
        if (!uploadImagesDialog.isShowing) {
            uploadImagesDialog.show()
        }
        val ketView = uploadImagesDialog.findViewById<TextView>(R.id.sending)

        val cal = Calendar.getInstance()
        val jam = Converters.dateToStringWkt(cal.time)
        val sizeData = cekinUploadListTaskRaw.size
        ketView?.text = jam + " Upload Data " + (indexLast+1) + "/" + sizeData

        run uploadfoto@{
            cekinUploadListTaskRaw.forEachIndexed { index, item->

                if (index >= indexLast) {
                    val uploadTask = TaskUploadTask(
                        id = item.id.toString(),
                        checkin_id = item.cekinId.toString(),
                        task_id = item.taskId.toString(),
                        tanggal = item.tanggal,
                        jam = item.jam,
                        lat = item.lat,
                        lng = item.lon,
                        jawaban = item.jawaban
                    )
                    cekinUploadListTask.add(uploadTask)

                    if (item.foto != "") {
                        if (item.foto_cloud.contains("http")) {
                            cekinUploadListTask[cekinUploadListTask.size - 1].foto =
                                item.foto_cloud
                        } else {
                            fotoCount++
                            try {
//                            viewModelScope.launch {
//                                uploadToCloudinary(
//                                    Uri.fromFile(File(item.foto)),
//                                    cekinUploadListTask.size - 1,
//                                    item.tipe, 0,
//                                    indexJawaban = item.id
//                                )
//                            }
                                uploadFoto1(
                                    item.foto,
                                    cekinUploadListTask.size - 1,
                                    item.tipe, 0,
                                    indexJawaban = item.id
                                )
                                return@uploadfoto
                            } catch (e: Exception) {
                                Toast.makeText(
                                    requireContext(),
                                    e.toString(),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    if (item.tipe == "6" ) {
                        if (item.foto_cloud.contains("http")) {
                            cekinUploadListTask[cekinUploadListTask.size - 1].jawaban =
                                item.foto_cloud
                        } else {
                            if (!item.isTanggal) {
                                fotoCount++
                                try {
//                            viewModelScope.launch {
//                                    uploadToCloudinary(
//                                        Uri.fromFile(File(item.jawaban)),
//                                        cekinUploadListTask.size - 1,
//                                        item.tipe, 0,
//                                        indexJawaban = item.id
//                                    )
//                            }

                                    uploadFoto1(
                                        item.jawaban,
                                        cekinUploadListTask.size - 1,
                                        item.tipe, 0,
                                        indexJawaban = item.id
                                    )
                                    return@uploadfoto
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        requireContext(),
                                        e.toString(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }

                    if (item.isTanggal) {
                        val catList: ArrayList<CatatanEntity> =
                            Converters.fromString(item.jawaban)
                        if (item.tipe == "6") {
                            catList.forEachIndexed { index1, cat ->
                                if (cat.catatan != "" && cat.foto_cloud1.contains("http")) {
                                    cat.catatan = cat.foto_cloud1
                                    val catListString =
                                        Converters.fromArrayList(catList)
                                    cekinUploadListTask[cekinUploadListTask.size - 1].jawaban =
                                        catListString
                                }
                                if (cat.catatan != "" && !cat.foto_cloud1.contains("http")) {
                                    fotoCount++
                                    try {
//                                        viewModelScope.launch {
//                                        uploadToCloudinary(
//                                            Uri.fromFile(File(cat.catatan)),
//                                            cekinUploadListTask.size - 1,
//                                            "12", index1,
//                                            indexJawaban = item.id
//                                        )
//                                        }

                                        uploadFoto1(
                                            cat.catatan,
                                            cekinUploadListTask.size - 1,
                                            "12", index1,
                                            indexJawaban = item.id
                                        )
                                        return@uploadfoto
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            requireContext(),
                                            e.toString(),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                        catList.forEachIndexed { index1, cat ->
                            if (cat.foto != "" && cat.foto_cloud.contains("http")) {
                                cat.foto = cat.foto_cloud
                                val catListString = Converters.fromArrayList(catList)
                                cekinUploadListTask[cekinUploadListTask.size - 1].jawaban =
                                    catListString
                            }
                            if (cat.foto != "" && !cat.foto_cloud.contains("http")) {
                                fotoCount++
                                try {
//                                    viewModelScope.launch {
//                                    uploadToCloudinary(
//                                        Uri.fromFile(File(cat.foto)),
//                                        cekinUploadListTask.size - 1,
//                                        "11", index1,
//                                        indexJawaban = item.id
//                                    )
//                                    }
                                    uploadFoto1(
                                        cat.foto,
                                        cekinUploadListTask.size - 1,
                                        "11", index1,
                                        indexJawaban = item.id
                                    )
                                    return@uploadfoto
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        requireContext(),
                                        e.toString(),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                }
            }
        }
        doRequest()
    }

    private fun doRequest() {
        if (fotoCount == uploadedFoto && !isUploadingImages && !isUploadingData) {
            isUploadingData = true
            isLastJawaban = true

            val sharedPref = requireActivity().getSharedPreferences(
                getString(R.string.preference_login), Context.MODE_PRIVATE
            )
            val token = sharedPref.getString("token", "")
//                        val taskUploadRequest = TaskUploadRequest()
            val taskUploadRequest =
                TaskUploadRequest(
                    TaskUploadData(
                        cekinUploadList,
                        cekinUploadListTask,
                        timecanUploadList,
                        fakegpsUploadList,
                        taskUploadPhone
                    )
                )
            if (token != null) {
                uploadViewModel.setToken(token)
            }
            uploadViewModel.setUploadReq(taskUploadRequest)

            if (token != null) {
                ApiNetworkReal.service.postUploadAsync(token, taskUploadRequest).enqueue(object :
                    Callback<TaskUploadResponse> {
                    override fun onResponse(
                        call: Call<TaskUploadResponse>,
                        response: Response<TaskUploadResponse>
                    ) {
                        response.body().let {
                            if (it != null) {
                                timeEnd = Calendar.getInstance().timeInMillis
                                signInDialog.cancel()
                                uploadImagesDialog.cancel()
                                binding.btnKirim.isEnabled = true

                                if (it.status == "SUKSES") {
                                    initDialogSukses(it.message[0].title, it.message[0].description)
                                } else {
                                    initDialogGagal(it.message[0].title, it.message[0].description)
                                }

                                if (it.status == "SUKSES") {
                                    for (item in cekinUploadList) {
                                        cekinViewModel.updateStatus("Terkirim", item.id.toInt())
                                    }
                                    for (item in cekinUploadListTask) {
                                        cekinViewModel.updateStatusJawaban(
                                            "Terkirim",
                                            item.id.toInt()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    override fun onFailure(call: Call<TaskUploadResponse>, t: Throwable) {
                        signInDialog.cancel()
                        uploadImagesDialog.cancel()
                        binding.btnKirim.isEnabled = true

                        initDialogGagal("Informasi", t.message.toString())

                    }

                })
            }
        }
    }

    private val noteObserver3 = Observer<PagedList<JawabanEntity>> { taskList ->

        if (taskList != null) {
            if (taskList.size > 0) {

                cekinViewModel.getAllCekinByStatus().removeObservers(this)

                taskListCount++
                Log.d("tasklistcount", taskListCount.toString())
                if (taskListCount == 1) {
                    Log.d("fotoupload", "read db")

                    taskList.forEachIndexed { index, item ->
                        if (cekinIdUploadList.contains(item.cekinId)) {
                            cekinUploadListTaskRaw.add(item)

                        }
                    }

                    doUpload(0)

                    for (item in cekinUploadList) {
                        cekinViewModel.updateStatus("Sedang dikirim", item.id.toInt())
                    }

                    for (item in cekinUploadListTaskRaw) {
                        cekinViewModel.updateStatusJawaban("Sedang dikirim", item.id)
                    }


                }
            } else {
//                taskListCount--
            }
        } else {
            countTask++
            if (countTask == 2) {


                cekinViewModel.getAllCekinByStatus().removeObservers(this)
                uploadViewModel.upload.removeObservers(this)

                signInDialog.cancel()
            }
        }
    }

    private fun updateApk() {

        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )

        val appVersi = sharedPref.getInt("app_versi", 0)
        val appLink = sharedPref.getString("app_link", "")
        val verNow = BuildConfig.VERSION_CODE

        if (verNow < appVersi) {
            val infoDialog = AlertDialog.Builder(requireContext())
                .setMessage("Anda perlu update aplikasi")
                .setPositiveButton("OK", { dialog, i ->
                    val intent = Intent(Intent.ACTION_VIEW)
                    intent.setData(Uri.parse(appLink))
                    startActivity(intent)
                })
                .setNegativeButton("Batal", { dialog, i ->

                })
                .setCancelable(false)
                .create()
            infoDialog.show()
        } else {
            val infoDialog = AlertDialog.Builder(requireContext())
                .setMessage("Aplikasi sudah ter-update")
                .setPositiveButton("OK", { dialog, i ->
                })
                .setCancelable(false)
                .create()
//            infoDialog.show()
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

        val timeUpload = timeEnd - timeStart
        val sec = timeUpload/1000 as Int
        val min = sec.div(60)
        val secs = sec.rem(60)
        labelLanjutkan.text = info
        labelDesc.text = desc + "\n Waktu kirim " + min + " menit " + secs + " detik"

        val dialogLanjut = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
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

        val dialogLanjut = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
        }
    }

    private fun uploadFoto1(
        photoPathData: String,
        index: Int,
        tipe: String,
        index1: Int,
        indexJawaban: Int) {

        val cal = Calendar.getInstance().time
        val tgl = Converters.dateToString(cal)

        val photoFile = File(photoPathData)
        val type = "image/*"
        val bitmap = BitmapFactory.decodeFile(photoPathData)

        viewModelScope.launch {

//            val out: FileOutputStream = FileOutputStream(photoPathData)
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//                bitmap.compress(
//                    Bitmap.CompressFormat.WEBP_LOSSLESS, // or WEBP_LOSSY
//                    100,out)
//            } else {
//                bitmap.compress(Bitmap.CompressFormat.WEBP,100,out)
//            }

            val compressedImageFile = Compressor.compress(requireContext(), photoFile) {
                quality(80)
//                format(Bitmap.CompressFormat.WEBP)
            }
            val size = compressedImageFile.length() / 1024
            Log.d("size", size.toString())
            val requestFile: RequestBody = RequestBody.create(
                MediaType.parse(type),
                compressedImageFile
            )
            val fileFoto = MultipartBody.Part.createFormData(
                "foto",
                photoPathData,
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

                    if (fid != "") {
                        Log.d("fotoupload", "ok")
                        Log.d("cloudcoba", fid)
                        isUploadingImages = false


                        if (tipe == "6") {
                            cekinUploadListTask[index].jawaban = fid
                            cekinViewModel.updateFotoCloudJawaban(
                                fid,
                                indexJawaban
                            )
                        } else if (tipe == "11") {
                            val catList: ArrayList<CatatanEntity> =
                                Converters.fromString(cekinUploadListTask[index].jawaban)
                            catList[index1].foto_cloud = fid
                            var catListString = Converters.fromArrayList(catList)
                            cekinViewModel.updateJawaban(catListString, indexJawaban)
                            catList[index1].foto = fid
                            catListString = Converters.fromArrayList(catList)
                            cekinUploadListTask[index].jawaban = catListString
                        } else if (tipe == "12") {
                            val catList: ArrayList<CatatanEntity> =
                                Converters.fromString(cekinUploadListTask[index].jawaban)
                            catList[index1].foto_cloud1 = fid
                            var catListString = Converters.fromArrayList(catList)
                            cekinViewModel.updateJawaban(catListString, indexJawaban)
                            catList[index1].catatan = fid
                            catListString = Converters.fromArrayList(catList)
                            cekinUploadListTask[index].jawaban = catListString
                        } else {
                            cekinUploadListTask[index].foto = fid
                            cekinViewModel.updateFotoCloudJawaban(
                                fid,
                                indexJawaban
                            )
                        }

                        uploadedFoto++


                        doUpload(index + 1)
                    } else {
                        Log.d("fotoupload", "Upload  foto gagal")
                        Toast.makeText(requireContext(), "Upload  foto gagal", Toast.LENGTH_SHORT).show()

                        signInDialog.cancel()
                        uploadImagesDialog.cancel()
                        binding.btnKirim.isEnabled = true

                        initDialogGagal("Informasi", "Upload foto gagal")
                    }
                }

                override fun onFailure(
                    call: Call<AbsensiUploadResponse>,
                    error: Throwable
                ) {
                    Log.d("fotoupload", error.toString() + error!!.message.toString())
                    Toast.makeText(requireContext(), error.toString(), Toast.LENGTH_SHORT).show()

                    signInDialog.cancel()
                    uploadImagesDialog.cancel()
                    binding.btnKirim.isEnabled = true

                    initDialogGagal("Informasi", "Upload foto gagal")
                }
            })
        }


    }

    private fun uploadToCloudinary(
        photoUri: Uri,
        index: Int,
        tipe: String,
        index1: Int,
        indexJawaban: Int
    ) {

        isUploadingImages = true

//        Toast.makeText(this@DashboardActivity, "Upload Images", Toast.LENGTH_SHORT).show()
//        if (signInDialog.isShowing) {
//            signInDialog.cancel()
//        }


//        var rotatedBitmap: Bitmap? = null
//
//        try {
//            val bitmap = MediaStore.Images.Media.getBitmap(
//                contentResolver, photoUri
//            )
//            val exifInterface = ExifInterface(getRealPathFromUri(photoUri, this)!!)
//            val orientation = exifInterface.getAttributeInt(
//                ExifInterface.TAG_ORIENTATION,
//                ExifInterface.ORIENTATION_UNDEFINED
//            )
//            rotatedBitmap = when (orientation) {
//                ExifInterface.ORIENTATION_ROTATE_90 -> rotateImage(bitmap, 90f)
//                ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(bitmap, 180f)
//                ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(bitmap, 270f)
//                ExifInterface.ORIENTATION_NORMAL -> bitmap
//                else -> bitmap
//            }
//        } catch (e: IOException) {
//            e.printStackTrace()
//            Toast.makeText(this@DashboardActivity, e.toString(), Toast.LENGTH_SHORT).show()
//        }
//
//        val stream = ByteArrayOutputStream()
//        rotatedBitmap!!.compress(Bitmap.CompressFormat.JPEG, 70, stream)
//        val byteArray = stream.toByteArray()
//        rotatedBitmap.recycle()

//        val compressedImageFile = Compressor.compress(this, File(photoUri.path.toString()))
//
//        val size1 = File(photoUri.path.toString()).length()
//        val size = compressedImageFile.length()
//        Log.d("fotoupload", size.toString())



        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )

        try {
            if (!isMMInitialized) {
                val config = HashMap<String, String>()
                config["cloud_name"] = sharedPref.getString("cloud_name", "").toString()
                config["api_key"] = sharedPref.getString("api_key", "").toString()
//                config["api_key"] = "xxxxxxx"
                config["api_secret"] = sharedPref.getString("api_secret", "").toString()
                MediaManager.init(requireContext(), config)
                isMMInitialized = true
            }

        } catch (e: java.lang.Exception) {
            Log.d("fotoupload", e.message.toString())
//            Toast.makeText(this@DashboardActivity, e.toString(), Toast.LENGTH_SHORT).show()
        }

        Log.d("fotoupload", "send")
        MediaManager.get().upload(photoUri).callback(object : UploadCallback {
            override fun onStart(requestId: String?) {
                Log.d("fotoupload", "start")
                Log.d("cloudcoba", requestId.toString())
            }

            override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
//                Log.d("cloudcoba", totalBytes.toString())
            }

            override fun onSuccess(requestId: String?, resultData: MutableMap<Any?, Any?>?) {

                Log.d("fotoupload", "ok")
                Log.d("cloudcoba", resultData.toString())
                isUploadingImages = false

//                Toast.makeText(
//                    this@DashboardActivity,
//                    index.toString(),
//                    Toast.LENGTH_SHORT
//                ).show()

                if (tipe == "6") {
                    cekinUploadListTask[index].jawaban = resultData?.get("url").toString()
                    cekinViewModel.updateFotoCloudJawaban(
                        resultData?.get("url").toString(),
                        indexJawaban
                    )
//                    Toast.makeText(
//                        this@DashboardActivity,
//                        cekinUploadListTask[index].jawaban,
//                        Toast.LENGTH_SHORT
//                    ).show()
                } else if (tipe == "11") {
                    val catList: ArrayList<CatatanEntity> =
                        Converters.fromString(cekinUploadListTask[index].jawaban)
                    catList[index1].foto_cloud = resultData?.get("url").toString()
                    var catListString = Converters.fromArrayList(catList)
                    cekinViewModel.updateJawaban(catListString, indexJawaban)
                    catList[index1].foto = resultData?.get("url").toString()
                    catListString = Converters.fromArrayList(catList)
                    cekinUploadListTask[index].jawaban = catListString
//                    Toast.makeText(
//                        this@DashboardActivity,
//                        resultData?.get("url").toString(),
//                        Toast.LENGTH_SHORT
//                    ).show()
                } else if (tipe == "12") {
                    val catList: ArrayList<CatatanEntity> =
                        Converters.fromString(cekinUploadListTask[index].jawaban)
                    catList[index1].foto_cloud1 = resultData?.get("url").toString()
                    var catListString = Converters.fromArrayList(catList)
                    cekinViewModel.updateJawaban(catListString, indexJawaban)
                    catList[index1].catatan = resultData?.get("url").toString()
                    catListString = Converters.fromArrayList(catList)
                    cekinUploadListTask[index].jawaban = catListString
//                    Toast.makeText(
//                        this@DashboardActivity,
//                        resultData?.get("url").toString(),
//                        Toast.LENGTH_SHORT
//                    ).show()
                } else {
                    cekinUploadListTask[index].foto = resultData?.get("url").toString()
                    cekinViewModel.updateFotoCloudJawaban(
                        resultData?.get("url").toString(),
                        indexJawaban
                    )
//                    Toast.makeText(
//                        this@DashboardActivity,
//                        cekinUploadListTask[index].foto,
//                        Toast.LENGTH_SHORT
//                    ).show()
                }

                uploadedFoto++

//                taskListCount = 0
//                countTask = 0
//                cekinUploadListTask = ArrayList()

//                Thread.sleep(10_000)

                doUpload(index+1)

            }


            override fun onError(requestId: String?, error: ErrorInfo?) {
                Log.d("fotoupload", error.toString() + error!!.description.toString())
                Toast.makeText(requireContext(), error.toString(), Toast.LENGTH_SHORT).show()

                signInDialog.cancel()
                uploadImagesDialog.cancel()
                binding.btnKirim.isEnabled = true

                initDialogGagal("Informasi", "Upload foto gagal")
            }

            override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                Log.d("fotoupload", error.toString() + error!!.description.toString())
                Toast.makeText(requireContext(), error.toString(), Toast.LENGTH_SHORT).show()

                signInDialog.cancel()
                uploadImagesDialog.cancel()
                binding.btnKirim.isEnabled = true

                initDialogGagal("Informasi", "Upload foto gagal")
            }

        })
//            .preprocess(
//                ImagePreprocessChain().saveWith(
//                    BitmapEncoder(
//                        BitmapEncoder.Format.JPEG,
//                        50
//                    )
//                )
//            )
            .dispatch(requireContext())
    }

    private fun rotateImage(source: Bitmap, angle: Float): Bitmap? {
        val matrix = Matrix()
        matrix.postRotate(angle)
        return Bitmap.createBitmap(
            source, 0, 0, source.width, source.height,
            matrix, true
        )
    }

    private fun getRealPathFromUri(imageUri: Uri, activity: Activity): String? {
        val cursor = activity.contentResolver.query(imageUri, null, null, null, null)
        return if (cursor == null) {
            imageUri.path
        } else {
            cursor.moveToFirst()
            val idx = cursor.getColumnIndex(MediaStore.Images.ImageColumns.DATA)
            cursor.getString(idx)
        }
    }
}