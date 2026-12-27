package io.github.juangalisteo.myprompter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

/**
 * Pantalla 1: los guiones, en dos pestañas. Se cambia de una a otra tocándola o
 * deslizando con el dedo.
 */
class ListaActivity : ComponentActivity() {

    private val paginas by lazy { findViewById<ViewPager2>(R.id.paginas) }
    private val hojas = arrayOfNulls<Hoja>(2)
    private var filaAbierta: FilaDeslizable? = null
    private val guiones = arrayOf(emptyList<Guion>(), emptyList<Guion>())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lista)

        paginas.adapter = AdaptadorPaginas()
        paginas.offscreenPageLimit = 1
        paginas.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) = marcarPestana(position)
        })
        pestana(POR_GRABAR).setOnClickListener { paginas.currentItem = POR_GRABAR }
        pestana(HECHOS).setOnClickListener { paginas.currentItem = HECHOS }

        findViewById<View>(R.id.nuevo).setOnClickListener { abrir(EditarActivity::class.java, 0) }
    }

    override fun onResume() {
        super.onResume()
        refrescar()
        // Si se acaba de eliminar desde dentro del guion, se puede deshacer aquí.
        recienEliminado?.let { avisarEliminado(it) }
        recienEliminado = null
        avisoPendiente?.let { mostrarAviso(it) }
        avisoPendiente = null
    }

    private fun refrescar() {
        val (hechos, pendientes) = BaseDatos.de(this).listar().partition { it.hecho }
        guiones[POR_GRABAR] = pendientes
        guiones[HECHOS] = hechos
        filaAbierta = null
        hojas.forEach { it?.pintar() }

        pestana(POR_GRABAR).text = "Por grabar (${pendientes.size})"
        pestana(HECHOS).text = "Hechos (${hechos.size})"
        marcarPestana(paginas.currentItem)
    }

    private fun pestana(cual: Int): TextView =
        findViewById(if (cual == HECHOS) R.id.pestanaHechos else R.id.pestanaPendientes)

    private fun marcarPestana(cual: Int) {
        pestana(POR_GRABAR).isSelected = cual == POR_GRABAR
        pestana(HECHOS).isSelected = cual == HECHOS
    }

    // --- Las dos hojas que se deslizan ---

    private inner class AdaptadorPaginas : RecyclerView.Adapter<Hoja>() {
        override fun getItemCount() = 2

        // Cada pestaña tiene su propia hoja; no se reutilizan entre ellas.
        override fun getItemViewType(position: Int) = position

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            Hoja(layoutInflater.inflate(R.layout.pagina, parent, false), viewType)

        override fun onBindViewHolder(holder: Hoja, position: Int) {
            hojas[position] = holder
            holder.pintar()
        }
    }

    private inner class Hoja(vista: View, private val cual: Int) : RecyclerView.ViewHolder(vista) {
        private val adaptador = AdaptadorGuiones(cual)
        private val vacio = vista.findViewById<View>(R.id.vacio)

        init {
            vista.findViewById<ListView>(R.id.lista).adapter = adaptador
            vista.findViewById<TextView>(R.id.vacioTexto).setText(R.string.vacio)
            val logo = vista.findViewById<ImageButton>(R.id.logo)
            if (cual == POR_GRABAR) {
                logo.setOnClickListener {
                    BaseDatos.de(this@ListaActivity).cargarEjemplo()
                    refrescar()
                }
            } else {
                // En «Hechos» el logo es solo un dibujo.
                logo.background = null
                logo.isClickable = false
                logo.isFocusable = false
                logo.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
        }

        fun pintar() {
            adaptador.notifyDataSetChanged()
            vacio.visibility = if (guiones[cual].isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private inner class AdaptadorGuiones(private val cual: Int) : BaseAdapter() {
        override fun getCount() = guiones[cual].size
        override fun getItem(posicion: Int): Any = guiones[cual][posicion]
        override fun getItemId(posicion: Int) = guiones[cual][posicion].id

        override fun getView(posicion: Int, reciclada: View?, padre: ViewGroup): View {
            val fila = reciclada ?: layoutInflater.inflate(R.layout.fila, padre, false)
            val guion = guiones[cual][posicion]
            fila.findViewById<TextView>(R.id.titulo).text = guion.titulo

            val deslizable = fila.findViewById<FilaDeslizable>(R.id.deslizable)
            deslizable.cerrar(animado = false)
            deslizable.alEliminar = { eliminar(guion) }
            deslizable.alAbrir = { abierta ->
                // Solo una tarjeta abierta a la vez.
                if (filaAbierta !== abierta) filaAbierta?.cerrar(animado = true)
                filaAbierta = abierta
            }

            val tarjeta = fila.findViewById<View>(R.id.tarjeta)
            tarjeta.setOnClickListener { abrir(EditarActivity::class.java, guion.id) }
            tarjeta.setOnLongClickListener {
                menuGuion(tarjeta, guion)
                true
            }
            // En «Hechos» la tarjeta lleva solo el nombre: al tocarla se edita o se vuelve a grabar.
            val grabar = fila.findViewById<View>(R.id.grabar)
            grabar.visibility = if (cual == HECHOS) View.GONE else View.VISIBLE
            grabar.setOnClickListener { abrir(GrabarActivity::class.java, guion.id) }
            return fila
        }
    }

    // --- Acciones ---

    private fun menuGuion(tarjeta: View, guion: Guion) {
        val opciones = mutableListOf(
            Opcion(R.string.editar, R.drawable.ic_editar) {
                abrir(EditarActivity::class.java, guion.id)
            },
            Opcion(R.string.copiar_texto, R.drawable.ic_copiar) {
                copiarTexto(guion.texto)
                mostrarAviso(R.string.copiado)
            },
        )
        if (guion.hecho) {
            opciones += Opcion(R.string.devolver, R.drawable.ic_devolver) {
                BaseDatos.de(this).guardar(guion.copy(hecho = false))
                refrescar()
                mostrarAviso(R.string.devuelto) {
                    BaseDatos.de(this).guardar(guion)
                    refrescar()
                }
            }
        }
        opciones += Opcion(R.string.eliminar, R.drawable.ic_papelera, peligro = true) {
            eliminar(guion)
        }
        mostrarMenu(tarjeta, opciones)
    }

    private fun eliminar(guion: Guion) {
        BaseDatos.de(this).borrar(guion.id)
        refrescar()
        avisarEliminado(guion)
    }

    private fun avisarEliminado(guion: Guion) = mostrarAviso(R.string.guion_eliminado) {
        BaseDatos.de(this).restaurar(guion)
        refrescar()
    }

    private fun abrir(pantalla: Class<*>, id: Long) {
        startActivity(Intent(this, pantalla).putExtra("id", id))
    }

    companion object {
        private const val POR_GRABAR = 0
        private const val HECHOS = 1

        /** Guion eliminado desde la pantalla de editar, para poder deshacerlo aquí. */
        var recienEliminado: Guion? = null

        /** Aviso de otra pantalla que se enseña al volver a la lista. */
        var avisoPendiente: Int? = null
    }
}
