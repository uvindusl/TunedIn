package com.uvindu.tunedin.data.db.converter

import androidx.room.TypeConverter
import com.uvindu.tunedin.domain.model.DeviceType
import com.uvindu.tunedin.domain.model.FilterChannel
import com.uvindu.tunedin.domain.model.FilterType
import com.uvindu.tunedin.domain.model.PresetOrigin
import com.uvindu.tunedin.domain.model.RigType

class RoomConverters {
    @TypeConverter
    fun fromRigType(value: RigType): String = value.name

    @TypeConverter
    fun toRigType(value: String): RigType = RigType.valueOf(value)

    @TypeConverter
    fun fromPresetOrigin(value: PresetOrigin): String = value.name

    @TypeConverter
    fun toPresetOrigin(value: String): PresetOrigin = PresetOrigin.valueOf(value)

    @TypeConverter
    fun fromFilterType(value: FilterType): String = value.name

    @TypeConverter
    fun toFilterType(value: String): FilterType = FilterType.valueOf(value)

    @TypeConverter
    fun fromFilterChannel(value: FilterChannel): String = value.name

    @TypeConverter
    fun toFilterChannel(value: String): FilterChannel = FilterChannel.valueOf(value)

    @TypeConverter
    fun fromDeviceType(value: DeviceType): String = value.name

    @TypeConverter
    fun toDeviceType(value: String): DeviceType = DeviceType.valueOf(value)
}
