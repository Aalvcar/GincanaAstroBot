package dam.pmdm.gincanaastrobot

import PuntoQuiz
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.scale
import dam.pmdm.gincanaastrobot.databinding.ActivityMainBinding
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.Icon
import org.maplibre.android.annotations.Marker
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var map: MapLibreMap

    private var popupActivo = false

    private var selectedMarker: Marker? = null
    private var originalIcon: Icon? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        MapLibre.getInstance(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)



        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.abrir_menu,
            R.string.cerrar_menu
        )

        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.mapView.onCreate(savedInstanceState)

        binding.overlayOscuro.setOnClickListener {
            cerrarPopup()
        }

        binding.mapView.getMapAsync { m ->

            map = m

            map.setStyle(
                "https://api.maptiler.com/maps/streets-v4/style.json?key=62nRksIuMFhpySC2xTFy"
            ) {

                map.cameraPosition = CameraPosition.Builder()
                    .target(LatLng(37.369590, -6.192785))
                    .zoom(16.0)
                    .build()

                val iconFactory =
                    org.maplibre.android.annotations.IconFactory.getInstance(this)

                for (punto in DatosQuiz.lista) {

                    val drawableId = when (punto.tipoQuiz) {
                        "Busqueda" -> R.drawable.busqueda_icon
                        "Prueba" -> R.drawable.prueba_icon
                        else -> R.drawable.acertijo_icon
                    }

                    val bitmap = BitmapFactory.decodeResource(resources, drawableId)
                    val scaled = bitmap.scale(80, 100)
                    val icon = iconFactory.fromBitmap(scaled)

                    map.addMarker(
                        org.maplibre.android.annotations.MarkerOptions()
                            .position(LatLng(punto.ejeX, punto.ejeY))
                            .icon(icon)
                    )
                }

                map.setOnMarkerClickListener { marker ->

                    val punto = DatosQuiz.lista.find {
                        it.ejeX == marker.position.latitude &&
                                it.ejeY == marker.position.longitude
                    }

                    if (punto != null && !popupActivo) {

                        popupActivo = true

                        selectedMarker = marker
                        originalIcon = marker.icon

                        // CAMBIO DE ICONO
                        val iconSeleccionado = org.maplibre.android.annotations.IconFactory
                            .getInstance(this)
                            .fromResource(R.drawable.mark)

                        marker.setIcon(iconSeleccionado)

                        showQuizPopup(punto)
                    }

                    true
                }
            }
        }
    }

    private fun showQuizPopup(punto: PuntoQuiz) {

        binding.overlayOscuro.visibility = View.VISIBLE

        val overlay = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            tag = "POPUP"
            setOnClickListener { cerrarPopup() }
        }

        val popupView =
            layoutInflater.inflate(R.layout.quiz_popup_codigo, overlay, false)

        popupView.setOnClickListener { }

        popupView.findViewById<TextView>(R.id.txtTitulo).text = punto.titulo
        popupView.findViewById<TextView>(R.id.txtTipo).text = punto.tipoQuiz
        popupView.findViewById<TextView>(R.id.txtDescripcion).text = punto.descripcion

        popupView.findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            cerrarPopup()
        }

        popupView.findViewById<Button>(R.id.btnEnviar).setOnClickListener {

            val texto =
                popupView.findViewById<EditText>(R.id.edtRespuesta)
                    .text.toString()

            Toast.makeText(this, texto, Toast.LENGTH_SHORT).show()
        }

        val point = map.projection.toScreenLocation(
            LatLng(punto.ejeX, punto.ejeY)
        )

        popupView.x = point.x - 150f
        popupView.y = point.y - 500f

        overlay.addView(popupView)
        binding.root.addView(overlay)
    }

    private fun cerrarPopup() {

        popupActivo = false
        binding.overlayOscuro.visibility = View.GONE

        binding.root.findViewWithTag<View>("POPUP")?.let {
            binding.root.removeView(it)
        }

        // restaurar icono original
        selectedMarker?.let { marker ->
            originalIcon?.let { icon ->
                marker.setIcon(icon)
            }
        }

        selectedMarker = null
        originalIcon = null
    }

    override fun onStart() {
        super.onStart()
        binding.mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        binding.mapView.onPause()
        super.onPause()
    }

    override fun onStop() {
        binding.mapView.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        binding.mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.mapView.onLowMemory()
    }
}