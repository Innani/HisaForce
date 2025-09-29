package com.example.hisaforce1.data

import android.app.Application
import androidx.paging.DataSource
import com.example.hisaforce1.data.local.entity.*
import com.example.hisaforce1.data.local.room.*
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AppRepository (application: Application){
    private val kunjunganDao: KunjunganDao
    private val kategoriDao: KategoriDao
    private val geraiDao: GeraiDao
    private val taskDao: TaskDao
    private val cekinDao: CekinDao
    private val jawabanDao: JawabanDao
    private val timecanDao: TimecanDao
    private val fakegpsDao: FakegpsDao
    private val temuanDao: TemuanDao
    private val temuanLokalDao: TemuanLokalDao
    private val komentarDao: KomentarDao
    private val executorService: ExecutorService = Executors.newSingleThreadExecutor()

    init {
        val db = AppDatabase.getDatabase(application)
        kunjunganDao = db.kunjunganDao()
        kategoriDao = db.kategoriDao()
        geraiDao = db.geraiDao()
        taskDao = db.taskDao()
        cekinDao = db.cekinDao()
        jawabanDao = db.jawabanDao()
        timecanDao = db.timecanDao()
        fakegpsDao = db.fakegpsDao()
        temuanDao = db.temuanDao()
        temuanLokalDao = db.temuanLokalDao()
        komentarDao = db.komentarDao()
    }
    
    fun getAllKunjungan(): DataSource.Factory<Int, KunjunganEntity> = kunjunganDao.getAllKunjungan()

    fun insertKunjungan(karyawanEntity: KunjunganEntity) {
        executorService.execute { kunjunganDao.insertKunjungan(karyawanEntity) }
    }

    fun deleteAllKunjungan() {
        executorService.execute { kunjunganDao.deleteAllKunjungan() }
    }

    fun updateStatusKunjungan(isi: Boolean, id: Int) {
        executorService.execute { kunjunganDao.updateStatusTask(isi, id) }
    }
    
    fun getAllKategori(): DataSource.Factory<Int, KategoriEntity> = kategoriDao.getAllKategori()

    fun insertKategori(karyawanEntity: KategoriEntity) {
        executorService.execute { kategoriDao.insertKategori(karyawanEntity) }
    }

    fun deleteAllKategori() {
        executorService.execute { kategoriDao.deleteAllKategori() }
    }

    fun updateIsiKategori(id: Int) {
        executorService.execute { kategoriDao.updateIsiKategori(id) }
    }

    fun resetIsiKategori() {
        executorService.execute { kategoriDao.resetIsiKategori() }
    }
    
//    fun getAllGerai(): DataSource.Factory<Int, GeraiEntity> = geraiDao.getAllGerai()
    fun getGerai(qrCode: String): DataSource.Factory<Int, GeraiEntity> = geraiDao.getAllGeraiByKodeqr(qrCode)

    fun insertGerai(karyawanEntity: GeraiEntity) {
        executorService.execute { geraiDao.insertGerai(karyawanEntity) }
    }

    fun deleteAllGerai() {
        executorService.execute { geraiDao.deleteAllGerai() }
    }
    
    fun getAllCekin(): DataSource.Factory<Int, CekinEntity> = cekinDao.getAllCekin()
    fun getAllCekinByStatus(): DataSource.Factory<Int, CekinEntity> = cekinDao.getAllCekinByStatus()

    fun insertCekin(karyawanEntity: CekinEntity): Long = cekinDao.insertCekin(karyawanEntity)

    fun deleteAllCekin() {
        executorService.execute { cekinDao.deleteAllCekin() }
    }
    
    fun getAllTimecan(tanggal: String): DataSource.Factory<Int, TimecanEntity> = timecanDao.getAllTimecan(tanggal)

    fun insertTimecan(karyawanEntity: TimecanEntity): Long = timecanDao.insertTimecan(karyawanEntity)

    fun deleteAllTimecan() {
        executorService.execute { timecanDao.deleteAllTimecan() }
    }
    
    fun getAllFakegps(tanggal: String): DataSource.Factory<Int, FakegpsEntity> = fakegpsDao.getAllFakegps(tanggal)

    fun insertFakegps(karyawanEntity: FakegpsEntity): Long = fakegpsDao.insertFakegps(karyawanEntity)

    fun deleteAllFakegps() {
        executorService.execute { fakegpsDao.deleteAllFakegps() }
    }

    fun updateStatusCekin(status: String, id: Int) {
        executorService.execute { cekinDao.updateStatusCekin(status, id) }
    }

    fun updateCekin(cekinEntity: CekinEntity) {
        executorService.execute { cekinDao.updateCekin(cekinEntity) }
    }

    fun updateIsiCekin(id: Int) {
        executorService.execute { cekinDao.updateIsiCekin(id) }
    }
    
    fun getAllTask(idKat: Int): DataSource.Factory<Int, TaskEntity> = taskDao.getAllTask(idKat)
    fun getAllTaskByStatus(status: String): DataSource.Factory<Int, TaskEntity> = taskDao.getAllTaskByStatus(status)

    fun insertTask(karyawanEntity: TaskEntity) {
        executorService.execute { taskDao.insertTask(karyawanEntity) }
    }

    fun deleteAllTask() {
        executorService.execute { taskDao.deleteAllTask() }
    }

    fun updateStatusTask(status: String, id: Int) {
        executorService.execute { taskDao.updateStatusTask(status, id) }
    }
    
    fun getAllJawaban(cekinId: Int): DataSource.Factory<Int, JawabanEntity> = jawabanDao.getAllJawaban(cekinId)
    fun getAllJawabanByStatus(): DataSource.Factory<Int, JawabanEntity> = jawabanDao.getAllJawabanByStatus()
    fun getAllJawabanByTgl(tgl: String): DataSource.Factory<Int, JawabanEntity> = jawabanDao.getAllJawabanByTgl(tgl)

    fun insertJawaban(karyawanEntity: JawabanEntity) {
        executorService.execute { jawabanDao.insertJawaban(karyawanEntity) }
    }

    fun deleteAllJawaban() {
        executorService.execute { jawabanDao.deleteAllJawaban() }
    }

    fun updateStatusJawaban(status: String, id: Int) {
        executorService.execute { jawabanDao.updateStatusJawaban(status, id) }
    }

    fun updateFotoCloudJawaban(foto: String, id: Int) {
        executorService.execute { jawabanDao.updateFotoCloudJawaban(foto, id) }
    }

    fun updateJawaban(jawaban: String, id: Int) {
        executorService.execute { jawabanDao.updateJawaban(jawaban, id) }
    }
    
    fun getAllTemuan(): DataSource.Factory<Int, TemuanEntity> = temuanDao.getAllTemuan()

    fun insertTemuan(temuanEntity: TemuanEntity) {
        executorService.execute { temuanDao.insertTemuan(temuanEntity) }
    }

    fun deleteAllTemuan() {
        executorService.execute { temuanDao.deleteAllTemuan() }
    }
    
    fun getAllTemuanLokal(): DataSource.Factory<Int, TemuanLokalEntity> = temuanLokalDao.getAllTemuan()

    fun insertTemuanLokal(temuanEntity: TemuanLokalEntity) {
        executorService.execute { temuanLokalDao.insertTemuan(temuanEntity) }
    }

    fun deleteAllTemuanLokal() {
        executorService.execute { temuanLokalDao.deleteAllTemuan() }
    }

    fun updateStatusTemuanLokal(id: Int, status: String) {
        executorService.execute { temuanLokalDao.updateStatusTemuan(id, status) }
    }
    
    fun getAllKomentar(idTemuan: Int): DataSource.Factory<Int, KomentarEntity> = komentarDao.getAllKomentar(idTemuan)

    fun insertKomentar(komentarEntity: KomentarEntity) {
        executorService.execute { komentarDao.insertKomentar(komentarEntity) }
    }

    fun deleteAllKomentar() {
        executorService.execute { komentarDao.deleteAllKomentar() }
    }

}