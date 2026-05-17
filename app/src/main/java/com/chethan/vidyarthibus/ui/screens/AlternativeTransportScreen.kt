package com.chethan.vidyarthibus.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chethan.vidyarthibus.ui.theme.VidyarthiBusTheme

data class SharedAuto(val name: String, val phone: String, val area: String)

val demoAutos = listOf(
    SharedAuto("Ramesh Auto", "+91 9876543210", "College Cross"),
    SharedAuto("Suresh Auto", "+91 9876543211", "Main Stand"),
    SharedAuto("Mahesh Auto", "+91 9876543212", "Village Entrance"),
    SharedAuto("Ganesh Auto", "+91 9876543213", "Railway Station")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlternativeTransportScreen() {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alternative Transport") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(
                "Bus full? Try these local shared autos:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(demoAutos) { auto ->
                    AutoCard(auto = auto, onCall = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${auto.phone}"))
                        context.startActivity(intent)
                    })
                }
            }
        }
    }
}

@Composable
fun AutoCard(auto: SharedAuto, onCall: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.DirectionsCar,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = auto.name, fontWeight = FontWeight.Bold)
                Text(text = auto.area, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onCall) {
                Icon(
                    Icons.Rounded.Call,
                    contentDescription = "Call",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun AlternativeTransportScreenPreview() {
    VidyarthiBusTheme {
        AlternativeTransportScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun AutoCardPreview() {
    VidyarthiBusTheme {
        AutoCard(
            auto = SharedAuto("Demo Auto", "+91 0000000000", "Central Stand"),
            onCall = {}
        )
    }
}
