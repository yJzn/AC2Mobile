package com.example.tarefa;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BancoHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tarefas_academicas.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_TAREFAS = "tarefas";

    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TITULO = "titulo";
    public static final String COLUMN_DISCIPLINA = "disciplina";
    public static final String COLUMN_DATA = "data_entrega";
    public static final String COLUMN_PRIORIDADE = "prioridade";
    public static final String COLUMN_DESCRICAO = "descricao";
    public static final String COLUMN_CONCLUIDA = "concluida";

    public BancoHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_TAREFAS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITULO + " TEXT NOT NULL, "
                + COLUMN_DISCIPLINA + " TEXT NOT NULL, "
                + COLUMN_DATA + " TEXT NOT NULL, "
                + COLUMN_PRIORIDADE + " TEXT NOT NULL, "
                + COLUMN_DESCRICAO + " TEXT, "
                + COLUMN_CONCLUIDA + " INTEGER NOT NULL)";
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TAREFAS);
        onCreate(db);
    }

    public long inserirTarefa(String titulo, String disciplina, String dataEntrega,
                              String prioridade, String descricao, int concluida) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, titulo);
        values.put(COLUMN_DISCIPLINA, disciplina);
        values.put(COLUMN_DATA, dataEntrega);
        values.put(COLUMN_PRIORIDADE, prioridade);
        values.put(COLUMN_DESCRICAO, descricao);
        values.put(COLUMN_CONCLUIDA, concluida);

        return db.insert(TABLE_TAREFAS, null, values);
    }

    public int atualizarTarefa(int id, String titulo, String disciplina, String dataEntrega,
                               String prioridade, String descricao, int concluida) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, titulo);
        values.put(COLUMN_DISCIPLINA, disciplina);
        values.put(COLUMN_DATA, dataEntrega);
        values.put(COLUMN_PRIORIDADE, prioridade);
        values.put(COLUMN_DESCRICAO, descricao);
        values.put(COLUMN_CONCLUIDA, concluida);

        return db.update(TABLE_TAREFAS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public int excluirTarefa(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TAREFAS, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public Cursor listarTarefas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TAREFAS + " ORDER BY " + COLUMN_ID + " DESC", null);
    }

    public Cursor listarTarefasPorPrioridade(String prioridade) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_TAREFAS + " WHERE "
                        + COLUMN_PRIORIDADE + "=? ORDER BY " + COLUMN_ID + " DESC",
                new String[]{prioridade});
    }
}