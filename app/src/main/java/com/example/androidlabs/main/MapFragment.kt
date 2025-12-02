package com.example.androidlabs.main.devicemenu

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.FrameLayout
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.example.androidlabs.R
import com.example.androidlabs.data.db.UserDao
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.location.FilteringMode
import com.yandex.mapkit.location.LocationListener
import com.yandex.mapkit.location.LocationManager
import com.yandex.mapkit.location.LocationStatus
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.IconStyle
import com.yandex.mapkit.map.PolylineMapObject
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.user_location.UserLocationLayer
import com.yandex.runtime.image.ImageProvider
import kotlin.math.roundToInt

class MapFragment : Fragment() {

    private var mapView: MapView? = null
    private lateinit var dao: UserDao
    private var userLocationLayer: UserLocationLayer? = null
    private var locationManager: LocationManager? = null

    private var homePoint: Point? = null
    private var userPoint: Point? = null
    private var lineObject: PolylineMapObject? = null

    private lateinit var distanceLabel: TextView
    private var firstFix = false

    companion object {
        private var isMapKitInitialized = false
        private const val PERMISSION_REQUEST_LOCATION = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isMapKitInitialized) {
            MapKitFactory.setApiKey(getString(R.string.mapkit_api_key))
            MapKitFactory.initialize(requireContext().applicationContext)
            isMapKitInitialized = true
        }
        dao = UserDao(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        mapView = view.findViewById(R.id.mapView)

        distanceLabel = TextView(requireContext()).apply {
            textSize = 18f
            setTextColor(Color.BLACK)
            setBackgroundColor(Color.argb(180, 255, 255, 255))
            setPadding(40, 20, 40, 20)
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            visibility = View.GONE
            elevation = 12f
        }

        val layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
        ).apply {
            topMargin = 100
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }
        (view as ViewGroup).addView(distanceLabel, layoutParams)

        val map = mapView?.map ?: return view

        val user = dao.getCurrentUser()
        if (user != null) {
            homePoint = Point(user.homeLat, user.homeLon)
            map.mapObjects.addPlacemark(
                homePoint!!,
                ImageProvider.fromResource(requireContext(), R.drawable.ic_home),
                IconStyle().apply { scale = 0.5f }
            )
            map.move(CameraPosition(homePoint!!, 15f, 0f, 0f))
        }

        setupUserLocationLayer()

        return view
    }

    private fun setupUserLocationLayer() {
        val mapKit = MapKitFactory.getInstance()
        userLocationLayer = mapKit.createUserLocationLayer(mapView!!.mapWindow)
        userLocationLayer?.isVisible = true
        userLocationLayer?.isHeadingEnabled = true

        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                PERMISSION_REQUEST_LOCATION
            )
            return
        }

        locationManager = mapKit.createLocationManager()
        locationManager?.subscribeForLocationUpdates(
            0.0, 2000, 0.0, true, FilteringMode.ON,
            object : LocationListener {
                override fun onLocationUpdated(location: com.yandex.mapkit.location.Location) {
                    userPoint = Point(location.position.latitude, location.position.longitude)

                    if (!firstFix) {
                        mapView?.map?.move(CameraPosition(userPoint!!, 15f, 0f, 0f))
                        firstFix = true
                    }

                    if (homePoint != null && userPoint != null)
                        drawLineAndDistance(userPoint!!, homePoint!!)
                }

                override fun onLocationStatusUpdated(status: LocationStatus) {}
            }
        )
    }

    private fun drawLineAndDistance(userPoint: Point, homePoint: Point) {
        val mapObjects = mapView?.map?.mapObjects ?: return

        if (lineObject == null) {
            lineObject = mapObjects.addPolyline(Polyline(listOf(userPoint, homePoint))).apply {
                setStrokeColor(Color.BLUE)
                strokeWidth = 5f
            }
        } else {
            lineObject?.geometry = Polyline(listOf(userPoint, homePoint))
        }

        val results = FloatArray(1)
        android.location.Location.distanceBetween(
            userPoint.latitude, userPoint.longitude,
            homePoint.latitude, homePoint.longitude,
            results
        )
        val distance = results[0]
        val text = if (distance > 1000)
            String.format("🏠 Расстояние до дома: %.1f км", distance / 1000)
        else
            String.format("🏠 Расстояние до дома: %d м", distance.roundToInt())

        distanceLabel.text = text
        distanceLabel.visibility = View.VISIBLE
    }

    override fun onStart() {
        super.onStart()
        mapView?.onStart()
        MapKitFactory.getInstance().onStart()
    }

    override fun onStop() {
        mapView?.onStop()
        MapKitFactory.getInstance().onStop()
        super.onStop()
    }

    override fun onDestroyView() {
        mapView = null
        locationManager = null
        userLocationLayer = null
        super.onDestroyView()
    }
}
