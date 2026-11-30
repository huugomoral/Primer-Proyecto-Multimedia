package com.example.practica_1_evaluable_santi

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.*
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/*
 * En esta Activity he creado un juego de dados.
 * El número de dados y el tiempo entre tiradas
 * dependen de las opciones elegidas en configuración.
 */

class DadosActivity : AppCompatActivity() {


    private lateinit var imageButton: ImageButton
    private lateinit var dado1: ImageView
    private lateinit var dado2: ImageView
    private lateinit var dado3: ImageView
    private lateinit var txtResultado: TextView
    private lateinit var btnVolver: Button

    private var sum = 0
    private var dados = 1
    private var tiempo = 1

    private lateinit var handler: Handler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dados)

        handler = Handler(Looper.getMainLooper())

        initView()
        showData()
        initEvent()
    }

    private fun initView() {
        imageButton = findViewById(R.id.imageButton)
        dado1 = findViewById(R.id.imagview_dado1)
        dado2 = findViewById(R.id.imagview_dado2)
        dado3 = findViewById(R.id.imagview_dado3)
        txtResultado = findViewById(R.id.txt_resultado)
        btnVolver = findViewById(R.id.btn_volver)
    }

    private fun showData() {

        dados = intent.getIntExtra("dados", 1)
        tiempo = intent.getIntExtra("tiempo", 1)

        if (dados == 1) {
            dado2.visibility = View.GONE
            dado3.visibility = View.GONE
        }
    }

    private fun initEvent() {

        txtResultado.visibility = View.INVISIBLE

        imageButton.setOnClickListener {
            txtResultado.visibility = View.INVISIBLE
            imageButton.isEnabled = false
            game()
        }

        btnVolver.setOnClickListener {
            finish()
        }
    }

    private fun game() {
        sheduleRun()
    }
    // Utilizo Executors para realizar las tiradas
    // dejando un tiempo entre cada una.
    private fun sheduleRun() {

        val schedulerExecutor =
            Executors.newSingleThreadScheduledExecutor()

        val msc = tiempo * 1000

        for (i in 1..5) {

            schedulerExecutor.schedule(
                {
                    handler.post {
                        throwDadoInTime()
                    }
                },
                msc * i.toLong(),
                TimeUnit.MILLISECONDS
            )
        }

        schedulerExecutor.schedule(
            {
                handler.post {
                    viewResult()
                }
            },
            msc * 7.toLong(),
            TimeUnit.MILLISECONDS
        )

        schedulerExecutor.shutdown()
    }

    private fun throwDadoInTime() {

        val numDados = Array(dados) {
            Random.nextInt(1, 7)
        }

        val imagViews: Array<ImageView> =
            arrayOf(dado1, dado2, dado3)

        sum = numDados.sum()

        for (i in 0..dados - 1) {
            selectView(imagViews[i], numDados[i])
        }
    }

    private fun selectView(imgV: ImageView, v: Int) {

        when (v) {
            1 -> imgV.setImageResource(R.drawable.dado1)
            2 -> imgV.setImageResource(R.drawable.dado2)
            3 -> imgV.setImageResource(R.drawable.dado3)
            4 -> imgV.setImageResource(R.drawable.dado4)
            5 -> imgV.setImageResource(R.drawable.dado5)
            6 -> imgV.setImageResource(R.drawable.dado6)
        }
    }
    // Calculo la suma de los dados y muestro el resultado final.
    private fun viewResult() {
        txtResultado.text = sum.toString()
        txtResultado.visibility = View.VISIBLE
        imageButton.isEnabled = true
    }
}