package com.example.hisaforce1.data.local.room

import androidx.paging.DataSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.hisaforce1.data.local.entity.TaskEntity

@Dao
interface TaskDao {

    @Query("select * from taskentity where kategoriId = :idKat order by nomorUrut")
    fun getAllTask(idKat: Int): DataSource.Factory<Int, TaskEntity>

    @Query("select * from taskentity where status = :status")
    fun getAllTaskByStatus(status: String): DataSource.Factory<Int, TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTask(karyawanEntity: TaskEntity)

    @Query("DELETE FROM TaskEntity")
    fun deleteAllTask()

    @Query("update taskentity set status = :status where id = :id")
    fun updateStatusTask(status: String, id: Int)
}