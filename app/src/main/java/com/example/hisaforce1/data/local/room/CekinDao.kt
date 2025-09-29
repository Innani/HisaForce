package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.*
import com.example.hisaforce1.data.local.entity.CekinEntity

@Dao
interface CekinDao {

    @Query("select * from cekinentity where isIsi = 1 order by id desc")
    fun getAllCekin(): DataSource.Factory<Int, CekinEntity>

    @Query("select * from cekinentity where status != 'Terkirim' and isIsi = 1 limit 5")
    fun getAllCekinByStatus(): DataSource.Factory<Int, CekinEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCekin(karyawanEntity: CekinEntity): Long

    @Update
    fun updateCekin(cekinEntity: CekinEntity)

    @Query("DELETE FROM CekinEntity")
    fun deleteAllCekin()

    @Query("update cekinentity set status = :status where id = :id")
    fun updateStatusCekin(status: String, id: Int)

    @Query("update cekinentity set isIsi = 1 where id = :id")
    fun updateIsiCekin(id: Int)
}