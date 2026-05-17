package com.chethan.vidyarthibus.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.location.Location
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chethan.vidyarthibus.data.model.BusRoute
import com.chethan.vidyarthibus.ui.theme.CrowdGreen
import com.chethan.vidyarthibus.ui.theme.CrowdRed
import com.chethan.vidyarthibus.ui.theme.CrowdYellow
import com.chethan.vidyarthibus.ui.theme.VidyarthiBusTheme
import com.chethan.vidyarthibus.ui.viewmodel.RouteViewModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun BusCrowdDetailScreen(
    routeId: String,
    viewModel: RouteViewModel,
    onBack: () -> Unit,
    onFindAlternatives: () -> Unit
) {
    val routes by viewModel.routes.collectAsState()
    val route = routes.find { it.id == routeId }
    val context = LocalContext.current
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    
    var userLocation by remember { mutableStateOf<Location?>(null) }
    var isDetectingLocation by remember { mutableStateOf(false) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    LaunchedEffect(locationPermissionState.status.isGranted) {
        if (locationPermissionState.status.isGranted) {
            isDetectingLocation = true
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    userLocation = location
                    isDetectingLocation = false
                }.addOnFailureListener {
                    isDetectingLocation = false
                }
            } catch (e: SecurityException) {
                isDetectingLocation = false
            }
        }
    }

    val isNear = remember(userLocation, route) {
        if (userLocation == null || route == null) false
        else {
            val results = FloatArray(1)
            Location.distanceBetween(
                userLocation!!.latitude, userLocation!!.longitude,
                route.latitude, route.longitude, results
            )
            results[0] < 1000 // 1km for rural areas
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bus Crowd Status") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val isLoading by viewModel.isLoading.collectAsState()
        
        if (route == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Route details not available.")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onBack) {
                            Text("Go Back")
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RouteHeader(route)
                Spacer(modifier = Modifier.height(32.dp))
                CrowdMeter(status = route.crowdStatus)
                Spacer(modifier = Modifier.height(16.dp))
                LastUpdatedText(route.lastUpdated)
                
                if (route.crowdStatus == 2) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onFindAlternatives,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Find Alternative Transport")
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                
                ReportingSection(
                    locationPermissionGranted = locationPermissionState.status.isGranted,
                    isDetectingLocation = isDetectingLocation,
                    isNear = isNear,
                    onPermissionRequest = { locationPermissionState.launchPermissionRequest() },
                    onReport = { status -> viewModel.reportCrowdStatus(route.id, status) }
                )
            }
        }
    }
}

@Composable
fun RouteHeader(route: BusRoute) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "Route ${route.routeNumber}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Destination: ${route.destination}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun CrowdMeter(status: Int) {
    val progress by animateFloatAsState(
        targetValue = when (status) {
            0 -> 0.33f
            1 -> 0.66f
            else -> 1.0f
        },
        label = "CrowdProgress"
    )
    
    val color by animateColorAsState(
        targetValue = when (status) {
            0 -> CrowdGreen
            1 -> CrowdYellow
            else -> CrowdRed
        },
        label = "CrowdColor"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = when (status) {
                0 -> "EMPTY / SEATS AVAILABLE"
                1 -> "SEATED / NO VACANCY"
                else -> "FULL / CROWDED"
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Spacer(modifier = Modifier.height(16.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp),
            color = color,
            trackColor = color.copy(alpha = 0.2f),
            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}

@Composable
fun LastUpdatedText(timestamp: Long) {
    if (timestamp == 0L) return
    
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    val timeStr = sdf.format(Date(timestamp))
    
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Rounded.Info, 
            contentDescription = null, 
            modifier = Modifier.size(16.dp), 
            tint = Color.Gray
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "Last updated at $timeStr",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}

@Composable
fun ReportingSection(
    locationPermissionGranted: Boolean,
    isDetectingLocation: Boolean,
    isNear: Boolean,
    onPermissionRequest: () -> Unit,
    onReport: (Int) -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        if (!locationPermissionGranted) {
            Button(
                onClick = onPermissionRequest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enable Location to Report")
            }
        } else if (isDetectingLocation) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Detecting location...", style = MaterialTheme.typography.labelSmall)
        } else if (!isNear) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "You must be near the bus route to report crowd status.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        } else {
            Text(
                "Are you on this bus?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReportButton(
                    text = "Empty",
                    color = CrowdGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onReport(0) }
                )
                ReportButton(
                    text = "Seated",
                    color = CrowdYellow,
                    modifier = Modifier.weight(1f),
                    onClick = { onReport(1) }
                )
                ReportButton(
                    text = "Full",
                    color = CrowdRed,
                    modifier = Modifier.weight(1f),
                    onClick = { onReport(2) }
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Reports are verified by location.",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}

@Composable
fun ReportButton(text: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text, color = Color.Black, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BusCrowdDetailScreenPreview() {
    VidyarthiBusTheme {
        BusCrowdDetailScreen(
            routeId = "1",
            viewModel = RouteViewModel(),
            onBack = {},
            onFindAlternatives = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CrowdMeterPreview() {
    VidyarthiBusTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            CrowdMeter(status = 0)
            Spacer(modifier = Modifier.height(16.dp))
            CrowdMeter(status = 1)
            Spacer(modifier = Modifier.height(16.dp))
            CrowdMeter(status = 2)
        }
    }
}
