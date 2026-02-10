package com.svalero.apprutasturisticas.db;

import androidx.room.TypeConverter;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

public class Converters {

    private static final Gson gson = new Gson();

    // ✅ Para guardar List<Long> (puntosIds) en Room
    @TypeConverter
    public static String fromLongList(List<Long> list) {
        if (list == null) return null;
        return gson.toJson(list);
    }

    @TypeConverter
    public static List<Long> toLongList(String value) {
        if (value == null || value.isBlank()) return Collections.emptyList();
        Type listType = new TypeToken<List<Long>>() {}.getType();
        return gson.fromJson(value, listType);
    }
}