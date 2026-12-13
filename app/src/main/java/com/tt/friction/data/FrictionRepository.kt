package com.tt.friction.data

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

/** 所有方法都是同步的数据库读写，调用方负责放到后台线程。 */
class FrictionRepository(private val helper: FrictionDbHelper) {

    fun items(): List<FrictionItem> = helper.readableDatabase.rawQuery(
        "SELECT * FROM friction_items ORDER BY created_at, id", emptyArray()
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    FrictionItem(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        category = cursor.getString(cursor.getColumnIndexOrThrow("category")),
                        defaultMinutes = cursor.getInt(cursor.getColumnIndexOrThrow("default_minutes")),
                        automatable = cursor.getInt(cursor.getColumnIndexOrThrow("automatable")) == 1,
                        createdAt = cursor.getLong(cursor.getColumnIndexOrThrow("created_at")),
                    )
                )
            }
        }
    }

    fun logs(): List<FrictionLog> = helper.readableDatabase.rawQuery(
        "SELECT * FROM friction_logs ORDER BY occurred_at DESC, id DESC", emptyArray()
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(
                    FrictionLog(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        itemId = cursor.getLong(cursor.getColumnIndexOrThrow("item_id")),
                        minutes = cursor.getInt(cursor.getColumnIndexOrThrow("minutes")),
                        occurredAt = cursor.getLong(cursor.getColumnIndexOrThrow("occurred_at")),
                    )
                )
            }
        }
    }

    fun addItem(draft: ItemDraft): Long {
        val values = draft.toValues()
        values.put("created_at", System.currentTimeMillis())
        return helper.writableDatabase.insertOrThrow("friction_items", null, values)
    }

    fun updateItem(item: FrictionItem) {
        helper.writableDatabase.update(
            "friction_items", ItemDraft(item.title, item.category, item.defaultMinutes, item.automatable).toValues(),
            "id = ?", arrayOf(item.id.toString())
        )
    }

    fun deleteItem(id: Long) {
        helper.writableDatabase.delete("friction_items", "id = ?", arrayOf(id.toString()))
    }

    fun addLog(itemId: Long, minutes: Int, occurredAt: Long): Long = helper.writableDatabase.insertOrThrow(
        "friction_logs", null, ContentValues().apply {
            put("item_id", itemId)
            put("minutes", minutes)
            put("occurred_at", occurredAt)
        }
    )

    fun deleteLog(id: Long) {
        helper.writableDatabase.delete("friction_logs", "id = ?", arrayOf(id.toString()))
    }

    fun updateLogMinutes(id: Long, minutes: Int) {
        helper.writableDatabase.update(
            "friction_logs", ContentValues().apply { put("minutes", minutes) },
            "id = ?", arrayOf(id.toString())
        )
    }

    private fun ItemDraft.toValues(): ContentValues = ContentValues().apply {
        put("title", title.trim())
        put("category", category)
        put("default_minutes", defaultMinutes)
        put("automatable", if (automatable) 1 else 0)
    }
}
