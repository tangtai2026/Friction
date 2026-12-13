package com.tt.friction.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class FrictionDbHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE friction_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                category TEXT NOT NULL,
                default_minutes INTEGER NOT NULL,
                automatable INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            $$"""CREATE TABLE friction_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                item_id INTEGER NOT NULL REFERENCES friction_items(id) ON DELETE CASCADE,
                minutes INTEGER NOT NULL,
                occurred_at INTEGER NOT NULL
            )"""
        )
        db.execSQL("CREATE INDEX index_logs_item ON friction_logs(item_id)")
        db.execSQL("CREATE INDEX index_logs_time ON friction_logs(occurred_at)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 目前只有版本 1，尚无迁移。
    }

    private companion object {
        const val DB_NAME = "friction.db"
        const val VERSION = 1
    }
}
