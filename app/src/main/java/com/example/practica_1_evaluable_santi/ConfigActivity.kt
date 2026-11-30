package com.example.practica_1_evaluable_santi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import android.app.DatePickerDialog
import java.util.Calendar

class ConfigActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var btnSave: Button
    private lateinit var spinner: Spinner
    private lateinit var radioGroup: RadioGroup
    private lateinit var checkVibracion: CheckBox
    private lateinit var progressBar: ProgressBar

    private lateinit var btnFecha: Button

    private lateinit var tvFecha: TextView

    private var tiempo = 1
    private var dados = 1
    private var vibracion = true
    private var fecha = ""

    private val scope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_config)

        initView()
        initAdapter()
        loadSavedData()
        initEvent()
    }

    private fun initView() {
        etName = findViewById(R.id.et_name)
        etPhone = findViewById(R.id.et_phone)
        btnSave = findViewById(R.id.btn_save)
        spinner = findViewById(R.id.spinner_tiempo)
        radioGroup = findViewById(R.id.radio_group)
        checkVibracion = findViewById(R.id.check_vibracion)
        progressBar = findViewById(R.id.progress_bar)
        btnFecha = findViewById(R.id.btn_fecha)
        tvFecha = findViewById(R.id.tv_fecha)
    }

    private fun initAdapter() {
        val tiempos = arrayOf("1", "2", "3")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            tiempos
        )

        spinner.adapter = adapter
    }

    private fun loadSavedData() {
        val prefs = getSharedPreferences("config", MODE_PRIVATE)

        etName.setText(prefs.getString("name", ""))
        etPhone.setText(prefs.getString("phone", ""))
        fecha = prefs.getString("fecha", "") ?: ""

        if (fecha != "") {
            tvFecha.text = fecha
        }
    }

    private fun seleccionarFecha() {

        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(
            this,
            { view, ano, mes, dia ->

                fecha = "$dia/${mes + 1}/$ano"
                tvFecha.text = fecha

            },
            year,
            month,
            day
        )

        datePicker.show()
    }

    private fun initEvent() {

        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    tiempo = position + 1
                }

                override fun onNothingSelected(
                    parent: AdapterView<*>?
                ) {
                }
            }

        radioGroup.setOnCheckedChangeListener { group, checkedId ->

            if (checkedId == R.id.radio_uno) {
                dados = 1
            } else {
                dados = 3
            }
        }

        checkVibracion.setOnCheckedChangeListener { button, isChecked ->
            vibracion = isChecked
        }

        btnSave.setOnClickListener {

            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {

                Toast.makeText(
                    this,
                    getString(R.string.msg_fill_fields),
                    Toast.LENGTH_LONG
                ).show()

            } else {

                val prefs = getSharedPreferences("config", MODE_PRIVATE)

                prefs.edit()
                    .putString("name", name)
                    .putString("phone", phone)
                    .putString("fecha", fecha)
                    .apply()

                progressBar.visibility = View.VISIBLE
                btnSave.visibility = View.GONE

                scope.launch {

                    delay(2000)

                    progressBar.visibility = View.GONE
                    btnSave.visibility = View.VISIBLE

                    val intent = Intent(
                        this@ConfigActivity,
                        MainActivity::class.java
                    )

                    intent.putExtra("name", name)
                    intent.putExtra("tiempo", tiempo)
                    intent.putExtra("dados", dados)
                    intent.putExtra("vibracion", vibracion)
                    intent.putExtra("fecha", fecha)

                    startActivity(intent)
                }
            }
        }
        btnFecha.setOnClickListener {
            seleccionarFecha()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}