package com.cyberpocket.ai

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

private val Background = Color(0xFF071018)
private val Panel = Color(0xFF101F2B)
private val Cyan = Color(0xFF48E5D1)
private val TextMain = Color(0xFFEAF5F7)
private val TextMuted = Color(0xFF9DB1BC)

class MainActivity : ComponentActivity() {
    private var wifiPermissionGranted by mutableStateOf(false)
    private var blePermissionGranted by mutableStateOf(false)
    private var pendingAction: String? = null
    private var permissionCallbackToken by mutableIntStateOf(0)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        wifiPermissionGranted = hasWifiPermissions()
        blePermissionGranted = hasBlePermissions()
        permissionCallbackToken++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        wifiPermissionGranted = hasWifiPermissions()
        blePermissionGranted = hasBlePermissions()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Cyan,
                    background = Background,
                    surface = Panel,
                    onBackground = TextMain,
                    onSurface = TextMain
                )
            ) {
                CyberPocketHome(
                    context = this,
                    onRequestWifiPermissions = {
                        pendingAction = "wifi"
                        requestWifiPermissions()
                    },
                    onRequestBlePermissions = {
                        pendingAction = "ble"
                        requestBlePermissions()
                    },
                    wifiPermissionGranted = wifiPermissionGranted,
                    blePermissionGranted = blePermissionGranted,
                    pendingAction = pendingAction,
                    onPendingActionConsumed = { pendingAction = null },
                    permissionCallbackToken = permissionCallbackToken
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        wifiPermissionGranted = hasWifiPermissions()
        blePermissionGranted = hasBlePermissions()
    }

    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun hasWifiPermissions(): Boolean {
        val needed = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.NEARBY_WIFI_DEVICES
        } else {
            Manifest.permission.ACCESS_FINE_LOCATION
        }
        return hasPermission(needed)
    }

    private fun hasBlePermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= 31) {
            hasPermission(Manifest.permission.BLUETOOTH_SCAN) &&
                hasPermission(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            hasPermission(Manifest.permission.ACCESS_FINE_LOCATION) &&
                hasPermission(Manifest.permission.BLUETOOTH) &&
                hasPermission(Manifest.permission.BLUETOOTH_ADMIN)
        }
    }

    private fun requestWifiPermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= 33) {
            arrayOf(Manifest.permission.NEARBY_WIFI_DEVICES)
        } else {
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        permissionLauncher.launch(permissions)
    }

    private fun requestBlePermissions() {
        val permissions = if (Build.VERSION.SDK_INT >= 31) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN
            )
        }
        permissionLauncher.launch(permissions)
    }
}

@Composable
private fun CyberPocketHome(
    context: Context,
    onRequestWifiPermissions: () -> Unit,
    onRequestBlePermissions: () -> Unit,
    wifiPermissionGranted: Boolean,
    blePermissionGranted: Boolean,
    pendingAction: String?,
    onPendingActionConsumed: () -> Unit,
    permissionCallbackToken: Int
) {
    var selected by remember { mutableStateOf("Dashboard") }
    var lastSection by remember { mutableStateOf("Dashboard") }
    var wifiStatus by remember { mutableStateOf("Tap Wi-Fi Analyzer to view connection details.") }
    var scanStatus by remember { mutableStateOf("No scan running") }
    var lastToolStatus by remember { mutableStateOf("No scan running") }

    LaunchedEffect(permissionCallbackToken) {
        if (permissionCallbackToken == 0) return@LaunchedEffect
        when (pendingAction) {
            "wifi" -> {
                wifiStatus = if (wifiPermissionGranted) {
                    getWifiInfo(context)
                } else {
                    "Wi-Fi permission denied. Grant permission in Android settings to view details."
                }
                onPendingActionConsumed()
            }
            "ble" -> {
                scanStatus = if (blePermissionGranted) {
                    "Bluetooth permissions granted. BLE scan implementation can be added next."
                } else {
                    "Bluetooth permissions denied. Enable permissions in Android settings."
                }
                lastToolStatus = scanStatus
                onPendingActionConsumed()
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Background) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(top = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("CYBERPOCKET", color = Cyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text("AI SECURITY TOOLKIT", color = TextMain, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("Defensive tools for networks and devices you are authorized to test.", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatusPill("LOCAL-FIRST")
                    StatusPill("ANDROID")
                }
            }
            item {
                ToolCard("Wi-Fi Analyzer", "View your current Wi-Fi connection information.", Icons.Default.Wifi, "Open analyzer") {
                    selected = "Wi-Fi Analyzer"
                    lastSection = selected
                    if (wifiPermissionGranted) {
                        wifiStatus = getWifiInfo(context)
                    } else {
                        wifiStatus = "Requesting Wi-Fi permission..."
                        onRequestWifiPermissions()
                    }
                }
            }
            item {
                ToolCard("BLE Scanner", "Permission-ready entry point for nearby Bluetooth LE discovery.", Icons.Default.BluetoothSearching, "Check permissions") {
                    selected = "BLE Scanner"
                    lastSection = selected
                    if (blePermissionGranted) {
                        scanStatus = "Bluetooth permissions granted. BLE scan implementation can be added next."
                        lastToolStatus = scanStatus
                    } else {
                        scanStatus = "Requesting Bluetooth permissions. Enable Bluetooth in Android settings."
                        lastToolStatus = scanStatus
                        onRequestBlePermissions()
                    }
                }
            }
            item {
                ToolCard("Authorized Network Discovery", "A safe placeholder for discovering devices on your own local network.", Icons.Default.NetworkCheck, "View status") {
                    scanStatus = "Network discovery is not running. Only scan networks you own or have permission to test."
                    lastToolStatus = scanStatus
                    selected = "Network Discovery"
                    lastSection = selected
                }
            }
            item {
                ToolCard("AI Security Advisor", "Practical defensive guidance and security checklists.", Icons.Default.Security, "Open advisor") {
                    scanStatus = "Quick checklist: update Android, use a screen lock, review app permissions, avoid unknown APKs, and secure your router."
                    lastToolStatus = scanStatus
                    selected = "AI Advisor"
                    lastSection = selected
                }
            }
            item {
                ToolCard("Reports", "Review the current local status and exportable-report placeholder.", Icons.Default.Description, "View report") {
                    scanStatus = "CyberPocket AI v1.0\nSection: $lastSection\nWi-Fi: $wifiStatus\nStatus: $lastToolStatus"
                    selected = "Reports"
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(16.dp)
                ) {
                    Text("CURRENT PANEL: $selected", color = Cyan, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(wifiStatus, color = TextMain)
                    Spacer(Modifier.height(8.dp))
                    Text(scanStatus, color = TextMuted)
                }
            }
            item {
                Text("Privacy note: this starter app does not upload scan data. Some Android Wi-Fi details require permissions and may be restricted by the device or OS.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun StatusPill(label: String) {
    Text(
        label,
        color = Cyan,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.background(Color(0xFF12313A), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 7.dp)
    )
}

@Composable
private fun ToolCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    buttonText: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Text(title, color = TextMain, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))
        Text(description, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        Button(onClick = onClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF174A52))) {
            Text(buttonText, color = TextMain)
        }
    }
}

private fun getWifiInfo(context: Context): String {
    return try {
        val info: WifiInfo? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return "Wi-Fi details unavailable."
            val network = cm.activeNetwork
            val caps = if (network != null) cm.getNetworkCapabilities(network) else null
            caps?.transportInfo as? WifiInfo
        } else {
            val manager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            manager?.connectionInfo
        }
        if (info == null) {
            return "No active Wi-Fi connection detected."
        }
        val rawSsid = info.ssid?.removeSurrounding("\"")
        val ssid = rawSsid?.takeIf { it.isNotEmpty() && it != "<unknown ssid>" } ?: "Hidden or unavailable"
        val rssi = info.rssi
        val speed = info.linkSpeed
        "SSID: $ssid\nSignal: $rssi dBm\nLink speed: $speed Mbps"
    } catch (e: SecurityException) {
        "Wi-Fi details require granted permission."
    } catch (e: Exception) {
        "Wi-Fi details unavailable. Check permissions and ensure Wi-Fi is enabled."
    }
}
