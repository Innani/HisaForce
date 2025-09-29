package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.KategoriEntity

@Dao
interface KategoriDao {

    @Query("select * from kategorientity order by no_urut")
    fun getAllKategori(): DataSource.Factory<Int, KategoriEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertKategori(karyawanEntity: KategoriEntity)

    @Query("DELETE FROM KategoriEntity")
    fun deleteAllKategori()

    @Query("update kategorientity set isIsi = 1 where id = :id")
    fun updateIsiKategori(id: Int)

    @Query("update kategorientity set isIsi = 0")
    fun resetIsiKategori()
}