package com.example.hisaforce1.ui.otp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.example.numpad.NumPadClick
import com.example.hisaforce1.BuildConfig
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.GeraiEntity
import com.example.hisaforce1.data.local.entity.KategoriEntity
import com.example.hisaforce1.data.local.entity.TaskEntity
import com.example.hisaforce1.data.remote.request.OtpRequest
import com.example.hisaforce1.data.remote.request.ValidasiRequest
import com.example.hisaforce1.databinding.ActivityOtpBinding
import com.example.hisaforce1.ui.dashboard.DashboardActivity
import com.example.hisaforce1.ui.kategori.KategoriViewModel
import com.example.hisaforce1.ui.kategori.TaskViewModel
import com.example.hisaforce1.ui.login.LoginViewModel
import com.example.hisaforce1.ui.scanner.GeraiViewModel
import com.example.hisaforce1.utils.Converters
import com.example.hisaforce1.viewmodel.OtpViewModelFactory
import com.example.hisaforce1.viewmodel.ViewModelFactory
import com.example.hisaforce1.vo.Status
import java.util.*
import kotlin.collections.ArrayList

class OtpActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpBinding
    
    private lateinit var geraiViewModel: GeraiViewModel
    private lateinit var otpViewModel: OtpViewModel

    private lateinit var kategoriViewModel: KategoriViewModel
    private lateinit var taskViewModel: TaskViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initNumPad()
        initBt()
        
        initViewModel()
    }

    private fun initViewModel() {
        geraiViewModel = obtainViewModel(this)
        kategoriViewModel = obtainViewModelKat(this)
        taskViewModel = obtainViewModelTask(this)

//        geraiViewModel.insert(GeraiEntity(id = 1, kodeQr = "123", nama = "Pejuang"))
//        geraiViewModel.insert(GeraiEntity(id = 2, kodeQr = "456", nama = "Ruko Arana"))
//        geraiViewModel.insert(GeraiEntity(id = 3, kodeQr = "789", nama = "Aralia"))

        val factory = OtpViewModelFactory.getInstance(this)
        otpViewModel = ViewModelProvider(
            this,
            factory
        ).get(OtpViewModel::class.java)
    }

    private fun obtainViewModel(activity: FragmentActivity): GeraiViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[GeraiViewModel::class.java]
    }

    private fun obtainViewModelKat(activity: FragmentActivity): KategoriViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[KategoriViewModel::class.java]
    }

    private fun obtainViewModelTask(activity: FragmentActivity): TaskViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TaskViewModel::class.java]
    }

    private fun initNumPad() {
        binding.numPad.setOnNumPadClickListener(NumPadClick { numbers ->
            val sb = StringBuilder()
            for (i in 0 until numbers.size) {
                val num = numbers[i]
                sb.append(num)
            }
            val otpResult = sb.toString()
            binding.OTPCode.setText(otpResult)
        })
    }

    private fun initBt() {
        val hp = intent.extras!!.getString("hp", "")
        binding.tvSubTitle1.text = "Masukkan kode OTP yang telah dikirim ke nomor " + hp

        binding.btnValidation.isEnabled = false

        binding.OTPCode.doAfterTextChanged { it ->
            if (binding.OTPCode.text!!.length < 6) {
                binding.btnValidation.isEnabled = false
            } else {
                binding.btnValidation.isEnabled = true
            }
        }

        binding.btnValidation.setOnClickListener {

            binding.btnValidation.isEnabled = false

            val signInDialog = AlertDialog.Builder(this)
                .setView(R.layout.my_progress_view)
                .setCancelable(false)
                .create()
            signInDialog.show()

            val versiApp = BuildConfig.VERSION_CODE
            val otp = binding.OTPCode.text.toString()

            val otpReq = ValidasiRequest(hp = hp, otp = otp, versi_app = versiApp)
            otpViewModel.setValidasiReq(otpReq)

            fun <T> LiveData<T>.observeOnce(lifecycleOwner: LifecycleOwner, observer: Observer<T>) {
                observe(lifecycleOwner, object : Observer<T> {
                    override fun onChanged(value: T) {
                        observer.onChanged(value)
                        removeObserver(this)
                    }
                })
            }

            otpViewModel.validasi.observeOnce(this, Observer {
                it?.let {
                    signInDialog.dismiss()

                    if (it.status == Status.SUCCESS || it.status == Status.ERROR) {
                        binding.btnValidation.isEnabled = true
                        if (it.data!!.status == "ERROR") {
                            binding.btnValidation.isEnabled = true

                            val infoDialog = AlertDialog.Builder(this)
                                .setMessage(it.data!!.message[0].msg)
                                .setPositiveButton("OK", { dialog, i ->

                                })
                                .create()
                            infoDialog.show()
                        } else if (it.data!!.status == "SUKSES") {

                            binding.btnValidation.isEnabled = false

                            val sharedPref = getSharedPreferences(
                                getString(R.string.preference_login), Context.MODE_PRIVATE
                            )

                            val varCloud = it.data!!.message[0].cloudinary
                            val appData = it.data!!.message[0].app
                            val limit = it.data!!.message[0].limit.max_checkin

                            val cal = Calendar.getInstance()
                            val tgl = Converters.dateToStringTgl(cal.time)

                            with(sharedPref.edit()) {
                                putBoolean("status", true)
                                putString("cloud_name", varCloud.cloud_name)
                                putString("api_key", varCloud.api_key)
                                putString("api_secret", varCloud.api_secret)
                                putInt("app_versi", appData.versi)
                                putString("app_link", appData.link)
                                putInt("limit", limit)
                                putString("timezone", it.data!!.message[0].timezone)
                                putString("toleransi_menit", it.data!!.message[0].toleransi_menit)
                                putString("token", it.data!!.message[0].token)
                                putString("hp", hp)
                                putString("otp", otp)
                                putString("tgl", tgl)
                                putBoolean("cat_done", it.data!!.message[0].all_completed)
                                putBoolean("temuan", appData.menu.temuan)
                                commit()
                            }

                            val geraiList = it.data!!.message[0].gerai
                            geraiViewModel.deleteAll()
                            for (item in geraiList) {
                                val listKategori = item.kategori
                                val listKategoriId = ArrayList<Int>()
                                for (kat in listKategori) {
                                    listKategoriId.add(kat.id.toInt())
                                }
//                                listKategoriId.add(57)
//                                listKategoriId.add(72)

                                val geraiEntity = GeraiEntity(
                                    kodeQr = item.qrcode,
                                    nama = item.nama,
                                    lat = item.lat.toDouble(),
                                    lon = item.lng.toDouble(),
                                    kategori = Converters.fromArrayIntToString(listKategoriId)
                                )
                                geraiViewModel.insert(geraiEntity)
                            }

                            val katList = it.data!!.message[0].kategori
                            kategoriViewModel.deleteAll()
                            for (item in katList) {
                                val kategoriEntity = KategoriEntity(
                                    id = item.id.toInt(),
                                    kategori = item.kategori,
                                    no_urut = item.no_urut
                                )
                                kategoriViewModel.insert(kategoriEntity)
                            }

                            val taskList = it.data!!.message[0].task
                            taskViewModel.deleteAll()
                            for (item in taskList) {
                                val taskEntity = TaskEntity(
                                    id = item.id.toInt(),
                                    kategoriId = item.kategori_id.toInt(),
                                    perintah = item.perintah,
                                    tipe = item.tipe,
//                                    tipe = "6",
                                    nomorUrut = item.nomor_urut.toInt()
                                )
                                if (item.tanggal == "dynamic") {
                                    taskEntity.isTanggal = true
                                } else {
                                    taskEntity.isTanggal = false
                                }
                                if (item.foto == "required") {
                                    taskEntity.isFoto = true
                                } else {
                                    taskEntity.isFoto = false
                                }
                                try {
                                    taskEntity.pilihan = Converters.fromArrayList1(item.pilihan)
//                                    taskEntity.pilihan = "[\"bagus\",\"jelek\"]"
                                } catch (e: Exception) {

                                }
                                taskViewModel.insert(taskEntity)
                            }

                            val intent = Intent(this, DashboardActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                            Toast.makeText(this, it.data.message[0].msg, Toast.LENGTH_LONG)
                                .show() //nanti dihapus
                            intent.putExtra("tab", "kunjungan")
                            startActivity(intent)
                            finish()
                        }
                    }
                }
            })
        }
    }
}