package com.example.hisaforce1.ui.jawaban

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.example.hisaforce1.data.local.entity.JawabanEntity
import com.example.hisaforce1.data.local.entity.KategoriEntity
import com.example.hisaforce1.databinding.ActivityJawabanBinding
import com.example.hisaforce1.ui.dashboard.DashboardActivity
import com.example.hisaforce1.ui.kategori.KategoriViewModel
import com.example.hisaforce1.ui.task.JawabanViewModel
import com.example.hisaforce1.viewmodel.ViewModelFactory

class JawabanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJawabanBinding
    private lateinit var jawabanAdapter: JawabanAdapter
    private lateinit var jawabanViewModel: JawabanViewModel

    private var cekinId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJawabanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initActionBar()
        setUpList()
    }

    private fun initActionBar() {
        supportActionBar?.title = "Gerai Checkin Detail"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        cekinId = intent.extras!!.getInt("cekin_id")
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun setUpList() {
        jawabanAdapter = JawabanAdapter()
        binding.rvJawaban.adapter = jawabanAdapter

        jawabanViewModel = obtainViewModel(this)
        jawabanViewModel.getAllJawaban(cekinId).observe(this, noteObserver)
    }

    private fun obtainViewModel(activity: FragmentActivity): JawabanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[JawabanViewModel::class.java]
    }

    private val noteObserver = Observer<PagedList<JawabanEntity>> { jawabanList ->
        if (jawabanList != null) {
            jawabanAdapter.submitList(jawabanList)
        }
    }

}