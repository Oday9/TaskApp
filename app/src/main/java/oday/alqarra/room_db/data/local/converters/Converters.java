package oday.alqarra.room_db.data.local.converters;

import androidx.room.TypeConverter;

import java.util.Date;

import oday.alqarra.room_db.data.local.model.Priority;

public final class Converters {
    private Converters() { }

    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }

    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }

    @TypeConverter
    public static Priority fromString(String value) {
        if (value == null) return Priority.MEDIUM;
        try {
            return Priority.valueOf(value);
        } catch (IllegalArgumentException ignored) {
            return Priority.MEDIUM;
        }
    }

    @TypeConverter
    public static String priorityToString(Priority priority) {
        return priority == null ? Priority.MEDIUM.name() : priority.name();
    }
}
