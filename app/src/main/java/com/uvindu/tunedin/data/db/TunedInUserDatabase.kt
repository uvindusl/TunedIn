package com.uvindu.tunedin.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.uvindu.tunedin.data.db.converter.RoomConverters
import com.uvindu.tunedin.data.db.dao.DeviceBindingDao
import com.uvindu.tunedin.data.db.dao.IemDao
import com.uvindu.tunedin.data.db.dao.PresetDao
import com.uvindu.tunedin.data.db.dao.TargetDao
import com.uvindu.tunedin.data.db.entity.DeviceBindingEntity
import com.uvindu.tunedin.data.db.entity.EqFilterEntity
import com.uvindu.tunedin.data.db.entity.FrPointEntity
import com.uvindu.tunedin.data.db.entity.IemProfileEntity
import com.uvindu.tunedin.data.db.entity.MeasurementEntity
import com.uvindu.tunedin.data.db.entity.PresetEntity
import com.uvindu.tunedin.data.db.entity.TargetCurveEntity
import com.uvindu.tunedin.data.db.entity.TargetPointEntity

@Database(
    entities = [
        IemProfileEntity::class,
        MeasurementEntity::class,
        FrPointEntity::class,
        TargetCurveEntity::class,
        TargetPointEntity::class,
        PresetEntity::class,
        EqFilterEntity::class,
        DeviceBindingEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(RoomConverters::class)
abstract class TunedInUserDatabase : RoomDatabase() {
    abstract fun iemDao(): IemDao
    abstract fun targetDao(): TargetDao
    abstract fun presetDao(): PresetDao
    abstract fun deviceBindingDao(): DeviceBindingDao

    companion object {
        @Volatile
        private var instance: TunedInUserDatabase? = null

        fun getInstance(context: Context): TunedInUserDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TunedInUserDatabase::class.java,
                    "tunedin_user.db",
                ).build().also { instance = it }
            }
    }
}
