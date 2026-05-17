package com.chethan.vidyarthibus.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chethan.vidyarthibus.data.model.BusRoute
import com.chethan.vidyarthibus.data.repository.BusRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RouteViewModel(private val repository: BusRepository = BusRepository()) : ViewModel() {
    private val _routes = MutableStateFlow<List<BusRoute>>(emptyList())
    val routes: StateFlow<List<BusRoute>> = _routes.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private var rawRoutes = emptyList<BusRoute>()

    init {
        fetchRoutes()
        startPeriodicExpirationCheck()
    }

    private fun fetchRoutes() {
        viewModelScope.launch {
            try {
                // Implement a timeout for the initial data fetch
                val fetchJob = launch {
                    repository.getRoutes().collect { list ->
                        rawRoutes = list
                        processRoutes()
                        _isLoading.value = false
                    }
                }
                
                // If no data is received within 10 seconds, stop loading and show whatever we have (or demo button)
                delay(10000) 
                if (_isLoading.value) {
                    _isLoading.value = false
                    fetchJob.cancel()
                }
            } catch (e: Exception) {
                _isLoading.value = false
            }
        }
    }

    private fun startPeriodicExpirationCheck() {
        viewModelScope.launch {
            while (true) {
                delay(60000) // Check every minute
                processRoutes()
            }
        }
    }

    private fun processRoutes() {
        val now = System.currentTimeMillis()
        val fifteenMinutes = 15 * 60 * 1000
        _routes.value = rawRoutes.map {
            if (it.lastUpdated != 0L && now - it.lastUpdated > fifteenMinutes) {
                it.copy(crowdStatus = 0)
            } else {
                it
            }
        }
    }

    fun reportCrowdStatus(routeId: String, status: Int) {
        repository.updateCrowdStatus(routeId, status)
    }

    fun initializeDemoRoutes() {
        val demoRoutes = listOf(
            BusRoute("1", "101", "City College", 0, System.currentTimeMillis(), 12.9716, 77.5946),
            BusRoute("2", "202", "Rural Institute", 1, System.currentTimeMillis(), 12.2958, 76.6394),
            BusRoute("3", "303", "Polytechnic Campus", 2, System.currentTimeMillis(), 13.0827, 80.2707)
        )
        // Immediately update local state for instant UI feedback
        rawRoutes = demoRoutes
        processRoutes()
        
        // Also attempt to seed the remote database
        repository.seedData()
    }
}
