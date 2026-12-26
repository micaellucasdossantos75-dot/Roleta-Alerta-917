package com.example.roletaalerta

import android.app.Activity
import android.os.Bundle
import android.media.ToneGenerator
import android.media.AudioManager
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.text.InputType

class MainActivity : Activity() {
    private val region17 = setOf(0,2,4,6,8,11,13,15,17,19,21,23,25,26,27,30,32,34,36)
    private val region9 = setOf(1,3,5,7,9,10,12,14,16,18,20,22,24,26,28,29,31,33,35)
    private var pendingRegion: Int? = null
    private var reds = 0
    private val tone by lazy { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100) }
    private lateinit var status: TextView
    private lateinit var history: TextView
    private lateinit var count: TextView
    private val entries = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(Color.rgb(18, 20, 24))
        }
        fun label(s: String, size: Float = 18f) = TextView(this).apply {
            text = s; textSize = size; setTextColor(Color.WHITE); setPadding(0, 10, 0, 10)
        }
        root.addView(label("ROLETA ALERTA 9/17", 24f))
        root.addView(label("Digite o número que saiu na roleta (0 a 36)."))
        val input = EditText(this).apply {
            hint = "Número 0–36"; inputType = InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.WHITE); setHintTextColor(Color.LTGRAY)
        }
        root.addView(input)
        val add = Button(this).apply { text = "Registrar resultado" }
        root.addView(add)
        status = label("Aguardando resultado")
        root.addView(status)
        count = label("RED consecutivos: 0")
        root.addView(count)
        root.addView(label("Histórico"))
        history = label("Nenhum resultado ainda", 14f)
        root.addView(history)
        val reset = Button(this).apply { text = "Zerar ciclo" }
        root.addView(reset)
        add.setOnClickListener {
            val n = input.text.toString().toIntOrNull()
            if (n == null || n !in 0..36) {
                status.text = "Digite um número válido de 0 a 36."
                return@setOnClickListener
            }
            process(n)
            input.text.clear()
        }
        reset.setOnClickListener {
            pendingRegion = null; reds = 0; entries.clear()
            status.text = "Ciclo zerado. Aguardando resultado."
            count.text = "RED consecutivos: 0"
            history.text = "Nenhum resultado ainda"
        }
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun process(n: Int) {
        val previous = pendingRegion
        if (previous != null) {
            val green = if (previous == 17) n in region17 else n in region9
            if (green) {
                reds = 0
                status.text = "GREEN — região $previous acertou. Contagem zerada."
            } else {
                reds++
                status.text = "RED — região $previous não cobriu $n."
                if (reds >= 2) {
                    tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 900)
                    status.append("\nALERTA: 2 RED consecutivos. Verifique antes de qualquer aposta.")
                    reds = 0
                }
            }
            pendingRegion = null
        } else {
            status.text = "Resultado $n registrado. Aguardando próximo resultado."
        }
        val in17 = n in region17
        val in9 = n in region9
        pendingRegion = when {
            in17 && !in9 -> 17
            in9 && !in17 -> 9
            in17 && in9 -> 9 // número 26 pertence às duas listas; escolha provisória
            else -> null
        }
        if (pendingRegion != null) status.append("\nPróxima simulação: região $pendingRegion.")
        count.text = "RED consecutivos: $reds"
        entries.add(0, n.toString())
        history.text = entries.take(30).joinToString("  •  ")
    }

    override fun onDestroy() {
        tone.release()
        super.onDestroy()
    }
}
