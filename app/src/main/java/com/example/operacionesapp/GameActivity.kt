package com.example.operacionesapp

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.operacionesapp.config.GameLevel

class GameActivity : AppCompatActivity() {

    private var points = 0
    private var correctAnswer = 0
    private lateinit var nivel: GameLevel
    private lateinit var btnRes1: Button
    private lateinit var btnRes2: Button
    private lateinit var btnRes3: Button
    private lateinit var btnRes4: Button
    private lateinit var tvOperacion: TextView
    private lateinit var tvPuntaje: TextView
    private lateinit var tvTiempo: TextView
    private lateinit var timer: CountDownTimer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)
        tvPuntaje=findViewById(R.id.tvPuntaje)
        tvOperacion = findViewById(R.id.tvOperacion)
        tvTiempo = findViewById(R.id.tvTiempo)


        // inicializas aquí todos los botones
        btnRes1 = findViewById(R.id.btnRes1)
        btnRes2 = findViewById(R.id.btnRes2)
        btnRes3 = findViewById(R.id.btnRes3)
        btnRes4 = findViewById(R.id.btnRes4)

        val nivelString = intent.getStringExtra("level") ?: GameLevel.EASY.name
        nivel = GameLevel.valueOf(nivelString)

        generateOperation(nivel)
        startTimer()

        btnRes1.setOnClickListener { verify(btnRes1.text.toString().toInt()) }
        btnRes2.setOnClickListener { verify(btnRes2.text.toString().toInt()) }
        btnRes3.setOnClickListener { verify(btnRes3.text.toString().toInt()) }
        btnRes4.setOnClickListener { verify(btnRes4.text.toString().toInt()) }
    }

    fun generateOperation(nivel: GameLevel) {
        val num1: Int
        val num2: Int
        val operacion: Char
        when (nivel) {
            GameLevel.EASY -> {
                num1 = (1..10).random()
                num2 = (1..10).random()
                operacion = listOf('+', '-').random()
            }

            GameLevel.MEDIUM -> {
                num1 = (1..20).random()
                num2 = (1..20).random()
                operacion = listOf('+', '-', '*').random()
            }

            GameLevel.HARD -> {
                num1 = (1..50).random()
                num2 = (1..50).random()
                operacion = listOf('+', '-', '*', '/').random()
            }
        }

        correctAnswer = when (operacion) {
            '+' -> num1 + num2
            '-' -> num1 - num2
            '*' -> num1 * num2
            '/' -> num1 / num2  // división entera
            else -> 0
        }
        tvOperacion.text = "$num1 $operacion $num2 = ?"

        // genera opciones con la respuesta correcta mezclada
        val opciones = mutableListOf(
            correctAnswer,
            correctAnswer + (1..5).random(),
            correctAnswer - (1..5).random(),
            correctAnswer + (6..10).random()
        ).shuffled()

        updateButtons(opciones)
    }

    fun verify(userAnswer: Int) {
        if (userAnswer == correctAnswer) {
            points++  // suma 1 al puntaje
            tvPuntaje.text = "Puntaje: $points"
            Toast.makeText(this, "¡Correcto!", Toast.LENGTH_SHORT).show()
        }else{
            Toast.makeText(this, "Incorrecto", Toast.LENGTH_SHORT).show()
        }
        generateOperation(nivel)  // genera nueva pregunta
    }

    fun updateButtons(opciones: List<Int>) {
        btnRes1.text = opciones[0].toString()
        btnRes2.text = opciones[1].toString()
        btnRes3.text = opciones[2].toString()
        btnRes4.text = opciones[3].toString()
    }

    private fun startTimer() {
        timer = object : CountDownTimer(60000, 1000) {
            // se llama cada segundo
            override fun onTick(millisUntilFinished: Long) {
                val segundos = millisUntilFinished / 1000
                val minutos = segundos / 60
                val segsRestantes = segundos % 60

                // formato 00:00
                tvTiempo.text = String.format("%02d:%02d", minutos, segsRestantes)
            }

            // se llama cuando llega a 0
            override fun onFinish() {
                tvTiempo.text = "00:00"
                endGame()
            }
        }.start()
    }

    private fun endGame() {
        // deshabilita los botones al terminar
        btnRes1.isEnabled = false
        btnRes2.isEnabled = false
        btnRes3.isEnabled = false
        btnRes4.isEnabled = false

        saveRecord()
        // muestra el resultado final
        AlertDialog.Builder(this)
            .setTitle("¡Tiempo!")
            .setMessage("Tu puntaje fue: $points")
            .setPositiveButton("Volver") { _, _ ->
                finish()  // regresa a MainActivity
            }
            .setNegativeButton("Salir") { _, _ ->
                finishAffinity()  // cierra toda la app
            }
            .setCancelable(false)
            .show()
    }

    private fun saveRecord() {
        val prefs = getSharedPreferences("game_prefs", MODE_PRIVATE)

        // obtener historial existente como JSON string
        val historialJson = prefs.getString("historial", "[]")!!
        val lista = historialJson
            .removeSurrounding("[", "]")
            .split("||")
            .filter { it.isNotBlank() }
            .toMutableList()

        // formato: "puntos,nivel,fecha"
        val fecha = java.text.SimpleDateFormat(
            "dd/MM/yyyy HH:mm", java.util.Locale.getDefault()
        ).format(java.util.Date())

        lista.add("$points|${nivel.name}|$fecha")

        prefs.edit().putString("historial", "[${lista.joinToString("||")}]").apply()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer.cancel()
    }

}