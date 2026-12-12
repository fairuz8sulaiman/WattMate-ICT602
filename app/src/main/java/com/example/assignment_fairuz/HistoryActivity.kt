
package com.example.assignment_fairuz

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.SimpleAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import java.math.BigDecimal
import java.math.RoundingMode

class HistoryActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var listViewBills: ListView
    private lateinit var tvRecordCount: TextView
    private lateinit var tvEmpty: TextView

    private val billIds = ArrayList<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_history)

        supportActionBar?.hide()

        WindowCompat
            .getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false

        WindowCompat
            .getInsetsController(window, window.decorView)
            .isAppearanceLightNavigationBars = false

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.historyRoot)
        ) { view, insets ->

            val safeArea = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                safeArea.left,
                safeArea.top,
                safeArea.right,
                safeArea.bottom
            )

            insets
        }

        databaseHelper = DatabaseHelper(this)

        listViewBills = findViewById(R.id.listViewBills)
        tvRecordCount = findViewById(R.id.tvRecordCount)
        tvEmpty = findViewById(R.id.tvEmpty)

        val btnBack: Button = findViewById(R.id.btnBack)
        val btnHistory: Button = findViewById(R.id.btnHistory)
        val btnAbout: Button = findViewById(R.id.btnAbout)

        listViewBills.emptyView = tvEmpty

        // Calculator navigation
        btnBack.setOnClickListener {

            val intent = Intent(
                this,
                MainActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP

            startActivity(intent)
            finish()
        }

        // History navigation
        btnHistory.setOnClickListener {

            loadBills()

            listViewBills.smoothScrollToPosition(0)
        }

        // About navigation
        btnAbout.setOnClickListener {

            val intent = Intent(
                this,
                AboutActivity::class.java
            )

            startActivity(intent)
        }

        // Open selected bill details
        listViewBills.setOnItemClickListener {
                _, _, position, _ ->

            val selectedId = billIds[position]

            val intent = Intent(
                this,
                DetailActivity::class.java
            )

            intent.putExtra("BILL_ID", selectedId)

            startActivity(intent)
        }
    }

    override fun onResume() {

        super.onResume()

        loadBills()
    }

    private fun loadBills() {

        val billList =
            ArrayList<HashMap<String, String>>()

        billIds.clear()

        val cursor = databaseHelper.getAllBills()

        cursor.use {

            while (it.moveToNext()) {

                val id = it.getInt(
                    it.getColumnIndexOrThrow("id")
                )

                val month = it.getString(
                    it.getColumnIndexOrThrow("month")
                )

                val finalCost = it.getDouble(
                    it.getColumnIndexOrThrow("final_cost")
                )

                val formattedCost =
                    BigDecimal.valueOf(finalCost)
                        .setScale(2, RoundingMode.HALF_UP)
                        .toPlainString()

                val record = HashMap<String, String>()

                record["month"] = month

                record["final_cost"] =
                    "RM $formattedCost"

                billList.add(record)

                billIds.add(id)
            }
        }

        val adapter = SimpleAdapter(
            this,
            billList,
            R.layout.item_bill,
            arrayOf("month", "final_cost"),
            intArrayOf(
                R.id.tvItemMonth,
                R.id.tvItemFinalCost
            )
        )

        listViewBills.adapter = adapter

        tvRecordCount.text =
            "Saved Records (${billList.size})"
    }

    override fun onDestroy() {

        databaseHelper.close()

        super.onDestroy()
    }
}
