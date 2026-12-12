package com.example.assignment_fairuz

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "electricity.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {

        val createTable = """
            CREATE TABLE bills (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month TEXT NOT NULL UNIQUE,
                units INTEGER NOT NULL,
                rebate INTEGER NOT NULL,
                total_charges REAL NOT NULL,
                final_cost REAL NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        if (oldVersion < 2) {

            db.execSQL(
                """
                DELETE FROM bills
                WHERE id NOT IN (
                    SELECT MAX(id)
                    FROM bills
                    GROUP BY month
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE UNIQUE INDEX IF NOT EXISTS
                unique_bill_month ON bills(month)
                """.trimIndent()
            )
        }
    }

    fun insertBill(
        month: String,
        units: Int,
        rebate: Int,
        totalCharges: Double,
        finalCost: Double
    ): Long {

        val values = ContentValues()

        values.put("month", month)
        values.put("units", units)
        values.put("rebate", rebate)
        values.put("total_charges", totalCharges)
        values.put("final_cost", finalCost)

        return writableDatabase.insert(
            "bills",
            null,
            values
        )
    }

    fun getBillByMonth(month: String): Cursor {

        return readableDatabase.rawQuery(
            "SELECT * FROM bills WHERE month = ?",
            arrayOf(month)
        )
    }

    fun getAllBills(): Cursor {

        return readableDatabase.rawQuery(
            """
            SELECT * FROM bills
            ORDER BY CASE month
                WHEN 'January' THEN 1
                WHEN 'February' THEN 2
                WHEN 'March' THEN 3
                WHEN 'April' THEN 4
                WHEN 'May' THEN 5
                WHEN 'June' THEN 6
                WHEN 'July' THEN 7
                WHEN 'August' THEN 8
                WHEN 'September' THEN 9
                WHEN 'October' THEN 10
                WHEN 'November' THEN 11
                WHEN 'December' THEN 12
            END, id DESC
            """.trimIndent(),
            null
        )
    }

    fun getBillById(id: Int): Cursor {

        return readableDatabase.rawQuery(
            "SELECT * FROM bills WHERE id = ?",
            arrayOf(id.toString())
        )
    }

    fun updateBill(
        id: Int,
        month: String,
        units: Int,
        rebate: Int,
        totalCharges: Double,
        finalCost: Double
    ): Int {

        val values = ContentValues()

        values.put("month", month)
        values.put("units", units)
        values.put("rebate", rebate)
        values.put("total_charges", totalCharges)
        values.put("final_cost", finalCost)

        return writableDatabase.update(
            "bills",
            values,
            "id = ?",
            arrayOf(id.toString())
        )
    }

    fun deleteBill(id: Int): Int {

        return writableDatabase.delete(
            "bills",
            "id = ?",
            arrayOf(id.toString())
        )
    }
}