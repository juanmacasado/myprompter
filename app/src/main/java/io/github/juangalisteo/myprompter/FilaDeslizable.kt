package io.github.juangalisteo.myprompter

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.FrameLayout
import kotlin.math.abs

/**
 * Tarjeta que se desliza a la izquierda para eliminar. Un poco: se queda abierta con la
 * papelera a la vista. Hasta más de la mitad: se elimina al soltar.
 */
class FilaDeslizable(context: Context, atributos: AttributeSet?) :
    FrameLayout(context, atributos) {

    var alEliminar: () -> Unit = {}
    var alAbrir: (FilaDeslizable) -> Unit = {}

    private val tarjeta by lazy { findViewById<View>(R.id.tarjeta) }
    private val papelera by lazy { findViewById<View>(R.id.papelera) }
    private val hueco = 72 * resources.displayMetrics.density
    private val margen = ViewConfiguration.get(context).scaledTouchSlop

    private var toqueX = 0f
    private var toqueY = 0f
    private var inicio = 0f
    private var arrastrando = false
    private var descartado = false

    override fun onFinishInflate() {
        super.onFinishInflate()
        papelera.setOnClickListener { eliminar() }
    }

    fun cerrar(animado: Boolean) = mover(0f, animado)

    override fun onInterceptTouchEvent(evento: MotionEvent): Boolean {
        if (evento.actionMasked == MotionEvent.ACTION_DOWN) {
            toqueX = evento.x
            toqueY = evento.y
            inicio = tarjeta.translationX
            arrastrando = false
            descartado = false
            // Hasta saber hacia dónde va el dedo, que no se lo lleven la lista ni las pestañas.
            parent.requestDisallowInterceptTouchEvent(true)
            // Abierta: tocar la tarjeta solo la cierra.
            return inicio != 0f && evento.x < width + inicio
        }
        return evento.actionMasked == MotionEvent.ACTION_MOVE && empiezaArrastre(evento)
    }

    override fun onTouchEvent(evento: MotionEvent): Boolean {
        when (evento.actionMasked) {
            MotionEvent.ACTION_MOVE -> if (arrastrando || empiezaArrastre(evento)) {
                val lugar = (inicio + evento.x - toqueX).coerceIn(-width.toFloat(), 0f)
                papelera.visibility = if (lugar < 0) VISIBLE else INVISIBLE
                tarjeta.translationX = lugar
            }
            MotionEvent.ACTION_UP -> when {
                !arrastrando -> cerrar(true)
                -tarjeta.translationX > width * 0.55f -> eliminar()
                -tarjeta.translationX > hueco / 2 -> {
                    mover(-hueco, true)
                    alAbrir(this)
                }
                else -> cerrar(true)
            }
            MotionEvent.ACTION_CANCEL -> cerrar(true)
        }
        return true
    }

    private fun empiezaArrastre(evento: MotionEvent): Boolean {
        if (arrastrando || descartado) return arrastrando
        val x = evento.x - toqueX
        val y = evento.y - toqueY
        when {
            abs(x) > margen && abs(x) > abs(y) && (x < 0 || inicio < 0) -> arrastrando = true
            abs(x) > margen || abs(y) > margen -> {
                // Es para la lista o para cambiar de pestaña.
                descartado = true
                parent.requestDisallowInterceptTouchEvent(false)
            }
        }
        return arrastrando
    }

    private fun eliminar() {
        tarjeta.animate().translationX(-width.toFloat()).setDuration(150)
            .withEndAction { alEliminar() }
    }

    private fun mover(lugar: Float, animado: Boolean) {
        tarjeta.animate().cancel()
        val fin = { papelera.visibility = if (lugar < 0) VISIBLE else INVISIBLE }
        if (animado) {
            tarjeta.animate().translationX(lugar).setDuration(150).withEndAction(fin)
        } else {
            tarjeta.translationX = lugar
            fin()
        }
    }
}
