package com.example.assignment_fairuz

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.SeekBar
import android.text.InputType
import android.database.sqlite.SQLiteException
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.view.WindowCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.math.BigDecimal
import java.math.RoundingMode

class DetailActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    private lateinit var tvMonth: TextView
    private lateinit var tvUnits: TextView
    private lateinit var tvRebate: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvFinal: TextView

    private var billId = -1
    private var currentMonth = ""
    private var currentUnits = 0
    private var currentRebate = 0

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_detail)

        supportActionBar?.hide()

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.detailRoot)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        databaseHelper = DatabaseHelper(this)

        billId = intent.getIntExtra("BILL_ID", -1)

        tvMonth = findViewById(R.id.tvDetailMonth)
        tvUnits = findViewById(R.id.tvDetailUnits)
        tvRebate = findViewById(R.id.tvDetailRebate)
        tvTotal = findViewById(R.id.tvDetailTotal)
        tvFinal = findViewById(R.id.tvDetailFinal)

        val btnBack: Button =
            findViewById(R.id.btnDetailBack)

        val btnEdit: Button =
            findViewById(R.id.btnEditRecord)

        val btnDelete: Button =
            findViewById(R.id.btnDeleteRecord)

        btnBack.setOnClickListener {
            finish()
        }

        btnEdit.setOnClickListener {
            showEditDialog()
        }

        btnDelete.setOnClickListener {
            showDeleteDialog()
        }

        if (billId == -1) {

            Toast.makeText(
                this,
                "Invalid bill record.",
                Toast.LENGTH_SHORT
            ).show()

            finish()

            return
        }

        loadBill()
    }

    private fun loadBill() {

        databaseHelper.getBillById(billId).use {

            if (it.moveToFirst()) {

                currentMonth = it.getString(
                    it.getColumnIndexOrThrow("month")
                )

                currentUnits = it.getInt(
                    it.getColumnIndexOrThrow("units")
                )

                currentRebate = it.getInt(
                    it.getColumnIndexOrThrow("rebate")
                )

                val total = it.getDouble(
                    it.getColumnIndexOrThrow("total_charges")
                )

                val finalCost = it.getDouble(
                    it.getColumnIndexOrThrow("final_cost")
                )

                tvMonth.text = currentMonth
                tvUnits.text = "$currentUnits kWh"
                tvRebate.text = "$currentRebate%"
                tvTotal.text = formatCurrency(total)
                tvFinal.text = formatCurrency(finalCost)
                val savings = BigDecimal.valueOf(total).subtract(BigDecimal.valueOf(finalCost))
                findViewById<TextView>(R.id.tvDetailSavings).text =
                    "Rebate savings: RM " + savings.setScale(2, RoundingMode.HALF_UP).toPlainString()

            } else {

                Toast.makeText(
                    this,
                    "Record not found.",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
        }
    }

    private fun showEditDialog() {

        val months = arrayOf(
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
        )

        val layout = LinearLayout(this)

        layout.orientation = LinearLayout.VERTICAL

        val padding =
            (24 * resources.displayMetrics.density).toInt()

        layout.setPadding(
            padding, padding, padding, padding
        )

        val monthLabel = TextView(this)
        monthLabel.text = "Select Month"

        val monthSpinner = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            months
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        monthSpinner.adapter = adapter

        monthSpinner.setSelection(
            months.indexOf(currentMonth).coerceAtLeast(0)
        )

        val unitsLabel = TextView(this)
        unitsLabel.text = "Electricity Usage (kWh)"

        val unitsInput = EditText(this)

        unitsInput.inputType =
            InputType.TYPE_CLASS_NUMBER

        unitsInput.setText(currentUnits.toString())

        val rebateLabel = TextView(this)

        rebateLabel.text =
            "Rebate Percentage: $currentRebate%"

        val rebateSlider = SeekBar(this)

        rebateSlider.max = 5

        rebateSlider.progress = currentRebate

        rebateSlider.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    rebateLabel.text =
                        "Rebate Percentage: $progress%"
                }

                override fun onStartTrackingTouch(
                    seekBar: SeekBar?
                ) {
                }

                override fun onStopTrackingTouch(
                    seekBar: SeekBar?
                ) {
                }
            }
        )

        layout.addView(monthLabel)
        layout.addView(monthSpinner)
        layout.addView(unitsLabel)
        layout.addView(unitsInput)
        layout.addView(rebateLabel)
        layout.addView(rebateSlider)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Bill Record")
            .setView(layout)
            .setPositiveButton("Save Changes", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener {

            val units =
                unitsInput.text.toString().trim().toIntOrNull()

            if (units == null || units !in 1..1000) {

                unitsInput.error =
                    "Enter a value between 1 and 1000 kWh."

                unitsInput.requestFocus()

                return@setOnClickListener
            }

            val month =
                monthSpinner.selectedItem.toString()

            val rebate = rebateSlider.progress
            var duplicateExists = false

            databaseHelper.getBillByMonth(month).use { cursor ->

                if (cursor.moveToFirst()) {

                    val existingId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                    )

                    if (existingId != billId) {

                        duplicateExists = true
                    }
                }
            }

            if (duplicateExists) {

                AlertDialog.Builder(this)

                    .setTitle("Record Already Exists")

                    .setMessage(
                        "An electricity bill for $month " +
                                "already exists.\n\n" +
                                "Please select another month or edit " +
                                "the existing $month record from Bill History."
                    )

                    .setPositiveButton("OK", null)

                    .show()

                return@setOnClickListener
            }

            val totalMills = when {

                units <= 200 ->
                    units * 218

                units <= 300 ->
                    (200 * 218) +
                            ((units - 200) * 334)

                units <= 600 ->
                    (200 * 218) +
                            (100 * 334) +
                            ((units - 300) * 516)

                else ->
                    (200 * 218) +
                            (100 * 334) +
                            (300 * 516) +
                            ((units - 600) * 546)
            }

            val total =
                BigDecimal.valueOf(totalMills.toLong(), 3)

            val rebateAmount = total.multiply(
                BigDecimal.valueOf(rebate.toLong())
            ).movePointLeft(2)

            val finalCost =
                total.subtract(rebateAmount)

            try {

                val result = databaseHelper.updateBill(
                    billId,
                    month,
                    units,
                    rebate,
                    total.toDouble(),
                    finalCost.toDouble()
                )

                if (result > 0) {

                    dialog.dismiss()

                    loadBill()

                    Toast.makeText(
                        this,
                        "Record updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Unable to update record.",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: SQLiteException) {

                Toast.makeText(
                    this,
                    "Database error. Update failed.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun showDeleteDialog() {

        AlertDialog.Builder(this)

            .setTitle("Delete Record")

            .setMessage(
                "Are you sure you want to delete " +
                        "this $currentMonth electricity bill? " +
                        "This action cannot be undone."
            )

            .setNegativeButton("Cancel", null)

            .setPositiveButton("Delete") { _, _ ->

                try {

                    val result =
                        databaseHelper.deleteBill(billId)

                    if (result > 0) {

                        Toast.makeText(
                            this,
                            "Record deleted successfully!",
                            Toast.LENGTH_SHORT
                        ).show()

                        finish()

                    } else {

                        Toast.makeText(
                            this,
                            "Unable to delete record.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: SQLiteException) {

                    Toast.makeText(
                        this,
                        "Database error. Delete failed.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            .show()
    }

    private fun formatCurrency(amount: Double): String {

        return "RM " + BigDecimal.valueOf(amount)
            .setScale(2, RoundingMode.HALF_UP)
            .toPlainString()
    }

    override fun onDestroy() {

        databaseHelper.close()

        super.onDestroy()
    }
}
