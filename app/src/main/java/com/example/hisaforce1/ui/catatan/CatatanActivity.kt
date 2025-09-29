package com.example.hisaforce1.ui.catatan

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.hisaforce1.databinding.ActivityCatatanBinding
import com.example.hisaforce1.ui.task.TaskActivity

class CatatanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatatanBinding

    companion object {
        lateinit var adapter: CatatanAdapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCatatanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initActionBar()
        initRvCatatan()
    }

    private fun initActionBar() {
        supportActionBar?.title = "Lihat Data"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    fun initRvCatatan() {
        adapter = CatatanAdapter(TaskActivity.catatanList)
        binding.rvCatatan.adapter = adapter
    }


}