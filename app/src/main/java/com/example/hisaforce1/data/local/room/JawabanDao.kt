package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.JawabanEntity

@Dao
interface JawabanDao {

    @Query("select * from jawabanentity where cekinId = :cekinId")
    fun getAllJawaban(cekinId: Int): DataSource.Factory<Int, JawabanEntity>

    @Query("select * from jawabanentity where status != 'Terkirim'")
    fun getAllJawabanByStatus(): DataSource.Factory<Int, JawabanEntity>

    @Query("select * from jawabanentity where tanggal == :tgl")
    fun getAllJawabanByTgl(tgl: String): DataSource.Factory<Int, JawabanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertJawaban(jawabanEntity: JawabanEntity)

    @Query("DELETE FROM JawabanEntity")
    fun deleteAllJawaban()

    @Query("update jawabanentity set status = :status where id = :id")
    fun updateStatusJawaban(status: String, id: Int)

    @Query("update jawabanentity set foto_cloud = :foto where id = :id")
    fun updateFotoCloudJawaban(foto: String, id: Int)

    @Query("update jawabanentity set jawaban = :jawaban where id = :id")
    fun updateJawaban(jawaban: String, id: Int)
}