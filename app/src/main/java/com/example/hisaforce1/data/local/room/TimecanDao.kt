package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.TimecanEntity

@Dao
interface TimecanDao {

    @Query("select * from timecanentity where tanggal = :tanggal order by id desc")
    fun getAllTimecan(tanggal: String): DataSource.Factory<Int, TimecanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTimecan(timecanEntity: TimecanEntity): Long

    @Query("DELETE FROM timecanentity")
    fun deleteAllTimecan()
}