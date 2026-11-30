package com.example.practica_1_evaluable_santi

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import java.util.Locale
import kotlin.random.Random

/*
 * En esta Activity he creado un apartado de chistes
 * relacionados con el fútbol utilizando TextToSpeech.
 * Con una doble pulsación se reproduce un chiste aleatorio.
 */
class ChistesActivity : AppCompatActivity() {

    private lateinit var btnExample: Button
    private lateinit var btnVolver: Button
    private lateinit var progressBar: ProgressBar

    private lateinit var textToSpeech: TextToSpeech
    private lateinit var handler: Handler

    private val TOUCH_MAX_TIME = 500
    private var touchLastTime: Long = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chistes)

        initView()
        configureTextToSpeech()
        initHandler()
        initEvent()
    }

    private fun initView() {
        btnExample = findViewById(R.id.btnExample)
        btnVolver = findViewById(R.id.btn_volver)
        progressBar = findViewById(R.id.progressBar)
    }
    // Muestro una barra de carga durante tres segundos
    // antes de reproducir el mensaje de bienvenida.
    private fun initHandler() {

        handler = Handler(Looper.getMainLooper())

        progressBar.visibility = View.VISIBLE
        btnExample.visibility = View.GONE

        Thread {

            Thread.sleep(3000)

            handler.post {
                progressBar.visibility = View.GONE

                speakMeDescription(
                    "Bienvenido a los chistes de fútbol"
                )

                btnExample.visibility = View.VISIBLE
            }

        }.start()
    }
    // Configuro el idioma y la velocidad de la voz.
    private fun configureTextToSpeech() {

        textToSpeech = TextToSpeech(
            applicationContext,
            TextToSpeech.OnInitListener {

                if (it != TextToSpeech.ERROR) {
                    textToSpeech.language = Locale.getDefault()
                    textToSpeech.setSpeechRate(0.9f)
                }
            }
        )
    }

    private fun initEvent() {
        // Array donde guardo los diferentes chistes de fútbol.
        val chistes = arrayOf(
            "¿Por qué el futbolista llevó una escalera al partido? Porque quería subir en la clasificación.",
            "¿Qué hace un futbolista en una biblioteca? Busca un buen libro de jugadas.",
            "¿Por qué el balón fue al médico? Porque estaba desinflado.",
            "¿Cuál es el colmo de un portero? No poder parar un taxi.",
            "¿Por qué el árbitro llevó un lápiz al partido? Para dibujar las faltas."
        )

        btnExample.setOnClickListener {

            val currentTime = System.currentTimeMillis()
            // Compruebo si el usuario ha pulsado dos veces
            // en menos de 500 milisegundos.
            if (currentTime - touchLastTime < TOUCH_MAX_TIME) {

                val numero = Random.nextInt(0, chistes.size)

                executorDoubleTouch(chistes[numero])

            } else {

                speakMeDescription(
                    "Botón para escuchar un chiste de fútbol"
                )
            }

            touchLastTime = currentTime
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }
    // Convierto el texto recibido en voz.
    private fun speakMeDescription(s: String) {

        textToSpeech.speak(
            s,
            TextToSpeech.QUEUE_FLUSH,
            null,
            null
        )
    }

    private fun executorDoubleTouch(chiste: String) {
        speakMeDescription(chiste)
    }
    // Libero los recursos de TextToSpeech al cerrar la Activity.
    override fun onDestroy() {

        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }

        super.onDestroy()
    }
}