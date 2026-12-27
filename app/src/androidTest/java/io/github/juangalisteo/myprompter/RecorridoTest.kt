package io.github.juangalisteo.myprompter

import android.Manifest
import android.content.Context
import android.content.Intent
import android.media.MediaExtractor
import android.media.MediaFormat
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.FixMethodOrder
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.MethodSorters
import java.io.File

/** Recorre la app como lo haría una persona, tocando los botones, y hace capturas. */
@RunWith(AndroidJUnit4::class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
class RecorridoTest {

    @get:Rule
    val permisos: GrantPermissionRule =
        GrantPermissionRule.grant(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)

    private val app: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val movil = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    @Before
    fun abrir() {
        // El reloj cambia sin parar: no hay que esperar a que la pantalla esté quieta.
        Configurator.getInstance().waitForIdleTimeout = 300
        BaseDatos.de(app).listar().forEach { BaseDatos.de(app).borrar(it.id) }
        abrirApp()
    }

    private fun abrirApp() {
        val intento = app.packageManager.getLaunchIntentForPackage(app.packageName)!!
        app.startActivity(intento.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
        ver("nuevo")
        Thread.sleep(800)
    }

    private fun ver(id: String, espera: Long = 8000): UiObject2 {
        val vista = movil.wait(Until.findObject(By.res(app.packageName, id)), espera)
        assertNotNull("No se ve «$id»", vista)
        return vista
    }

    private fun hay(texto: String, espera: Long = 5000): UiObject2 {
        val vista = movil.wait(Until.findObject(By.text(texto)), espera)
        assertNotNull("No se ve el texto «$texto»", vista)
        return vista
    }

    private fun foto(nombre: String) {
        movil.waitForIdle(1000)
        Thread.sleep(400)
        val carpeta = File(app.getExternalFilesDir(null), "fotos").apply { mkdirs() }
        movil.takeScreenshot(File(carpeta, "$nombre.png"))
    }

    private fun texto(id: Int) = app.getString(id)

    /** Lo que hay escrito de verdad: vacío si solo se ve la ayuda del recuadro. */
    private fun escrito(id: String, ayuda: Int): String {
        val visto = ver(id).text ?: ""
        return if (visto == texto(ayuda)) "" else visto
    }

    @Test
    fun a_escribirGuardarYBorrar() {
        foto("01_sin_guiones")
        ver("nuevo").click()
        ver("pegar")
        foto("02_nuevo")

        ver("listo").click()
        hay(texto(R.string.falta_texto_guardar))
        foto("03_guardar_vacio")
        ver("listo")
        ver("grabar").click()
        hay(texto(R.string.falta_texto))

        InstrumentationRegistry.getInstrumentation().runOnMainSync { app.copiarTexto("Texto pegado para probar") }
        ver("pegar").click()
        hay("Texto pegado para probar")
        ver("titulo").text = "Mi prueba"
        movil.pressBack().let { }
        if (movil.findObject(By.res(app.packageName, "borrar")) == null) {
            // El teclado no estaba abierto y se ha salido: se vuelve a entrar.
            hay("Mi prueba").click()
        }

        ver("borrar").click()
        hay(texto(R.string.deshacer))
        assertEquals("", escrito("titulo", R.string.titulo))
        assertEquals("", escrito("texto", R.string.texto_guion))
        foto("04_papelera")
        hay(texto(R.string.deshacer)).click()
        hay("Texto pegado para probar")
        hay("Mi prueba")

        ver("texto").longClick()
        hay(texto(R.string.seleccionar))
        foto("05_menu_texto")
        hay(texto(R.string.seleccionar)).click()
        Thread.sleep(1200)
        foto("06_seleccionar")
        movil.pressBack()
        Thread.sleep(500)
        if (movil.findObject(By.res(app.packageName, "listo")) != null) ver("listo").click()
        hay("Mi prueba")
        assertEquals(1, BaseDatos.de(app).listar().size)
    }

    @Test
    fun b_menuDeLaLista() {
        ver("logo").click()
        hay(texto(R.string.guion_ejemplo))
        foto("07_ejemplo")
        ver("titulo").longClick()
        Thread.sleep(600)
        foto("08_menu_lista")
        hay(texto(R.string.copiar_texto))
        hay(texto(R.string.eliminar)).click()
        hay(texto(R.string.guion_eliminado))
        assertEquals(0, BaseDatos.de(app).listar().size)
        foto("09_deshacer")
        hay(texto(R.string.deshacer)).click()
        hay(texto(R.string.guion_ejemplo))
        assertEquals(1, BaseDatos.de(app).listar().size)

        ver("titulo").click()
        ver("listo")
        foto("18_editor")
        ver("volver").click()
        ver("nuevo")

        // Deslizar a «Hechos» y volver.
        movil.swipe(900, 1300, 150, 1300, 20)
        Thread.sleep(900)
        assertTrue("No se ha pasado a Hechos", ver("pestanaHechos").isSelected)
        foto("10_hechos_vacio")
        movil.swipe(150, 1300, 900, 1300, 20)
        Thread.sleep(900)
        assertTrue("No se ha vuelto a Por grabar", ver("pestanaPendientes").isSelected)
    }

    @Test
    fun c_grabarYGuardar() {
        ver("logo").click()
        hay(texto(R.string.guion_ejemplo))
        ver("grabar").click()
        ver("boton")
        movil.wait(Until.findObject(By.res(app.packageName, "boton").enabled(true)), 20000)
        Thread.sleep(1500)
        foto("11_antes_de_grabar")
        ver("boton").click()
        ver("cuenta")
        foto("12_cuenta")
        Thread.sleep(7000)
        foto("13_grabando")
        assertNotNull(movil.findObject(By.res(app.packageName, "reloj")))
        val marcado = ver("reloj").text.split(":").let { it[0].toInt() * 60 + it[1].toInt() }
        assertTrue("El reloj no corre", marcado > 0)
        assertFalse("Volver debería estar escondido", movil.hasObject(By.res(app.packageName, "volver")))
        ver("boton").click()

        val guardar = ver("guardar", 20000)
        Thread.sleep(1500)
        foto("14_revision")
        comprobarToma(marcado)
        assertTrue("La barra del móvil tapa Guardar", guardar.visibleBounds.bottom < movil.displayHeight - 130)
        guardar.click()
        ver("nuevo", 20000)
        hay(texto(R.string.guardado))
        assertTrue("El guion no ha pasado a Hechos", BaseDatos.de(app).listar().single().hecho)
        comprobarGaleria()

        ver("pestanaHechos").click()
        hay(texto(R.string.guion_ejemplo))
        Thread.sleep(2500)
        foto("15_hechos")
        ver("titulo").longClick()
        hay(texto(R.string.devolver))
        foto("17_menu_hechos")
        movil.pressBack()
        ver("titulo").click()
        ver("listo")
        hay(texto(R.string.volver_a_grabar))
        foto("16_editar_hecho")
        ver("volver").click()
        ver("nuevo")
    }

    @Test
    fun d_listaLlenaPorGrabar() = listaLlena(hechos = false)

    @Test
    fun e_listaLlenaHechos() = listaLlena(hechos = true)

    private fun listaLlena(hechos: Boolean) {
        val letra = if (hechos) "hechos" else "grabar"
        for (n in 1..14) {
            BaseDatos.de(app).guardar(Guion(titulo = "Vídeo $n", texto = "Texto $n", hecho = hechos))
        }
        abrirApp()
        if (hechos) {
            ver("pestanaHechos").click()
            Thread.sleep(900)
        }
        hay("Vídeo 14")
        foto("20_llena_$letra")

        // El menú de la tarjeta de más abajo tiene que verse entero.
        movil.findObjects(By.textStartsWith("Vídeo ")).maxByOrNull { it.visibleBounds.bottom }!!.longClick()
        Thread.sleep(700)
        foto("21_menu_abajo_$letra")
        val eliminar = hay(texto(R.string.eliminar)).visibleBounds
        assertTrue("El menú se corta: ${eliminar.height()}", eliminar.height() >= 90)
        assertTrue("El menú se sale por abajo", eliminar.bottom < movil.displayHeight - 130)
        movil.pressBack()
        Thread.sleep(500)

        // Deslizar un poco: se ve la papelera. Tocarla elimina, y se puede deshacer.
        val alto = hay("Vídeo 14").visibleBounds.centerY()
        movil.swipe(700, alto, 400, alto, 40)
        Thread.sleep(600)
        foto("22_papelera_$letra")
        movil.click(960, alto)
        hay(texto(R.string.guion_eliminado))
        assertEquals(13, BaseDatos.de(app).listar().size)
        hay(texto(R.string.deshacer)).click()
        hay("Vídeo 14")
        assertEquals(14, BaseDatos.de(app).listar().size)

        // Deslizar del todo: se elimina al soltar.
        movil.swipe(1000, alto, 100, alto, 40)
        hay(texto(R.string.guion_eliminado))
        assertEquals(13, BaseDatos.de(app).listar().size)

        // La lista sigue subiendo, y la pestaña no ha cambiado.
        movil.swipe(540, 1700, 540, 700, 20)
        Thread.sleep(800)
        hay("Vídeo 1")
        assertTrue(ver(if (hechos) "pestanaHechos" else "pestanaPendientes").isSelected)
    }

    /** La toma tiene imagen y sonido, y dura al menos lo que marcaba el reloj. */
    private fun comprobarToma(marcado: Int) {
        val toma = File(app.noBackupFilesDir, "tomas").listFiles()!!.single()
        val lector = MediaExtractor().apply { setDataSource(toma.path) }
        val pistas = (0 until lector.trackCount).map { lector.getTrackFormat(it) }
        lector.release()
        val tipos = pistas.map { it.getString(MediaFormat.KEY_MIME)!! }
        assertTrue("Falta la imagen: $tipos", tipos.any { it.startsWith("video/") })
        assertTrue("Falta el sonido: $tipos", tipos.any { it.startsWith("audio/") })
        val duracion = pistas.first { it.getString(MediaFormat.KEY_MIME)!!.startsWith("video/") }
            .getLong(MediaFormat.KEY_DURATION) / 1_000_000.0
        // Se para un poco después de leer el reloj, y el móvil virtual puede ir lento.
        assertTrue("Dura $duracion s y el reloj marcaba $marcado", duracion in marcado - 1.0..marcado + 30.0)
    }

    private fun comprobarGaleria() {
        val videos = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val columnas = arrayOf(MediaStore.Video.Media.DISPLAY_NAME, MediaStore.Video.Media.SIZE)
        app.contentResolver.query(videos, columnas, null, null, null)!!.use { c ->
            assertTrue("El vídeo no está en la galería", c.moveToFirst())
            assertTrue(c.getString(0), c.getString(0).startsWith("MyPrompter_"))
            assertTrue("El vídeo está vacío", c.getLong(1) > 10_000)
        }
    }
}
