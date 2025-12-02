package com.example.androidlabs.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SmartHomeDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
                """
        CREATE TABLE users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            login TEXT NOT NULL UNIQUE,
            address TEXT NOT NULL,
            latitude REAL,
            longitude REAL,
            password TEXT NOT NULL,
            avatar BLOB
        );
        """.trimIndent()
            )


        db.execSQL(
            """
        CREATE TABLE windows (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            name TEXT NOT NULL,
            ventilation_percent INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
        );
        """.trimIndent()
        )


        db.execSQL(
            """
        CREATE TABLE guard (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            name TEXT NOT NULL,
            status TEXT NOT NULL DEFAULT 'Выкл',
            password TEXT NOT NULL,
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
        );
        """.trimIndent()
        )


        db.execSQL(
            """
        CREATE TABLE lights (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            name TEXT NOT NULL,
            brightness INTEGER NOT NULL DEFAULT 50,
            warmth INTEGER NOT NULL DEFAULT 4000,
            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
        );
        """.trimIndent()
        )
    }


    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS lights;")
        db.execSQL("DROP TABLE IF EXISTS guard;")
        db.execSQL("DROP TABLE IF EXISTS windows;")
        db.execSQL("DROP TABLE IF EXISTS users;")
        onCreate(db)
    }

    companion object {
        const val DB_NAME = "smarthome.db"
        const val DB_VERSION = 10
    }
}
