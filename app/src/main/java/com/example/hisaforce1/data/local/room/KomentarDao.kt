package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.KomentarEntity

@Dao
interface KomentarDao {

    @Query("select * from komentarentity where id_temuan = :idTemuan")
    fun getAllKomentar(idTemuan: Int): DataSource.Factory<Int, KomentarEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertKomentar(karyawanEntity: KomentarEntity)

    @Query("DELETE FROM KomentarEntity")
    fun deleteAllKomentar()

}