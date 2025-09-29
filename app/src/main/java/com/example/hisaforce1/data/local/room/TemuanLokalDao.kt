package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.TemuanLokalEntity

@Dao
interface TemuanLokalDao {

    @Query("select * from temuanLokalentity order by id desc")
    fun getAllTemuan(): DataSource.Factory<Int, TemuanLokalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTemuan(karyawanEntity: TemuanLokalEntity)

    @Query("DELETE FROM temuanLokalEntity")
    fun deleteAllTemuan()

    @Query("update temuanLokalEntity set status = :status where id = :id")
    fun updateStatusTemuan(id: Int, status: String)

}