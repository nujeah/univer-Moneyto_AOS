package com.univer.catchit.database;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import android.content.Context;

import com.univer.catchit.database.MarkerDao;
import com.univer.catchit.database.MarkerEntity;

@Database(entities = {MarkerEntity.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {
    public abstract MarkerDao markerDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "marker_database")
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}