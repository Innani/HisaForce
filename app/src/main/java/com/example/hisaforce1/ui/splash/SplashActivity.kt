package com.example.hisaforce1.ui.splash

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.hisaforce1.R
import com.example.hisaforce1.data.remote.ApiNetworkBaseURL
import com.example.hisaforce1.databinding.ActivitySplashScreenBinding
import com.example.hisaforce1.ui.dashboard.DashboardActivity
import com.example.hisaforce1.ui.login.LoginActivity
import com.example.hisaforce1.utils.UrlList
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SplashActivity : AppCompatActivity() {

    private var _binding: ActivitySplashScreenBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        _binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        val sharedPref = getSharedPreferences(
            getString(R.string.preference_id_key), Context.MODE_PRIVATE
        )

        if (sharedPref!!.contains("base_url")) {
            UrlList.BASE_URL = sharedPref.getString("base_url", "").toString()
        }

        ApiNetworkBaseURL.instance.getBaseUrl().enqueue(object: Callback<String> {
            override fun onResponse(call: Call<String>, response: Response<String>) {
                response.body().let {
                    if (it != null) {
                        UrlList.BASE_URL = it

                        with(sharedPref.edit()) {
                            putString("base_url", it)
                            commit()
                        }
                    }
                }
//                Toast.makeText(applicationContext, UrlList.BASE_URL, Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(call: Call<String>, t: Throwable) {
//                Toast.makeText(applicationContext, t.message, Toast.LENGTH_SHORT).show()
            }

        })

        binding.logo.alpha = 0f
        binding.logo.animate().setDuration(3000).alpha(1f).withEndAction {

            val sharedPref = getSharedPreferences(
                getString(R.string.preference_login), Context.MODE_PRIVATE
            )

            if (!sharedPref!!.contains("status")) {
                val showLogo = Intent (this, LoginActivity::class.java)
                startActivity(showLogo)
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                finish()

            } else {
                val status = sharedPref.getBoolean("status", false)
                if (status) {
                    val showLogo = Intent (this, DashboardActivity::class.java).putExtra("tab", "kunjungan")
                    startActivity(showLogo)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                } else {
                    val showLogo = Intent (this, LoginActivity::class.java)
                    startActivity(showLogo)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                }
            }

        }

    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}