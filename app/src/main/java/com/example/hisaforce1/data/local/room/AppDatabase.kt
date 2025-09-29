package com.example.hisaforce1.data.local.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.hisaforce1.data.local.entity.*

@Database(
    entities = [
        KunjunganEntity::class,
        KategoriEntity::class,
        GeraiEntity::class,
        TaskEntity::class,
        CekinEntity::class,
        JawabanEntity::class,
        TimecanEntity::class,
        FakegpsEntity::class,
        TemuanEntity::class,
        KomentarEntity::class,
        TemuanLokalEntity::class
    ], version = 32, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kunjunganDao(): KunjunganDao
    abstract fun kategoriDao(): KategoriDao
    abstract fun geraiDao(): GeraiDao
    abstract fun taskDao(): TaskDao
    abstract fun cekinDao(): CekinDao
    abstract fun jawabanDao(): JawabanDao
    abstract fun timecanDao(): TimecanDao
    abstract fun fakegpsDao(): FakegpsDao
    abstract fun temuanDao(): TemuanDao
    abstract fun temuanLokalDao(): TemuanLokalDao
    abstract fun komentarDao(): KomentarDao

    companion object  {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hiforce_database"
                ).fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                // return instance
                instance
            }
        }


    }

}