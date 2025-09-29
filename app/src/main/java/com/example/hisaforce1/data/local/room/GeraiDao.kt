package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.GeraiEntity

@Dao
interface GeraiDao {

    @Query("select * from geraientity where kodeQr = :qrCode")
    fun getAllGeraiByKodeqr(qrCode: String): DataSource.Factory<Int, GeraiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertGerai(karyawanEntity: GeraiEntity)

    @Query("DELETE FROM GeraiEntity")
    fun deleteAllGerai()
}