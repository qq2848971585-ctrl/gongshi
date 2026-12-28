package cn.hgz.gongshi.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MemberEntity::class,
        JobEntity::class,
        RateEntity::class,
        DayEntity::class,
        DayCostEntity::class,
        PayoutEntity::class,
        DeductionEntity::class,
        MetaEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class GongshiDatabase : RoomDatabase() {
    abstract fun dao(): GongshiDao

    companion object {
        const val NAME = "gongshi.db"

        @Volatile
        private var instance: GongshiDatabase? = null

        fun get(context: Context): GongshiDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GongshiDatabase::class.java,
                    NAME,
                ).build().also { instance = it }
            }
    }
}
