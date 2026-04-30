package com.example.operacionesapp

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.operacionesapp.config.GameLevel

class HistoryActivity : AppCompatActivity() {

    private lateinit var tvPromedioGeneral: TextView
    private lateinit var tvPromedioEasy: TextView
    private lateinit var tvPromedioMedium: TextView
    private lateinit var tvPromedioHard: TextView
    private lateinit var tvEmpty: TextView
    private lateinit var llContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        tvPromedioGeneral = findViewById(R.id.tvPromedioGeneral)
        tvPromedioEasy = findViewById(R.id.tvPromedioEasy)
        tvPromedioMedium = findViewById(R.id.tvPromedioMedium)
        tvPromedioHard = findViewById(R.id.tvPromedioHard)
        tvEmpty = findViewById(R.id.tvEmpty)
        llContainer = findViewById(R.id.llContainer)

        val records = loadRecords()

        if (records.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
        } else {
            tvEmpty.visibility = View.GONE
            mostrarRegistros(records)
        }

        calcularPromedios(records)


    }

    private fun loadRecords(): List<Triple<Int, String, String>> {
        val prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)
        val historialJson = prefs.getString("historial", "[]")!!
        return historialJson
            .removeSurrounding("[", "]")
            .split("||")
            .filter { it.isNotBlank() }
            .mapNotNull {
                try {
                    val parts = it.split("|")
                    Triple(parts[0].toInt(), parts[1], parts[2])
                } catch (e: Exception) {
                    null
                }
            }
            .reversed()  // más reciente primero
    }

    private fun calcularPromedios(records: List<Triple<Int, String, String>>) {
        if (records.isEmpty()) {
            tvPromedioGeneral.text = "Promedio general: -"
            tvPromedioEasy.text = "Fácil: -"
            tvPromedioMedium.text = "Intermedio: -"
            tvPromedioHard.text = "Avanzado: -"
            return
        }

        val general = records.map { it.first }.average()
        val easy = records.filter { it.second == GameLevel.EASY.name }.map { it.first }
        val medium = records.filter { it.second == GameLevel.MEDIUM.name }.map { it.first }
        val hard = records.filter { it.second == GameLevel.HARD.name }.map { it.first }

        tvPromedioGeneral.text = "Promedio general: ${"%.1f".format(general)}"
        tvPromedioEasy.text = "Fácil: ${if (easy.isEmpty()) "-" else "%.1f".format(easy.average())}"
        tvPromedioMedium.text = "Intermedio: ${if (medium.isEmpty()) "-" else "%.1f".format(medium.average())}"
        tvPromedioHard.text = "Avanzado: ${if (hard.isEmpty()) "-" else "%.1f".format(hard.average())}"
    }

    private fun mostrarRegistros(records: List<Triple<Int, String, String>>) {
        llContainer.removeAllViews()

        records.forEach { record ->
            val item = layoutInflater.inflate(R.layout.item_record, llContainer, false)
            item.findViewById<TextView>(R.id.tvNivel).text = when(record.second) {
                "EASY" -> "Fácil"
                "MEDIUM" -> "Intermedio"
                "HARD" -> "Avanzado"
                else -> record.second
            }
            item.findViewById<TextView>(R.id.tvPuntos).text = "Puntaje: ${record.first}"
            item.findViewById<TextView>(R.id.tvFecha).text = record.third
            llContainer.addView(item)
        }
    }
}