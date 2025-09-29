package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.TemuanEntity

@Dao
interface TemuanDao {

    @Query("select * from temuanentity order by id desc")
    fun getAllTemuan(): DataSource.Factory<Int, TemuanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTemuan(karyawanEntity: TemuanEntity)

    @Query("DELETE FROM TemuanEntity")
    fun deleteAllTemuan()

}