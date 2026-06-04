package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ClassEntity::class,
        StudentEntity::class,
        ParentEntity::class,
        ParentStudentEntity::class,
        TeacherEntity::class,
        StudentAttendanceEntity::class,
        FeeStructureEntity::class,
        FeeChallanEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class IqraDatabase : RoomDatabase() {
    abstract fun iqraDao(): IqraDao

    companion object {
        @Volatile
        private var INSTANCE: IqraDatabase? = null

        fun getDatabase(context: Context): IqraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    IqraDatabase::class.java,
                    "iqra_erp_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
