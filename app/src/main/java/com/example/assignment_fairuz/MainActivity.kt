package com.example.assignment_fairuz

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteException
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import java.math.BigDecimal
import java.math.RoundingMode

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerMonth: Spinner
    private lateinit var etUnits: EditText
    private lateinit var seekBarRebate: SeekBar
    private lateinit var tvRebate: TextView
    private lateinit var tvTotalCharges: TextView
    private lateinit var tvFinalCost: TextView
    private lateinit var btnCalculate: Button
    private lateinit var btnSave: Button
    private lateinit var btnHistory: Button
    private lateinit var btnAbout: Button

    private lateinit var databaseHelper: DatabaseHelper

    private var rebatePercentage = 0

    private var calculatedMonth = ""
    private var calculatedUnits = 0
    private var calculatedRebate = 0

    private var calculatedTotal = BigDecimal.ZERO
    private var calculatedFinal = BigDecimal.ZERO

    private var isCalculated = false

    override fun onCreate(savedInstanceState: Bundle?) {

        AppCompatDelegate.setDefaultNightMode(
            AppCompatDelegate.MODE_NIGHT_NO
        )

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_main)

        supportActionBar?.hide()

        androidx.core.view.WindowCompat
            .getInsetsController(window, window.decorView)
            .isAppearanceLightStatusBars = false

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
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

        spinnerMonth = findViewById(R.id.spinnerMonth)
        etUnits = findViewById(R.id.etUnits)
        seekBarRebate = findViewById(R.id.seekBarRebate)
        tvRebate = findViewById(R.id.tvRebate)
        tvTotalCharges = findViewById(R.id.tvTotalCharges)
        tvFinalCost = findViewById(R.id.tvFinalCost)
        btnCalculate = findViewById(R.id.btnCalculate)
        btnSave = findViewById(R.id.btnSave)
        btnHistory = findViewById(R.id.btnHistory)
        btnAbout = findViewById(R.id.btnAbout)
        findViewById<Button>(R.id.btnCalculator)
            .setOnClickListener {
                findViewById<android.widget.ScrollView>(
                    R.id.calculatorScroll
                ).smoothScrollTo(0, 0)
            }

        btnSave.isEnabled = false

        val months = arrayOf(
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            months
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerMonth.adapter = adapter

        spinnerMonth.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    clearResult()
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        seekBarRebate.max = 5

        seekBarRebate.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {

                    rebatePercentage = progress

                    tvRebate.text =
                        "$progress%"

                    clearResult()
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

        etUnits.doAfterTextChanged {

            etUnits.error = null

            clearResult()
        }

        btnCalculate.setOnClickListener {

            calculateBill()
        }

        btnSave.setOnClickListener {

            saveBill()
        }

        btnHistory.setOnClickListener {

            val intent = Intent(
                this,
                HistoryActivity::class.java
            )

            startActivity(intent)
        }

        btnAbout.setOnClickListener {

            val intent = Intent(
                this,
                AboutActivity::class.java
            )

            startActivity(intent)
        }
    }

    private fun clearResult() {

        tvTotalCharges.text = "RM 0.00"
        tvFinalCost.text = "RM 0.00"
        findViewById<TextView>(R.id.tvSavings).text = "Rebate savings: RM 0.00"

        btnSave.isEnabled = false

        isCalculated = false
    }

    private fun calculateBill() {

        val input = etUnits.text.toString().trim()

        if (input.isEmpty()) {

            etUnits.error =
                "Please enter electricity usage."

            etUnits.requestFocus()

            return
        }

        val units = input.toIntOrNull()

        if (units == null || units !in 1..1000) {

            etUnits.error =
                "Please enter a value between 1 and 1000 kWh."

            etUnits.requestFocus()

            return
        }

        etUnits.error = null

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

        val totalCharges =
            BigDecimal.valueOf(totalMills.toLong(), 3)

        val rebateAmount = totalCharges.multiply(
            BigDecimal.valueOf(
                rebatePercentage.toLong()
            )
        ).movePointLeft(2)

        val finalCost =
            totalCharges.subtract(rebateAmount)

        calculatedMonth =
            spinnerMonth.selectedItem.toString()

        calculatedUnits = units

        calculatedRebate = rebatePercentage

        calculatedTotal = totalCharges

        calculatedFinal = finalCost

        tvTotalCharges.text =
            formatCurrency(totalCharges)

        tvFinalCost.text =
            formatCurrency(finalCost)

        findViewById<TextView>(R.id.tvSavings).text =
            "Rebate savings: ${formatCurrency(rebateAmount)}"

        isCalculated = true

        btnSave.isEnabled = true

        hideKeyboard()

        Toast.makeText(
            this,
            "Bill calculated successfully.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun saveBill() {

        if (!isCalculated) {

            Toast.makeText(
                this,
                "Please calculate your bill first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            var existingId = -1
            var existingCost = 0.0

            databaseHelper.getBillByMonth(
                calculatedMonth
            ).use { cursor ->

                if (cursor.moveToFirst()) {

                    existingId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                    )

                    existingCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("final_cost")
                    )
                }
            }

            if (existingId != -1) {

                val oldAmount = formatCurrency(
                    BigDecimal.valueOf(existingCost)
                )

                val newAmount = formatCurrency(
                    calculatedFinal
                )

                AlertDialog.Builder(this)

                    .setTitle("Record Already Exists")

                    .setMessage(
                        "An electricity bill for " +
                                "$calculatedMonth already exists.\n\n" +
                                "Existing final cost: $oldAmount\n" +
                                "New final cost: $newAmount\n\n" +
                                "Do you still want to replace " +
                                "the existing record?"
                    )

                    .setNegativeButton("Cancel", null)

                    .setPositiveButton("Replace") { _, _ ->

                        replaceExistingBill(existingId)
                    }

                    .show()

            } else {

                val result = databaseHelper.insertBill(
                    calculatedMonth,
                    calculatedUnits,
                    calculatedRebate,
                    calculatedTotal.toDouble(),
                    calculatedFinal.toDouble()
                )

                if (result != -1L) {

                    Toast.makeText(
                        this,
                        "Bill saved successfully!",
                        Toast.LENGTH_LONG
                    ).show()

                    btnSave.isEnabled = false
                    isCalculated = false

                } else {

                    Toast.makeText(
                        this,
                        "Unable to save bill.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

        } catch (e: SQLiteException) {

            Toast.makeText(
                this,
                "Database error. Unable to save bill.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun replaceExistingBill(id: Int) {

        try {

            val result = databaseHelper.updateBill(
                id,
                calculatedMonth,
                calculatedUnits,
                calculatedRebate,
                calculatedTotal.toDouble(),
                calculatedFinal.toDouble()
            )

            if (result > 0) {

                Toast.makeText(
                    this,
                    "Existing bill replaced successfully!",
                    Toast.LENGTH_LONG
                ).show()

                btnSave.isEnabled = false
                isCalculated = false

            } else {

                Toast.makeText(
                    this,
                    "Unable to replace record.",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (e: SQLiteException) {

            Toast.makeText(
                this,
                "Database error. Replacement failed.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun formatCurrency(
        amount: BigDecimal
    ): String {

        return "RM " + amount.setScale(
            2,
            RoundingMode.HALF_UP
        ).toPlainString()
    }

    private fun hideKeyboard() {

        val view: View? = currentFocus

        if (view != null) {

            val manager = getSystemService(
                Context.INPUT_METHOD_SERVICE
            ) as InputMethodManager

            manager.hideSoftInputFromWindow(
                view.windowToken,
                0
            )

            view.clearFocus()
        }
    }

    override fun onDestroy() {

        databaseHelper.close()

        super.onDestroy()
    }
}