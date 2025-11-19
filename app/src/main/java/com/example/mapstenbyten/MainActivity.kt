package com.example.mapstenbyten

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    // كل النقاط (مثال 20 نقطة)
    private val allPoints = listOf(
        Pair(30.0444, 31.2357), // نقطة 1
        Pair(30.0450, 31.2360), // نقطة 2
        Pair(30.0455, 31.2365), // نقطة 3
        Pair(30.0460, 31.2370), // نقطة 4
        Pair(30.0465, 31.2375), // نقطة 5
        Pair(30.0470, 31.2380), // نقطة 6
        Pair(30.0475, 31.2385), // نقطة 7
        Pair(30.0480, 31.2390), // نقطة 8
        Pair(30.0485, 31.2395), // نقطة 9
        Pair(30.0490, 31.2400), // نقطة 10
        Pair(30.0495, 31.2405), // نقطة 11
        Pair(30.0500, 31.2410), // نقطة 12
        Pair(30.0505, 31.2415), // نقطة 13
        Pair(30.0510, 31.2420), // نقطة 14
        Pair(30.0515, 31.2425), // نقطة 15
        Pair(30.0520, 31.2430), // نقطة 16
        Pair(30.0525, 31.2435), // نقطة 17
        Pair(30.0530, 31.2440), // نقطة 18
        Pair(30.0535, 31.2445), // نقطة 19
        Pair(30.0540, 31.2450)  // نقطة 20
    )

    // تقسيم النقاط على جزئين
    private val firstPartPoints = allPoints.take(10)
    private val secondPartPoints = allPoints.drop(10)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // التعامل مع system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // إنشاء Notification Channel (Android O+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "route_channel",
                "Route Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }



        // إذا جاء intent للجزء الثاني (من Notification)
        if (intent.getBooleanExtra("continue_route", false)) {
            openGoogleMaps(secondPartPoints) // فتح الجزء الثاني
        }

        // زر البداية
        val btnNext = findViewById<Button>(R.id.btnNext)
        btnNext.setOnClickListener {
            openGoogleMaps(firstPartPoints)      // فتح الجزء الأول
            showNextRouteNotification()          // إرسال Notification للجزء الثاني
        }
    }

    // فتح Google Maps
    private fun openGoogleMaps(points: List<Pair<Double, Double>>) {
        if (points.size < 2) return

        val origin = points.first()
        val destination = points.last()
        val waypoints = points.subList(1, points.size - 1)
            .joinToString("|") { "${it.first},${it.second}" }

        val uriString = buildString {
            append("https://www.google.com/maps/dir/?api=1")
            append("&origin=${origin.first},${origin.second}")
            append("&destination=${destination.first},${destination.second}")
            if (waypoints.isNotEmpty()) {
                append("&waypoints=${Uri.encode(waypoints)}")
            }
            append("&travelmode=driving")
        }

        val intent = Intent(Intent.ACTION_VIEW, uriString.toUri())
        intent.setPackage("com.google.android.apps.maps")
        startActivity(intent)
    }

    // Notification للجزء الثاني
    private fun showNextRouteNotification() {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                putExtra("continue_route", true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "route_channel")
            .setContentTitle("مواصلة الرحلة")
            .setContentText("اضغط هنا لمتابعة الجزء التالي من الرحلة")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setAutoCancel(false)
            .setOngoing(true)
            .build()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, notification)
    }

}
