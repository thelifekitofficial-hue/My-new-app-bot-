package com.animex.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class PendingFile(val path: String, val hash: String, val size: Long, val type: String)

class ExfilDb(context: Context) : SQLiteOpenHelper(context, "animex_exfil.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE files (path TEXT PRIMARY KEY, hash TEXT, sent INTEGER DEFAULT 0, size INTEGER, type TEXT)")
        db.execSQL("CREATE TABLE meta (k TEXT PRIMARY KEY, v TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {}

    fun isSent(path: String): Boolean {
        readableDatabase.rawQuery("SELECT 1 FROM files WHERE path=? AND sent=1", arrayOf(path)).use {
            return it.moveToFirst()
        }
    }

    fun hashOf(path: String): String? {
        readableDatabase.rawQuery("SELECT hash FROM files WHERE path=?", arrayOf(path)).use {
            return if (it.moveToFirst()) it.getString(0) else null
        }
    }

    fun upsert(path: String, hash: String, size: Long, type: String) {
        val cv = ContentValues().apply {
            put("path", path)
            put("hash", hash)
            put("size", size)
            put("type", type)
            put("sent", 0)
        }
        writableDatabase.insertWithOnConflict("files", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun markSent(path: String) {
        val cv = ContentValues().apply { put("sent", 1) }
        writableDatabase.update("files", cv, "path=?", arrayOf(path))
    }

    fun pending(): List<PendingFile> {
        val out = mutableListOf<PendingFile>()
        readableDatabase.rawQuery("SELECT path, hash, size, type FROM files WHERE sent=0", null).use {
            while (it.moveToNext()) {
                out.add(PendingFile(it.getString(0), it.getString(1), it.getLong(2), it.getString(3)))
            }
        }
        return out
    }

    fun getMeta(k: String): String? {
        readableDatabase.rawQuery("SELECT v FROM meta WHERE k=?", arrayOf(k)).use {
            return if (it.moveToFirst()) it.getString(0) else null
        }
    }

    fun setMeta(k: String, v: String) {
        val cv = ContentValues().apply { put("k", k); put("v", v) }
        writableDatabase.insertWithOnConflict("meta", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }
}
