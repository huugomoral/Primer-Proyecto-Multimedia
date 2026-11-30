package com.example.practica_1_evaluable_santi

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView
    private lateinit var tvDatos: TextView
    private lateinit var btnBackConfig: Button
    private lateinit var btnCall: ImageButton
    private lateinit var btnWeb: ImageButton
    private lateinit var btnAlarm: ImageButton
    private lateinit var btnExtra: ImageButton
    private lateinit var btnDados: ImageButton
    private lateinit var btnChistes: ImageButton

    private var tiempo = 1
    private var dados = 1
    private var vibracion = true
    private var fecha = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initView()
        showData()
        initEvent()
    }

    private fun initView() {
        tvWelcome = findViewById(R.id.tv_welcome)
        tvDatos = findViewById(R.id.tv_datos)
        btnBackConfig = findViewById(R.id.btn_back_config)
        btnCall = findViewById(R.id.btn_call)
        btnWeb = findViewById(R.id.btn_web)
        btnAlarm = findViewById(R.id.btn_alarm)
        btnExtra = findViewById(R.id.btn_extra)
        btnDados = findViewById(R.id.btn_dados)
        btnChistes = findViewById(R.id.btn_chistes)
    }

    private fun showData() {

        val name = intent.getStringExtra("name") ?: ""

        tiempo = intent.getIntExtra("tiempo", 1)
        dados = intent.getIntExtra("dados", 1)
        vibracion = intent.getBooleanExtra("vibracion", true)
        fecha = intent.getStringExtra("fecha") ?: ""

        tvWelcome.text = getString(R.string.main_welcome, name)

        tvDatos.text = "Dados: $dados\nTiempo: $tiempo segundos"

        if (vibracion) {
            tvDatos.append("\nVibración activada")
        } else {
            tvDatos.append("\nVibración desactivada")
        }

        if (fecha != "") {
            tvDatos.append("\nPróxima partida: $fecha")
        }
    }

    private fun initEvent() {

        btnBackConfig.setOnClickListener {
            val intent = Intent(this, ConfigActivity::class.java)
            startActivity(intent)
        }

        btnCall.setOnClickListener {
            abrirCallActivity()
        }

        btnWeb.setOnClickListener {
            abrirWeb()
        }

        btnAlarm.setOnClickListener {
            setAlarm()
        }

        btnExtra.setOnClickListener {
            abrirCalculator()
        }

        btnDados.setOnClickListener {

            val intent = Intent(this, DadosActivity::class.java)

            intent.putExtra("dados", dados)
            intent.putExtra("tiempo", tiempo)

            startActivity(intent)
        }

        btnChistes.setOnClickListener {
            val intent = Intent(this, ChistesActivity::class.java)
            startActivity(intent)
        }
    }

    private fun abrirCallActivity() {

        val prefs = getSharedPreferences("config", MODE_PRIVATE)
        val phone = prefs.getString("phone", "") ?: ""

        val intent = Intent(this, CallActivity::class.java).apply {
            putExtra("phone", phone)
        }

        startActivity(intent)
    }

    private fun abrirWeb() {

        val url = getString(R.string.default_url)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            println("URL no disponible")
        }
    }

    private fun setAlarm() {

        val calendar = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 2)
        }

        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarm_subject))
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_VIBRATE, vibracion)
        }

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            println("Este dispositivo no tiene la aplicacion de reloj")
        }
    }

    private fun abrirCalculator() {

        val intent = Intent.makeMainSelectorActivity(
            Intent.ACTION_MAIN,
            Intent.CATEGORY_APP_CALCULATOR
        )

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            println("Este dispositivo no tiene la aplicacion de calculadora")
        }
    }
}