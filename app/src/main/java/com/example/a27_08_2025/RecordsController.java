package com.example.a27_08_2025;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;

public class RecordsController {

    private RecordsHelper helper;

    public RecordsController(Context context) {
        this.helper = new RecordsHelper(context);
    }

    // Método para insertar un nuevo record con nivel
    public long insertRecord(String name, long timeInSeconds, int gridSize) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(RecordsHelper.COLUMN_NAME, name);
        values.put(RecordsHelper.COLUMN_TIME, timeInSeconds);
        values.put(RecordsHelper.COLUMN_GRID_SIZE, gridSize);
        long result = db.insert(RecordsHelper.TABLE_RECORDS, null, values);
        db.close();
        return result;
    }

    // Método para obtener todos los records de un nivel específico
    public ArrayList<Record> getRecordsBySize(int gridSize) {
        ArrayList<Record> recordsList = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        String selection = RecordsHelper.COLUMN_GRID_SIZE + " = ?";
        String[] selectionArgs = {String.valueOf(gridSize)};

        Cursor cursor = db.query(
                RecordsHelper.TABLE_RECORDS,
                null, // todas las columnas
                selection,
                selectionArgs,
                null,
                null,
                RecordsHelper.COLUMN_TIME + " ASC"
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_ID);
                    int nameIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_NAME);
                    int timeIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_TIME);
                    int sizeIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_GRID_SIZE);

                    if (idIndex != -1 && nameIndex != -1 && timeIndex != -1 && sizeIndex != -1) {
                        int id = cursor.getInt(idIndex);
                        String name = cursor.getString(nameIndex);
                        long time = cursor.getLong(timeIndex);
                        int size = cursor.getInt(sizeIndex);
                        recordsList.add(new Record(id, name, time, size));
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        return recordsList;
    }

    // Método para obtener todos los records (sin filtrar)
    public ArrayList<Record> getAllRecords() {
        ArrayList<Record> recordsList = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor cursor = db.query(
                RecordsHelper.TABLE_RECORDS,
                null,
                null,
                null,
                null,
                null,
                RecordsHelper.COLUMN_TIME + " ASC"
        );

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int idIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_ID);
                    int nameIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_NAME);
                    int timeIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_TIME);
                    int sizeIndex = cursor.getColumnIndex(RecordsHelper.COLUMN_GRID_SIZE);

                    if (idIndex != -1 && nameIndex != -1 && timeIndex != -1 && sizeIndex != -1) {
                        int id = cursor.getInt(idIndex);
                        String name = cursor.getString(nameIndex);
                        long time = cursor.getLong(timeIndex);
                        int size = cursor.getInt(sizeIndex);
                        recordsList.add(new Record(id, name, time, size));
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        return recordsList;
    }

    public boolean deleteAllRecords() {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.delete(RecordsHelper.TABLE_RECORDS, null, null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.close();
        }
    }

    // Clase Record actualizada
    public static class Record {
        private int id;
        private String name;
        private long time; // tiempo en segundos
        private int gridSize;

        public Record(int id, String name, long time, int gridSize) {
            this.id = id;
            this.name = name;
            this.time = time;
            this.gridSize = gridSize;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public long getTime() { return time; }
        public int getGridSize() { return gridSize; }

        public String getFormattedTime() {
            long seconds = time % 60;
            long minutes = (time / 60) % 60;
            long hours = time / 3600;

            if (hours > 0) {
                return String.format("%02d:%02d:%02d", hours, minutes, seconds);
            } else {
                return String.format("%02d:%02d", minutes, seconds);
            }
        }

        @Override
        public String toString() {
            return name + " - " + getFormattedTime() + " (" + gridSize + "x" + gridSize + ")";
        }
    }
}