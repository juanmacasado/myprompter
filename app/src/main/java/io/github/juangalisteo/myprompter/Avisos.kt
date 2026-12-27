package io.github.juangalisteo.myprompter

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.drawable.ColorDrawable
import android.graphics.Color
import android.graphics.Rect
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView

/** Una línea del menú que sale al mantener pulsado. */
class Opcion(
    val texto: Int,
    val icono: Int,
    val peligro: Boolean = false,
    val accion: () -> Unit,
)

/** Menú flotante junto a la vista [ancla]; con [punto], en ese sitio de la pantalla. */
fun Activity.mostrarMenu(ancla: View, opciones: List<Opcion>, punto: Pair<Int, Int>? = null) {
    val densidad = resources.displayMetrics.density
    val lista = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundResource(R.drawable.fondo_menu)
        clipToOutline = true
        val aire = (6 * densidad).toInt()
        setPadding(0, aire, 0, aire)
    }
    val menu = PopupWindow(lista, 0, ViewGroup.LayoutParams.WRAP_CONTENT, true).apply {
        setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        elevation = 10 * densidad
    }
    for (opcion in opciones) {
        val fila = layoutInflater.inflate(R.layout.menu_opcion, lista, false) as TextView
        val color = getColor(if (opcion.peligro) R.color.peligro else R.color.texto)
        fila.setText(opcion.texto)
        fila.setTextColor(color)
        fila.setCompoundDrawablesRelativeWithIntrinsicBounds(opcion.icono, 0, 0, 0)
        fila.compoundDrawableTintList = ColorStateList.valueOf(color)
        fila.setOnClickListener {
            menu.dismiss()
            opcion.accion()
        }
        lista.addView(fila)
    }
    // Tan ancho como la opción más larga: su texto más el icono y los márgenes.
    val filas = (0 until lista.childCount).map { lista.getChildAt(it) as TextView }
    val textoMayor = filas.maxOf { it.paint.measureText(it.text.toString()) }
    val ancho = maxOf(textoMayor + 76 * densidad, 196 * densidad).toInt()
    lista.measure(
        View.MeasureSpec.makeMeasureSpec(ancho, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
    )
    val alto = lista.measuredHeight
    menu.width = ancho
    menu.height = alto

    // Zona visible, sin la barra de botones del móvil ni el teclado.
    val visible = Rect().also { window.decorView.getWindowVisibleDisplayFrame(it) }
    val margen = (8 * densidad).toInt()
    val lugar = IntArray(2).also { ancla.getLocationOnScreen(it) }
    val x: Int
    val y: Int
    if (punto != null) {
        x = punto.first - ancho / 2
        y = punto.second - alto / 2
    } else {
        x = lugar[0] + (14 * densidad).toInt()
        // Debajo de la tarjeta; si no cabe, encima.
        val debajo = lugar[1] + ancla.height + margen
        y = if (debajo + alto <= visible.bottom - margen) debajo else lugar[1] - alto - margen
    }
    menu.showAtLocation(
        ancla,
        Gravity.NO_GRAVITY,
        x.coerceIn(margen, maxOf(margen, visible.right - ancho - margen)),
        y.coerceIn(visible.top + margen, maxOf(visible.top + margen, visible.bottom - alto - margen)),
    )
}

/** Aviso corto abajo. Con [deshacer], lleva un botón para volver atrás. */
fun Activity.mostrarAviso(texto: Int, deshacer: (() -> Unit)? = null) {
    val pantalla = findViewById<ViewGroup>(android.R.id.content)
    pantalla.findViewById<View>(R.id.aviso)?.let { pantalla.removeView(it) }

    val aviso = layoutInflater.inflate(R.layout.aviso, pantalla, false)
    aviso.id = R.id.aviso
    aviso.findViewById<TextView>(R.id.avisoTexto).setText(texto)
    val boton = aviso.findViewById<View>(R.id.avisoBoton)
    if (deshacer == null) {
        boton.visibility = View.GONE
    } else {
        boton.setOnClickListener {
            pantalla.removeView(aviso)
            deshacer()
        }
    }
    pantalla.addView(aviso)
    aviso.alpha = 0f
    aviso.animate().alpha(1f).duration = 150
    aviso.postDelayed({ pantalla.removeView(aviso) }, if (deshacer == null) 2000L else 5000L)
}

fun Context.copiarTexto(texto: String) {
    getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), texto))
}
