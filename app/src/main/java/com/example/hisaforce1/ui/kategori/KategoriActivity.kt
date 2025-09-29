package com.example.hisaforce1.ui.kategori

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.paging.PagedList
import com.chinalwb.slidetoconfirmlib.ISlideListener
import com.chinalwb.slidetoconfirmlib.SlideToConfirm
import com.example.hisaforce1.R
import com.example.hisaforce1.data.local.entity.KategoriEntity
import com.example.hisaforce1.data.local.entity.TaskEntity
import com.example.hisaforce1.databinding.ActivityKategoriBinding
import com.example.hisaforce1.ui.dashboard.DashboardActivity
import com.example.hisaforce1.ui.task.JawabanViewModel
import com.example.hisaforce1.ui.task.TaskActivity
import com.example.hisaforce1.utils.Converters
import com.example.hisaforce1.viewmodel.ViewModelFactory
import java.lang.Exception

class KategoriActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKategoriBinding

    private lateinit var kategoriAdapter: KategoriAdapter
    private lateinit var kategoriViewModel: KategoriViewModel
    private lateinit var jawabanViewModel: JawabanViewModel

    private lateinit var taskViewModel: TaskViewModel

    private var tgl: String = ""
    private var gerai: String = ""
    private var kategoriList: String = ""
    private var cekinId: Int = 0
    private var kategoriListId: ArrayList<Int> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKategoriBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initActionBar()
        setUpList()
    }

    private fun initActionBar() {
        supportActionBar?.title = "Pilih Kategori"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        gerai = intent.extras!!.getString("nama").toString()
        cekinId = intent.extras!!.getInt("cekin_id")
        tgl = intent.extras!!.getString("tanggal").toString()
        binding.gerai.text = gerai
        binding.tanggal.text = tgl

        try {
            kategoriList = intent.extras!!.getString("kategori").toString()
            kategoriListId = Converters.fromStringToIntArray(kategoriList)
        } catch (e:Exception) {
            Log.d("kategori", e.message.toString())
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        initBtBackTop()
        return true
    }



    private fun setUpList() {
        kategoriAdapter = KategoriAdapter(gerai, tgl, cekinId, kategoriList)
        binding.rvKategori.adapter = kategoriAdapter

        kategoriViewModel = obtainViewModel(this)
        jawabanViewModel = obtainViewModelJawaban(this)
        taskViewModel = obtainViewModelTask(this)

//        kategoriViewModel.deleteAll()
//        kategoriViewModel.insert(KategoriEntity(id = 1, kategori = "Data Harian"))
//        kategoriViewModel.insert(KategoriEntity(id = 2, kategori = "Produk"))
//        kategoriViewModel.insert(KategoriEntity(id = 3, kategori = "Layout"))


        kategoriViewModel.getAllKategori().observe(this, noteObserver)


//        taskViewModel.deleteAll()
//        taskViewModel.insert(TaskEntity(
//            id = 1,
//            kategoriId = 1,
//            perintah = "Penjualan (Rp)",
//            tipe = "1",
//            isTanggal = true
//        ))
//        taskViewModel.insert(TaskEntity(
//            id = 2,
//            kategoriId = 1,
//            perintah = "Berapa ekor ayam",
//            tipe = "1",
//            isTanggal = true
//        ))
//        taskViewModel.insert(TaskEntity(
//            id = 3,
//            kategoriId = 3,
//            perintah = "Neonbox masih bagus ?",
//            tipe = "3",
//            isTanggal = false
//        ))
//        taskViewModel.insert(TaskEntity(
//            id = 4,
//            kategoriId = 3,
//            perintah = "Etalase produk sesuai ketentuan ?",
//            tipe = "3",
//            isTanggal = false
//        ))
//        taskViewModel.insert(TaskEntity(
//            id = 5,
//            kategoriId = 2,
//            perintah = "Penjualan (Rp)",
//            tipe = "1",
//            isTanggal = true
//        ))
//        taskViewModel.insert(TaskEntity(
//            id = 6,
//            kategoriId = 2,
//            perintah = "Etalase produk sesuai ketentuan ?",
//            tipe = "3",
//            isTanggal = false
//        ))

    }

    private fun obtainViewModel(activity: FragmentActivity): KategoriViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[KategoriViewModel::class.java]
    }

    private fun obtainViewModelJawaban(activity: FragmentActivity): JawabanViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[JawabanViewModel::class.java]
    }

    private fun obtainViewModelTask(activity: FragmentActivity): TaskViewModel {
        val factory = ViewModelFactory.getInstance(activity.application)
        return ViewModelProvider(activity, factory)[TaskViewModel::class.java]
    }

    private val noteObserver = Observer<PagedList<KategoriEntity>> { kategoriList ->
        val sharedPref = getSharedPreferences(
            getString(R.string.preference_login), Context.MODE_PRIVATE
        )
        val catDone = sharedPref.getBoolean("cat_done", false)
//        val catDone = false

        if (kategoriList != null) {

            val newKategoriList: ArrayList<KategoriEntity> = ArrayList()
            try {
                if (kategoriListId.size != 0) {
                    kategoriList.forEachIndexed { index, kat ->
                        if (kategoriListId.contains(kat.id)) {
                            newKategoriList.add(kat)
                        }
                    }
                } else {
                    newKategoriList.addAll(kategoriList)
                }
            } catch (e:Exception) {
                Log.d("kategori", e.message.toString())
            }

            kategoriAdapter.submitList(newKategoriList)

            var sizeIsi = 0

            if (newKategoriList.size > 0) {
                newKategoriList.forEach { item ->
                    if (item.isIsi) {
                        sizeIsi++
                    }
                }

                if (sizeIsi == 0) {
                    val sharedPref = getSharedPreferences(
                        getString(R.string.preference_login), Context.MODE_PRIVATE
                    )
                    with(sharedPref.edit()) {
                        putString("gerai_temp", "")
                        commit()
                    }
                }

                if (!catDone) {
                    if (sizeIsi > 0) {
                        binding.btnSelesai.isEnabled = true

                        binding.btnSelesai.setOnClickListener {
                            jawabanViewModel.updateKunjungan(cekinId)

                            val sharedPref = getSharedPreferences(
                                getString(R.string.preference_login), Context.MODE_PRIVATE
                            )
                            with(sharedPref.edit()) {
                                putInt("kat_temp", -1)
                                putString("gerai_temp", "")
                                commit()
                            }

                            val intent = Intent(this, DashboardActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            intent.putExtra("tab", "kunjungan")
                            startActivity(intent)
                        }
                    } else {

                        binding.btnSelesai.isEnabled = false
                    }
                } else {
                    if (sizeIsi == newKategoriList.size) {
                        binding.btnSelesai.isEnabled = true

                        binding.btnSelesai.setOnClickListener {
                            jawabanViewModel.updateKunjungan(cekinId)

                            val sharedPref = getSharedPreferences(
                                getString(R.string.preference_login), Context.MODE_PRIVATE
                            )
                            with(sharedPref.edit()) {
                                putInt("kat_temp", -1)
                                putString("gerai_temp", "")
                                commit()
                            }

                            val intent = Intent(this, DashboardActivity::class.java)
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            intent.putExtra("tab", "kunjungan")
                            startActivity(intent)
                        }
                    } else {
                        binding.btnSelesai.isEnabled = false
                    }
                }

            }
        }
    }

    override fun onBackPressed() {
        initBtBackTop()
    }

    private fun initBtBackTop() {
        val dialogView =
            layoutInflater.inflate(R.layout.dialog_back_home, null)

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
                val sharedPref = getSharedPreferences(
                    getString(R.string.preference_login), Context.MODE_PRIVATE
                )
                with(sharedPref.edit()) {
                    putInt("kat_temp", -1)
                    putString("gerai_temp", "")
                    commit()
                }

                val intent = Intent(this@KategoriActivity, DashboardActivity::class.java)
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                intent.putExtra("tab", "kunjungan")
                startActivity(intent)
            }
        })
    }

}