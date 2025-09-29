package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.FakegpsEntity

@Dao
interface FakegpsDao {

    @Query("select * from fakegpsentity where tanggal = :tanggal order by id desc")
    fun getAllFakegps(tanggal: String): DataSource.Factory<Int, FakegpsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFakegps(fakegpsEntity: FakegpsEntity): Long

    @Query("DELETE FROM fakegpsentity")
    fun deleteAllFakegps()
}