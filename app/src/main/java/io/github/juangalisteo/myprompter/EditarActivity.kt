package io.github.juangalisteo.myprompter

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.TextView
import androidx.activity.ComponentActivity

/** Pantalla 2: título, texto y duración. Guarda sola al salir, para no perder nada. */
class EditarActivity : ComponentActivity() {

    private val datos by lazy { BaseDatos.de(this) }
    private val titulo by lazy { findViewById<EditText>(R.id.titulo) }
    private val texto by lazy { findViewById<EditText>(R.id.texto) }

    private var guion = Guion()
    private var segundos = 60

    private val fijas = listOf(60, 120, 300)
    private val opciones = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.editar)

        val id = savedInstanceState?.getLong("id") ?: intent.getLongExtra("id", 0)
        guion = datos.buscar(id) ?: Guion()
        segundos = savedInstanceState?.getInt("segundos") ?: guion.segundos
        if (savedInstanceState == null) {
            titulo.setText(guion.titulo)
            texto.setText(guion.texto)
        }

        crearOpciones()
        prepararMenuTexto()
        texto.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) = Unit
            override fun afterTextChanged(s: Editable?) = refrescar()
        })

        findViewById<View>(R.id.volver).setOnClickListener { finish() }
        findViewById<View>(R.id.listo).setOnClickListener {
            if (hayTexto(R.string.falta_texto_guardar)) finish()
        }
        findViewById<View>(R.id.borrar).setOnClickListener { vaciar() }
        findViewById<View>(R.id.grabar).setOnClickListener { grabar() }
        findViewById<View>(R.id.pegar).setOnClickListener { pegar() }
        findViewById<View>(R.id.devolver).setOnClickListener {
            guion = guion.copy(hecho = false)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        ListaActivity.avisoPendiente?.let { mostrarAviso(it) }
        ListaActivity.avisoPendiente = null
        // Al volver de grabar, el guion puede haber pasado a «Hechos».
        datos.buscar(guion.id)?.let { guion = guion.copy(hecho = it.hecho) }
        refrescar()
    }

    override fun onPause() {
        super.onPause()
        guardar()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong("id", guion.id)
        outState.putInt("segundos", segundos)
    }

    /** El guion tal como está ahora en pantalla. */
    private fun actual(): Guion {
        val cuerpo = texto.text.toString().trim()
        return guion.copy(
            titulo = titulo.text.toString().trim()
                .ifEmpty { cuerpo.lineSequence().first().take(40) },
            texto = cuerpo,
            segundos = segundos,
        )
    }

    private fun guardar() {
        val nuevo = actual()
        if (nuevo.texto.isEmpty() && nuevo.titulo.isEmpty()) {
            // Se ha dejado en blanco: al salir se quita de la lista, y allí se puede deshacer.
            if (isFinishing && guion.id != 0L) {
                ListaActivity.recienEliminado = datos.buscar(guion.id)
                datos.borrar(guion.id)
            }
            return
        }
        guion = nuevo.copy(id = datos.guardar(nuevo))
    }

    /** Si no hay texto, lo avisa y devuelve falso. */
    private fun hayTexto(aviso: Int): Boolean {
        val hay = contarPalabras(texto.text.toString()) > 0
        if (!hay) mostrarAviso(aviso)
        return hay
    }

    private fun grabar() {
        if (!hayTexto(R.string.falta_texto)) return
        guardar()
        startActivity(Intent(this, GrabarActivity::class.java).putExtra("id", guion.id))
    }

    /** Mete en el recuadro el texto que haya copiado en el móvil. */
    private fun pegar() {
        val copiado = getSystemService(ClipboardManager::class.java).primaryClip
        val nuevo = if (copiado != null && copiado.itemCount > 0) {
            copiado.getItemAt(0).coerceToText(this).toString().trim()
        } else {
            ""
        }
        if (nuevo.isEmpty()) {
            mostrarAviso(R.string.nada_copiado)
        } else {
            texto.setText(nuevo)
        }
    }

    /** Deja el nombre y el texto en blanco, sin salir de la pantalla. */
    private fun vaciar() {
        val nombre = titulo.text.toString()
        val cuerpo = texto.text.toString()
        if (nombre.isEmpty() && cuerpo.isEmpty()) return
        titulo.setText("")
        texto.setText("")
        mostrarAviso(R.string.guion_vacio) {
            titulo.setText(nombre)
            texto.setText(cuerpo)
        }
    }

    /** Al mantener pulsado el texto: copiarlo entero, seleccionar un trozo o eliminarlo. */
    @SuppressLint("ClickableViewAccessibility")
    private fun prepararMenuTexto() {
        var toque = 0 to 0
        var seleccionar = false
        texto.setOnTouchListener { _, evento ->
            toque = evento.rawX.toInt() to evento.rawY.toInt()
            false
        }
        texto.setOnLongClickListener {
            if (seleccionar || texto.text.isEmpty() || texto.hasSelection()) {
                // Aquí manda Android: seleccionar palabras o pegar.
                seleccionar = false
                return@setOnLongClickListener false
            }
            mostrarMenu(
                texto,
                listOf(
                    Opcion(R.string.copiar, R.drawable.ic_copiar) {
                        copiarTexto(texto.text.toString())
                        mostrarAviso(R.string.copiado)
                    },
                    Opcion(R.string.seleccionar, R.drawable.ic_seleccionar) {
                        seleccionar = true
                        texto.requestFocus()
                        // Espera a que se cierre el menú.
                        texto.postDelayed({ texto.performLongClick() }, 150)
                    },
                    Opcion(R.string.eliminar, R.drawable.ic_papelera, peligro = true) {
                        val anterior = texto.text.toString()
                        texto.setText("")
                        mostrarAviso(R.string.texto_eliminado) { texto.setText(anterior) }
                    },
                ),
                toque,
            )
            true
        }
    }

    // --- Duración ---

    private fun crearOpciones() {
        val fila = findViewById<LinearLayout>(R.id.duraciones)
        val hueco = (6 * resources.displayMetrics.density).toInt()
        // Las duraciones fijas, después el reloj (otra) y por último «Sin límite», que es más ancha.
        for (i in 0..fijas.size + 1) {
            val ancho = if (i > fijas.size) 1.45f else 1f
            val opcion = TextView(ContextThemeWrapper(this, R.style.Opcion), null, 0, R.style.Opcion)
            val medidas = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, ancho)
            medidas.marginEnd = hueco
            fila.addView(opcion, medidas)
            opciones += opcion
            opcion.setOnClickListener {
                when {
                    i < fijas.size -> elegir(fijas[i])
                    i == fijas.size -> pedirOtra()
                    else -> elegir(SIN_LIMITE)
                }
            }
        }
    }

    private fun elegir(valor: Int) {
        segundos = valor
        refrescar()
    }

    private fun pedirOtra() {
        val actual = if (segundos == SIN_LIMITE) 60 else segundos
        fun rueda(textos: List<String>, valor: Int) = NumberPicker(this).apply {
            minValue = 0
            maxValue = textos.size - 1
            displayedValues = textos.toTypedArray()
            value = valor
        }
        val minutos = rueda(List(31) { "$it min" }, actual / 60)
        // Los segundos van de 5 en 5.
        val resto = rueda(List(12) { "${it * 5} s" }, actual % 60 / 5)
        val fila = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            addView(minutos)
            addView(resto)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.duracion)
            .setView(fila)
            .setNegativeButton(R.string.cancelar, null)
            .setPositiveButton(R.string.aceptar) { _, _ ->
                elegir((minutos.value * 60 + resto.value * 5).coerceAtLeast(10))
            }
            .show()
    }

    private fun refrescar() {
        opciones.forEachIndexed { i, opcion ->
            if (i < fijas.size) {
                opcion.text = textoDuracion(fijas[i])
                opcion.isSelected = segundos == fijas[i]
            } else if (i > fijas.size) {
                opcion.setText(R.string.sin_limite)
                opcion.isSelected = segundos == SIN_LIMITE
            } else {
                val propia = segundos != SIN_LIMITE && segundos !in fijas
                // Un reloj; al elegir un tiempo propio, muestra ese tiempo.
                opcion.text = if (propia) textoReloj(segundos) else ""
                opcion.foreground = if (propia) null else getDrawable(R.drawable.ic_reloj)
                opcion.foregroundGravity = Gravity.CENTER
                opcion.contentDescription =
                    if (propia) textoDuracion(segundos) else getString(R.string.otra)
                opcion.isSelected = propia
            }
        }
        findViewById<TextView>(R.id.ritmo).text =
            consejoTiempo(contarPalabras(texto.text.toString()), segundos)
        findViewById<View>(R.id.pegar).visibility =
            if (texto.text.isEmpty()) View.VISIBLE else View.GONE
        findViewById<TextView>(R.id.grabar)
            .setText(if (guion.hecho) R.string.volver_a_grabar else R.string.grabar)
        findViewById<View>(R.id.devolver).visibility =
            if (guion.hecho) View.VISIBLE else View.GONE
    }
}
