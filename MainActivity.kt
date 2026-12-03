package com.pediaanesth.calculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.InputType
import android.graphics.drawable.GradientDrawable
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private lateinit var ageInput: EditText
    private lateinit var ageUnit: Spinner
    private lateinit var weightInput: EditText
    private lateinit var hbInput: EditText
    private lateinit var targetHbInput: EditText
    private lateinit var result: TextView
    private lateinit var page: LinearLayout

    private val navy = Color.rgb(16, 45, 70)
    private val teal = Color.rgb(8, 127, 140)
    private val ink = Color.rgb(35, 48, 58)
    private val muted = Color.rgb(100, 115, 125)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).roundToInt()

    private fun rounded(color: Int, radius: Int = 14): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun buildUi() {
        val scroll = ScrollView(this).apply { setBackgroundColor(Color.rgb(246, 249, 251)) }
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(24))
        }
        scroll.addView(page)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(navy, 20)
            setPadding(dp(18), dp(20), dp(18), dp(20))
        }
        header.addView(TextView(this).apply {
            text = "♥  PediaAnesth Calculator"
            textSize = 22f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        })
        header.addView(TextView(this).apply {
            text = "Pediatric Anesthesia Assistant  •  Offline"
            textSize = 13f
            setTextColor(Color.rgb(205, 225, 235))
            setPadding(0, dp(6), 0, 0)
        })
        page.addView(header, matchWrap())

        page.addView(sectionTitle("DATA PASIEN"))
        ageInput = edit("Masukkan usia", "Contoh: 11", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        page.addView(label("Usia pasien"))
        page.addView(ageInput, matchWrap())
        ageUnit = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Bulan", "Hari", "Tahun"))
        }
        page.addView(ageUnit, matchWrap())

        page.addView(label("Berat badan aktual (kg) • kosongkan untuk estimasi"))
        weightInput = edit("Berat badan aktual (opsional)", "Contoh: 9", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        page.addView(weightInput, matchWrap())

        page.addView(sectionTitle("PERHITUNGAN HEMATOLOGI"))
        page.addView(label("Hb awal (g/dL) • opsional"))
        hbInput = edit("Hb awal", "Contoh: 8", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        page.addView(hbInput, matchWrap())
        page.addView(label("Hb target minimal (g/dL) • untuk MABL"))
        targetHbInput = edit("Hb target", "Isi sesuai keputusan klinis", InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL)
        page.addView(targetHbInput, matchWrap())

        val button = Button(this).apply {
            text = "HITUNG"
            textSize = 16f
            setTextColor(Color.WHITE)
            background = rounded(teal, 14)
            isAllCaps = false
            setOnClickListener { calculate() }
        }
        val bp = LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18) }
        page.addView(button, bp)

        page.addView(sectionTitle("HASIL PERHITUNGAN"))
        result = TextView(this).apply {
            text = "Masukkan usia pasien, lalu tekan HITUNG."
            textSize = 15f
            setTextColor(ink)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            background = rounded(Color.WHITE, 16)
        }
        page.addView(result, matchWrap())

        val warning = TextView(this).apply {
            text = "CATATAN KESELAMATAN\nEstimasi berat badan berdasarkan usia hanya pendekatan kasar dan tidak menggantikan penimbangan. EBV dan MABL adalah estimasi, bukan instruksi transfusi atau batas perdarahan yang otomatis aman. Verifikasi dengan kondisi klinis, Hb/Ht, hemodinamik, jenis operasi, komorbid, serta protokol setempat."
            textSize = 12f
            setTextColor(muted)
            setPadding(dp(4), dp(14), dp(4), 0)
        }
        page.addView(warning, matchWrap())
        setContentView(scroll)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }

    private fun sectionTitle(s: String) {
        val t = TextView(this).apply {
            text = s
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(teal)
            setPadding(0, dp(20), 0, dp(8))
        }
        page.addView(t)
    }

    private fun label(s: String) {
        val t = TextView(this).apply {
            text = s
            textSize = 13f
            setTextColor(ink)
            setPadding(0, dp(6), 0, dp(6))
        }
        page.addView(t)
    }

    private fun edit(hintText: String, example: String, type: Int): EditText =
        EditText(this).apply {
            hint = hintText
            setTextSize(15f)
            inputType = type
            singleLine = true
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = rounded(Color.WHITE, 12)
        }

    private fun calculate() {
        val age = ageInput.text.toString().toDoubleOrNull()
        if (age == null || age < 0) {
            result.text = "Masukkan usia pasien yang valid."
            return
        }

        val unit = ageUnit.selectedItem.toString()
        val ageMonths = when (unit) {
            "Hari" -> age / 30.4375
            "Tahun" -> age * 12.0
            else -> age
        }
        val ageYears = ageMonths / 12.0

        val actualWeight = weightInput.text.toString().replace(",", ".").toDoubleOrNull()
        val estimatedWeight: Double? = when {
            ageMonths < 1.0 -> null
            ageMonths <= 12.0 -> (ageMonths + 9.0) / 2.0
            ageYears <= 5.0 -> (2.0 * ageYears) + 8.0
            ageYears <= 12.0 -> (3.0 * ageYears) + 7.0
            else -> null
        }

        val weight = actualWeight ?: estimatedWeight
        if (weight == null || weight <= 0) {
            result.text = "Untuk usia ini, masukkan berat badan aktual. Estimasi berat badan tidak disediakan karena rumus sederhana tidak sesuai."
            return
        }

        val ebvLow: Double
        val ebvHigh: Double
        val ebvFactor: Double
        val ageGroup: String
        when {
            ageMonths < 1.0 -> { ebvLow = 85.0; ebvHigh = 90.0; ebvFactor = 87.5; ageGroup = "Neonatus" }
            ageMonths < 12.0 -> { ebvLow = 75.0; ebvHigh = 80.0; ebvFactor = 80.0; ageGroup = "Bayi" }
            ageYears < 12.0 -> { ebvLow = 70.0; ebvHigh = 75.0; ebvFactor = 75.0; ageGroup = "Anak" }
            else -> { ebvLow = 65.0; ebvHigh = 70.0; ebvFactor = 70.0; ageGroup = "Remaja" }
        }

        val ebv = weight * ebvFactor
        val ebvMin = weight * ebvLow
        val ebvMax = weight * ebvHigh
        val hb = hbInput.text.toString().replace(",", ".").toDoubleOrNull()
        val target = targetHbInput.text.toString().replace(",", ".").toDoubleOrNull()

        val sb = StringBuilder()
        sb.append("USIA: ${fmt(age)} $unit ($ageGroup)\n")
        if (actualWeight != null) {
            sb.append("Berat badan: ${fmt(weight)} kg (aktual)\n")
        } else {
            sb.append("Estimasi berat badan: ${fmt(weight)} kg (rumus usia, perlu verifikasi)\n")
        }
        sb.append("\nESTIMATED BLOOD VOLUME (EBV)\n")
        sb.append("Faktor perhitungan: ${fmt(ebvFactor)} mL/kg\n")
        sb.append("EBV perkiraan: ${fmt(ebv)} mL\n")
        sb.append("Kisaran referensi: ${fmt(ebvMin)}–${fmt(ebvMax)} mL\n")
        sb.append("\nESTIMASI KEHILANGAN DARAH\n")
        listOf(5, 10, 15, 20, 25, 30).forEach { p ->
            sb.append("$p% EBV: ${fmt(ebv * p / 100.0)} mL\n")
        }

        sb.append("\nMAXIMUM ALLOWABLE BLOOD LOSS (MABL)\n")
        if (hb != null && target != null) {
            if (hb <= 0 || target <= 0 || target >= hb) {
                sb.append("Tidak dapat dihitung: Hb target harus lebih rendah dari Hb awal dan keduanya harus > 0.\n")
            } else {
                val mabl = ebv * (hb - target) / hb
                sb.append("Rumus: EBV × (Hb awal − Hb target) / Hb awal\n")
                sb.append("MABL estimasi: ${fmt(mabl)} mL\n")
                sb.append("Perhitungan memakai EBV titik tengah ${fmt(ebvFactor)} mL/kg.\n")
            }
        } else {
            sb.append("Masukkan Hb awal dan Hb target untuk menghitung MABL.\n")
        }
        sb.append("\nPENTING: MABL bukan ambang transfusi otomatis. Interpretasikan bersama kondisi klinis, tren perdarahan, hemodinamik, oksigenasi, koagulasi, dan kebijakan klinis.")
        result.text = sb.toString()
    }

    private fun fmt(v: Double): String = String.format(Locale.getDefault(), "%.1f", v)
}
