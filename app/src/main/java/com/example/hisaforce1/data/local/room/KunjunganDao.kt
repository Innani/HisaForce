package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.KunjunganEntity

@Dao
interface KunjunganDao {

    @Query("select * from kunjunganentity where isIsi = 1")
    fun getAllKunjungan(): DataSource.Factory<Int, KunjunganEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertKunjungan(karyawanEntity: KunjunganEntity)

    @Query("DELETE FROM KunjunganEntity")
    fun deleteAllKunjungan()

    @Query("update kunjunganentity set isIsi = :isi where id = :id")
    fun updateStatusTask(isi: Boolean, id: Int)
}