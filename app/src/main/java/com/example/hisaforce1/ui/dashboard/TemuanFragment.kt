package com.example.hisaforce1.ui.dashboard

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.CekinEntity
import com.example.hisaforce1.data.local.entity.TemuanEntity
import com.example.hisaforce1.data.local.entity.TemuanLokalEntity
import com.example.hisaforce1.data.remote.ApiNetworkReal
import com.example.hisaforce1.data.remote.request.TemuanTambahData
import com.example.hisaforce1.data.remote.request.TemuanTambahPhone
import com.example.hisaforce1.data.remote.request.TemuanTambahRequest
import com.example.hisaforce1.data.remote.response.AbsensiUploadResponse
import com.example.hisaforce1.data.remote.response.SessionResponse
import com.example.hisaforce1.data.remote.response.TemuanListMessage
import com.example.hisaforce1.data.remote.response.TemuanTambahResponse
import com.example.hisaforce1.databinding.FragmentTemuanBinding
import com.example.hisaforce1.ui.login.LoginActivity
import com.example.hisaforce1.ui.scanner.ScannerActivity
import com.example.hisaforce1.ui.scanner.ScannerTemuanActivity
import com.example.hisaforce1.ui.task.JawabanViewModel
import com.example.hisaforce1.viewmodel.OtpViewModelFactory
import com.example.hisaforce1.viewmodel.ViewModelFactory
import com.example.hisaforce1.vo.Status
import id.zelory.compressor.Compressor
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

class TemuanFragment : Fragment() {

    private var _binding: FragmentTemuanBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var temuanViewModel: TemuanViewModel
    private lateinit var temuanLokalViewModel: TemuanLokalViewModel

    private lateinit var temuanAdapter: TemuanAdapter
    private lateinit var temuanLokalAdapter: TemuanLokalAdapter

    private lateinit var temuanListViewModel: TemuanListViewModel
    private var isLokal = false

    private lateinit var signInDialog: AlertDialog

    private val viewModelJob = SupervisorJob()
    private val viewModelScope = CoroutineScope(viewModelJob + Dispatchers.Main)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentTemuanBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setUpList()
        initBt()
        initRefresh()
    }

    private fun initRefresh() {
        binding.swiperefresh.setOnRefreshListener {
            if (!isLokal) {
                refreshData()

            } else {
                binding.swiperefresh.isRefreshing = false
            }
        }
    }

    private fun refreshData() {
        val sharedPref = requireActivity().getSharedPreferences(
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
                            Intent(requireContext(), LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {

                        if (token != null) {
                            temuanListViewModel.setToken(token)
                        }

                        temuanListViewModel.temuanList.observe(requireActivity(), Observer {
                            it?.let {

                                binding.swiperefresh.isRefreshing = false
                                if (it.status == Status.SUCCESS) {

                                    if (it.data!!.status == "SUKSES") {
                                        temuanViewModel.deleteAll()
                                        val listTemuan: ArrayList<TemuanListMessage> = it.data.message

                                        for (item in listTemuan) {
                                            val temuanEntity = TemuanEntity(
                                                id = item.id.toInt(),
                                                gerai = item.gerai,
                                                foto = item.foto,
                                                keterangan = item.keterangan,
                                                komentar = item.komentar,
                                                tanggal = item.tanggal,
                                                waktu = item.jam,
                                                pengguna = item.pengguna,
                                                status = item.status
                                            )
                                            val temuanLokalEntity = TemuanLokalEntity(
                                                id = item.id.toInt(),
                                                gerai = item.gerai,
                                                foto = item.foto,
                                                keterangan = item.keterangan,
                                                komentar = item.komentar,
                                                tanggal = item.tanggal,
                                                waktu = item.jam,
                                                pengguna = item.pengguna,
                                                status = item.status
                                            )
                                            temuanViewModel.insert(temuanEntity)
                                            temuanAdapter.notifyDataSetChanged()
                                        }

                                    }
                                }
                            }
                        })
                    }
                }

                override fun onFailure(call: Call<SessionResponse>, t: Throwable) {
                    if (t.message.toString().contains("unexpected end of stream")) {
                        refreshData()
                    } else {
                        binding.swiperefresh.isRefreshing = false
                    }
                }
            })
        }

    }

    private fun initBt() {
        binding.btTambahTemuan.setOnClickListener {
            val intent = Intent(requireContext(), ScannerTemuanActivity::class.java)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }

        binding.btData.setOnClickListener {
            if (isLokal) {
                Toast.makeText(requireContext(), "mode ini menampilkan data yang tersimpan di server", Toast.LENGTH_LONG).show()

                binding.rvTemuanLokal.visibility = View.GONE
                binding.rvTemuan.visibility = View.VISIBLE

                isLokal = false
            } else {
                Toast.makeText(requireContext(), "mode ini menampilkan data yang tersimpan di perangkat Anda", Toast.LENGTH_LONG).show()

                binding.rvTemuanLokal.visibility = View.VISIBLE
                binding.rvTemuan.visibility = View.GONE

                isLokal = true
            }
        }
    }

    private fun setUpList() {

//        binding.rvTemuanLokal.visibility = View.GONE
        signInDialog = AlertDialog.Builder(requireContext())
            .setView(R.layout.my_progress_view)
            .setCancelable(false)
            .create()

        temuanLokalAdapter = TemuanLokalAdapter(TemuanLokalAdapter.OnClickListener { temuan ->
            if (temuan.status.contains("Gagal")) {
                val infoDialog = AlertDialog.Builder(requireContext())
                    .setMessage("Upload ulang data temuan ?")
                    .setPositiveButton("Ya", { dialog, i ->
                        uploadUlangTemuan(temuan)
                    })
                    .setNegativeButton("Tidak", { dialog, i ->

                    })
                    .create()
                infoDialog.show()
            }
        })
        binding.rvTemuanLokal.adapter = temuanLokalAdapter
        binding.rvTemuanLokal.scrollToPosition(0)

        temuanAdapter = TemuanAdapter(TemuanAdapter.OnClickListener { temuan ->
            val intent = Intent(requireContext(), TemuanDetailActivity::class.java)
            intent.putExtra("id", temuan.id)
            intent.putExtra("foto", temuan.foto)
            intent.putExtra("keterangan", temuan.keterangan)
            intent.putExtra("tanggal", temuan.tanggal)
            intent.putExtra("waktu", temuan.waktu)
            intent.putExtra("gerai", temuan.gerai)
            intent.putExtra("status", temuan.status)
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        })
        binding.rvTemuan.adapter = temuanAdapter
        binding.rvTemuan.scrollToPosition(0)

        temuanViewModel = obtainViewModelTemuan(requireActivity())
        temuanViewModel.getAllTemuan().observe(requireActivity(), temuanObserver)

        temuanLokalViewModel = obtainViewModelTemuanLokal(requireActivity())
        temuanLokalViewModel.getAllTemuanLokal().observe(requireActivity(), temuanLokalObserver)

        temuanListViewModel = obtainViewModelTemuanList(requireActivity())

        val sharedPref = requireActivity().getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val token = sharedPref.getString("token", "")

        if (token != null) {
            temuanListViewModel.setToken(token)
        }

        signInDialog.show()

        reloadData()


    }

    private fun reloadData() {
        try {
            val sharedPref = requireActivity().getSharedPreferences(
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
                                Intent(requireContext(), LoginActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                            requireActivity().finish()
                        } else {
                            temuanListViewModel.temuanList.observe(requireActivity(), Observer {
                                it?.let {

                                    signInDialog.cancel()
                                    if (it.status == Status.SUCCESS) {

                                        if (it.data!!.status == "SUKSES") {
                                            temuanViewModel.deleteAll()
                                            val listTemuan: ArrayList<TemuanListMessage> =
                                                it.data.message

                                            for (item in listTemuan) {
                                                val temuanEntity = TemuanEntity(
                                                    id = item.id.toInt(),
                                                    gerai = item.gerai,
                                                    foto = item.foto,
                                                    keterangan = item.keterangan,
                                                    komentar = item.komentar,
                                                    tanggal = item.tanggal,
                                                    waktu = item.jam,
                                                    pengguna = item.pengguna,
                                                    status = item.status
                                                )
                                                val temuanLokalEntity = TemuanLokalEntity(
                                                    id = item.id.toInt(),
                                                    gerai = item.gerai,
                                                    foto = item.foto,
                                                    keterangan = item.keterangan,
                                                    komentar = item.komentar,
                                                    tanggal = item.tanggal,
                                                    waktu = item.jam,
                                                    pengguna = item.pengguna,
                                                    status = item.status
                                                )
                                                temuanViewModel.insert(temuanEntity)
                                                temuanAdapter.notifyDataSetChanged()
                                            }

                                        }
                                    }
                                }
                            })
                        }
                    }

                    override fun onFailure(call: Call<SessionResponse>, t: Throwable) {
                        if (t.message.toString().contains("unexpected end of stream")) {
                            reloadData()
                        } else {
                            signInDialog.cancel()
                        }
                    }
                })
            }
        } catch (e: Exception) {
            Log.d("temuan", e.message.toString())
        }
    }

    private fun uploadUlangTemuan(temuan: TemuanLokalEntity) {

        signInDialog.show()

        val sharedPref = requireActivity().getSharedPreferences(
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
                            Intent(requireContext(), LoginActivity::class.java)
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                        startActivity(intent)
                        requireActivity().finish()
                    } else {
                        if (temuan.foto != "") {

                            val photoFile = File(temuan.foto)
                            val type = "image/*"

                            viewModelScope.launch {
                                val compressedImageFile =
                                    Compressor.compress(requireContext(), photoFile) {
                                        quality(80)
                                    }
//                    val size = compressedImageFile.length() / 1024
                                val requestFile: RequestBody = RequestBody.create(
                                    MediaType.parse(type),
                                    compressedImageFile
                                )
                                val fileFoto = MultipartBody.Part.createFormData(
                                    "foto",
                                    temuan.foto,
                                    requestFile
                                )

                                ApiNetworkReal.service.uploadAbsensiAsync(
                                    temuan.tanggal,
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

                                            val sharedPref = requireActivity().getSharedPreferences(
                                                getString(R.string.preference_login), Context.MODE_PRIVATE
                                            )
                                            val token = sharedPref.getString("token", "")

                                            val deviceId = Settings.Secure.getString(
                                                requireActivity().getContentResolver(),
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
                                                    gerai = temuan.gerai,
                                                    qrcode = temuan.qrcode,
                                                    keterangan = temuan.keterangan,
                                                    foto = fid,
                                                    tanggal = temuan.tanggal,
                                                    jam = temuan.waktu,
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

                                                                    temuanLokalViewModel.updateStatus(temuan.id, "Terkirim")
                                                                } else {
                                                                    initDialogGagal(
                                                                        it.message[0].title,
                                                                        it.message[0].description
                                                                    )

                                                                    temuanLokalViewModel.updateStatus(temuan.id, "Gagal kirim")

                                                                    signInDialog.cancel()
                                                                }

                                                            }
                                                        }
                                                    }

                                                    override fun onFailure(
                                                        call: Call<TemuanTambahResponse>,
                                                        t: Throwable
                                                    ) {
                                                        signInDialog.cancel()

                                                        temuanLokalViewModel.updateStatus(temuan.id, "Gagal kirim")

                                                        initDialogGagal("Informasi", t.message.toString())

                                                    }

                                                })
                                            }

                                        } else {
                                            Log.d("fotoupload", "Upload  foto gagal")
                                            Toast.makeText(
                                                requireContext(),
                                                "Upload  foto gagal",
                                                Toast.LENGTH_SHORT
                                            ).show()

                                            signInDialog.cancel()

                                            temuanLokalViewModel.updateStatus(temuan.id, "Gagal upload")

                                            initDialogGagal("Informasi", "Upload foto gagal")
                                        }
                                    }

                                    override fun onFailure(
                                        call: Call<AbsensiUploadResponse>,
                                        error: Throwable
                                    ) {
                                        Log.d("fotoupload", error.toString() + error!!.message.toString())
                                        Toast.makeText(
                                            requireContext(),
                                            error.toString(),
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        temuanLokalViewModel.updateStatus(temuan.id, "Gagal upload")

                                        signInDialog.cancel()

                                        initDialogGagal("Informasi", "Upload foto gagal")
                                    }
                                })
                            }
                        } else {
                            val sharedPref = requireActivity().getSharedPreferences(
                                getString(R.string.preference_login), Context.MODE_PRIVATE
                            )
                            val token = sharedPref.getString("token", "")

                            val deviceId = Settings.Secure.getString(
                                requireActivity().getContentResolver(),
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
                                    gerai = temuan.gerai,
                                    qrcode = temuan.qrcode,
                                    keterangan = temuan.keterangan,
                                    foto = temuan.foto,
                                    tanggal = temuan.tanggal,
                                    jam = temuan.waktu,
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

                                                    temuanLokalViewModel.updateStatus(temuan.id, "Terkirim")
                                                } else {
                                                    initDialogGagal(
                                                        it.message[0].title,
                                                        it.message[0].description
                                                    )
                                                    signInDialog.cancel()

                                                    temuanLokalViewModel.updateStatus(temuan.id, "Gagal kirim")
                                                }

                                            }
                                        }
                                    }

                                    override fun onFailure(
                                        call: Call<TemuanTambahResponse>,
                                        t: Throwable
                                    ) {
                                        signInDialog.cancel()

                                        initDialogGagal("Informasi", t.message.toString())

                                        temuanLokalViewModel.updateStatus(temuan.id, "Gagal kirim")

                                    }

                                })
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<SessionResponse>, t: Throwable) {
                    if (t.message.toString().contains("unexpected end of stream")) {
                        uploadUlangTemuan(temuan)
                    } else {
                        signInDialog.cancel()

                        initDialogGagal("Informasi", t.message.toString())

                        temuanLokalViewModel.updateStatus(temuan.id, "Gagal kirim")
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

        val dialogLanjut = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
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
            .setCancelable(false)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()

        }
    }

    private fun obtainViewModelTemuan(activity: FragmentActivity): TemuanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TemuanViewModel::class.java]
    }

    private fun obtainViewModelTemuanLokal(activity: FragmentActivity): TemuanLokalViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TemuanLokalViewModel::class.java]
    }

    private fun obtainViewModelTemuanList(activity: FragmentActivity): TemuanListViewModel {
//        val factory = ViewModelFactory.getInstance(activity.application)
        val factory1 = OtpViewModelFactory.getInstance(requireContext())
        return ViewModelProvider(activity, factory1)[TemuanListViewModel::class.java]
    }

    private val temuanObserver = Observer<PagedList<TemuanEntity>> { temuanList ->
        if (temuanList != null) {
            temuanAdapter.submitList(temuanList)

        }
    }

    private val temuanLokalObserver = Observer<PagedList<TemuanLokalEntity>> { temuanList ->
        if (temuanList != null) {
            temuanLokalAdapter.submitList(temuanList)

        }
    }

}