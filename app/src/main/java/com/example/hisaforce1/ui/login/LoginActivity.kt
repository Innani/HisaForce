package com.example.hisaforce1.ui.login

import android.Manifest
import android.accounts.AccountManager
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.chinalwb.slidetoconfirmlib.ISlideListener
import com.chinalwb.slidetoconfirmlib.SlideToConfirm
import com.example.hisaforce1.BuildConfig
import com.example.hisaforce1.R
import com.example.hisaforce1.data.remote.request.OtpRequest
import com.example.hisaforce1.data.remote.request.OtpRequestPhone
import com.example.hisaforce1.databinding.ActivityLoginBinding
import com.example.hisaforce1.ui.otp.OtpActivity
import com.example.hisaforce1.viewmodel.OtpViewModelFactory
import com.example.hisaforce1.vo.Status
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import java.util.regex.Pattern


class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private lateinit var loginViewModel: LoginViewModel

    private lateinit var hp: String

    private var otpRequestPhone: OtpRequestPhone = OtpRequestPhone()
    
    private var deviceId: String = ""
    private var deviceModel: String = ""
    private var deviceUser: String = ""
    private var deviceProduct: String = ""
    private var deviceHardware: String = ""
    private var deviceBrand: String = ""
    private var deviceRelease: String = ""
    private var deviceSdk: String = ""
    private var deviceEmail: String = ""

    private val REQUIRED_PERMISSIONS =
        arrayOf(Manifest.permission.GET_ACCOUNTS)
    private val REQUEST_ACCOUNTS_CODE_PERMISSIONS = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initWa()
        initViewModel()
        initDataPhone()
        initBt()
        initBtHapus()
    }

    private fun initWa() {
        val sharedPref = getSharedPreferences(
            getString(R.string.preference_wa), Context.MODE_PRIVATE
        )

        binding.wa.setText(sharedPref.getString("nowa", "").toString())
    }

    private fun initBtHapus() {
        binding.btnHapus.setOnClickListener {
            val dialogView =
                layoutInflater.inflate(R.layout.dialog_hapus_data, null)

            val btHapus = dialogView.findViewById<SlideToConfirm>(R.id.slide_to_confirm)

            val dialogLanjut = AlertDialog.Builder(this)
                .setView(dialogView)
                .create()
            dialogLanjut.show()

            btHapus.setSlideListener(object : ISlideListener {
                override fun onSlideStart() {

                }

                override fun onSlideMove(percent: Float) {

                }

                override fun onSlideCancel() {

                }

                override fun onSlideDone() {
                    if (VERSION_CODES.KITKAT <= VERSION.SDK_INT) {
                        (getSystemService(ACTIVITY_SERVICE) as ActivityManager)
                            .clearApplicationUserData() // note: it has a return value!
                    } else {
                        try {
                            // clearing app data
                            val runtime = Runtime.getRuntime()
                            runtime.exec("pm clear com.example.hisaforce1")
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            })

        }
    }

    private fun initViewModel() {
        val factory = OtpViewModelFactory.getInstance(this)
        loginViewModel = ViewModelProvider(
            this,
            factory
        ).get(LoginViewModel::class.java)
    }

    private fun initDataPhone() {
//        val tm = baseContext.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID)
        deviceModel = android.os.Build.MODEL
        deviceUser = android.os.Build.USER
        deviceProduct = android.os.Build.PRODUCT
        deviceHardware = android.os.Build.HARDWARE
        deviceBrand = android.os.Build.BRAND
        deviceRelease = android.os.Build.VERSION.RELEASE
        deviceSdk = "" + android.os.Build.VERSION.SDK_INT


        otpRequestPhone = OtpRequestPhone()

        otpRequestPhone.device_id = deviceId
        otpRequestPhone.device_model = deviceModel
        otpRequestPhone.device_user = deviceUser
        otpRequestPhone.device_product = deviceProduct
        otpRequestPhone.device_hardware = deviceHardware
        otpRequestPhone.device_brand = deviceBrand
        otpRequestPhone.device_release = deviceRelease
        otpRequestPhone.device_sdk = deviceSdk

    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(
            baseContext, it
        ) == PackageManager.PERMISSION_GRANTED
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

    private fun getDevEmail() {
        val gmailPattern : Pattern = Patterns.EMAIL_ADDRESS
        val accounts = AccountManager.get(this).accounts
        for (account in accounts) {
            if (gmailPattern.matcher(account.name).matches()) {
                otpRequestPhone.device_email = account.name
            }
        }
    }

    private fun initDialogSukses() {
        val dialogView =
            layoutInflater.inflate(R.layout.dialog_hp, null)

        val btLanjut = dialogView.findViewById<Button>(R.id.bt_lanjutkan)
        val labelDesc =
            dialogView.findViewById<TextView>(R.id.label_desc)

        val desc = "device_id: " + deviceId + "\n" + "device_model: " + deviceModel
        labelDesc.text = desc

        val dialogLanjut = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()
        dialogLanjut.show()

        btLanjut.setOnClickListener {
            dialogLanjut.dismiss()
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, desc)
                type = "text/plain"
            }

            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }
    }

    private fun initBt() {
        binding.tvHelp.setOnClickListener {
            initDialogSukses()
        }

        binding.tvVersion.text = "versi aplikasi " + BuildConfig.VERSION_NAME

        if (binding.wa.text.length < 4) {
            binding.btnLogin.isEnabled = false
        } else {
            binding.btnLogin.isEnabled = true
        }

        binding.wa.doAfterTextChanged { it ->
            if (it != null) {
                if (it.length < 4) {
                    binding.btnLogin.isEnabled = false
                } else {
                    binding.btnLogin.isEnabled = true
                }
            }
        }

        binding.btnLogin.setOnClickListener {
            binding.btnLogin.isEnabled = false

            val signInDialog = AlertDialog.Builder(this)
                .setView(R.layout.my_progress_view)
                .setCancelable(false)
                .create()
            signInDialog.show()

            hp = binding.wa.text.toString()
            val otpReq = OtpRequest(hp = hp, phone = otpRequestPhone)
            loginViewModel.setOtpReq(otpReq)

            fun <T> LiveData<T>.observeOnce(lifecycleOwner: LifecycleOwner, observer: Observer<T>) {
                observe(lifecycleOwner, object : Observer<T> {
                    override fun onChanged(value: T) {
                        observer.onChanged(value)
                        removeObserver(this)
                    }
                })
            }

            loginViewModel.otp.observeOnce(this, Observer {
                it?.let {
                    signInDialog.dismiss()

                    val sharedPref = getSharedPreferences(
                        getString(R.string.preference_wa), Context.MODE_PRIVATE
                    )
                    with(sharedPref.edit()) {
                        putString("nowa", binding.wa.text.toString())
                        commit()
                    }

                    if (it.status == Status.SUCCESS || it.status == Status.ERROR) {
                        binding.btnLogin.isEnabled = true
                        if (it.data!!.status == "ERROR") {
                            val infoDialog = AlertDialog.Builder(this)
                                .setMessage(it.data!!.message[0].msg)
                                .setPositiveButton("OK", { dialog, i ->

                                })
                                .create()
                            infoDialog.show()
                        } else if (it.data!!.status == "SUKSES") {
                            binding.btnLogin.isEnabled = false
                            val infoDialog = AlertDialog.Builder(this)
                                .setMessage(it.data!!.message[0].msg)
                                .setPositiveButton("OK", { dialog, i ->
                                    val intent = Intent(this@LoginActivity, OtpActivity::class.java)
                                    intent.putExtra("hp", hp)
                                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                    startActivity(intent)
                                    finish()
                                })
                                .create()
                            infoDialog.show()
                        }
                    }
                }
            })
        }
    }

}