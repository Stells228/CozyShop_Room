package com.example.cozyshop_room.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Помощник по образцу DBHelperWithLoader из AdapterExample:
 * при первом запуске копирует готовую БД из assets/shop.db
 */
public class DBHelperWithLoader extends SQLiteOpenHelper {

    private static final String TAG = "DBHelperWithLoader";
    public static final String DB_NAME = AppDatabase.DB_NAME;
    public static final int DB_VERSION = 1;

    private final Context context;
    private final File dbFile;
    private SQLiteDatabase database;

    public DBHelperWithLoader(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
        this.dbFile = context.getDatabasePath(DB_NAME);
        copyDataBase();
    }

    /** Копирует файл, если его ещё нет на устройстве. */
    private void copyDataBase() {
        if (dbFile.exists()) {
            Log.d(TAG, "БД уже на месте: " + dbFile.getAbsolutePath());
            return;
        }
        File dir = dbFile.getParentFile();
        if (dir != null && !dir.exists()) {
            dir.mkdirs();
        }
        try (InputStream in = context.getAssets().open(DB_NAME);
             OutputStream out = new FileOutputStream(dbFile)) {
            byte[] buffer = new byte[1024];
            int length;
            while ((length = in.read(buffer)) > 0) {
                out.write(buffer, 0, length);
            }
            out.flush();
            Log.d(TAG, "БД скопирована из assets в " + dbFile.getAbsolutePath());
        } catch (IOException e) {
            throw new RuntimeException("Не удалось скопировать " + DB_NAME + " из assets", e);
        }
    }

    /** Открыть скопированную БД только для чтения (для проверки через Cursor). */
    public SQLiteDatabase openDataBase() {
        database = SQLiteDatabase.openDatabase(dbFile.getPath(), null, SQLiteDatabase.OPEN_READONLY);
        return database;
    }

    @Override
    public synchronized void close() {
        if (database != null) {
            database.close();
            database = null;
        }
        super.close();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // таблицы уже есть в файле из assets - ничего не создаём
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // обновление делается заменой файла (писала в классе)
    }
}
