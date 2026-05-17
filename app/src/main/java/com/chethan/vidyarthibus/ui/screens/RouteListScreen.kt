package com.chethan.vidyarthibus.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.chethan.vidyarthibus.data.model.BusRoute
import com.chethan.vidyarthibus.ui.theme.CrowdGreen
import com.chethan.vidyarthibus.ui.theme.CrowdRed
import com.chethan.vidyarthibus.ui.theme.CrowdYellow
import com.chethan.vidyarthibus.ui.theme.VidyarthiBusTheme
import com.chethan.vidyarthibus.ui.viewmodel.RouteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteListScreen(
    viewModel: RouteViewModel,
    onRouteSelected: (String) -> Unit
) {
    val routes by viewModel.routes.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredRoutes = routes.filter {
        it.routeNumber.contains(searchQuery, ignoreCase = true) ||
                it.destination.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Bus Route", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search by route or destination") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                shape = MaterialTheme.shapes.medium
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filteredRoutes.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No routes found.")
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { 
                            viewModel.initializeDemoRoutes()
                        }) {
                            Text("Initialize Demo Routes")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredRoutes) { route ->
                        RouteItem(route = route, onClick = { onRouteSelected(route.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun RouteItem(route: BusRoute, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.DirectionsBus,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Route ${route.routeNumber}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "To: ${route.destination}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            CrowdIndicator(status = route.crowdStatus)
        }
    }
}

@Composable
fun CrowdIndicator(status: Int) {
    val color = when (status) {
        0 -> CrowdGreen
        1 -> CrowdYellow
        else -> CrowdRed
    }
    val text = when (status) {
        0 -> "Seats"
        1 -> "Seated"
        else -> "Full"
    }

    Surface(
        color = color.copy(alpha = 0.2f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            color = color,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RouteListScreenPreview() {
    VidyarthiBusTheme {
        RouteListScreen(
            viewModel = RouteViewModel(),
            onRouteSelected = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun RouteItemPreview() {
    VidyarthiBusTheme {
        RouteItem(
            route = BusRoute("1", "101", "City College", 1, System.currentTimeMillis()),
            onClick = {}
        )
    }
}
