package com.chethan.vidyarthibus.data.repository

import com.chethan.vidyarthibus.data.model.BusRoute
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class BusRepository {
    private val database = FirebaseDatabase.getInstance().reference

    fun getRoutes(): Flow<List<BusRoute>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val routes = snapshot.children.mapNotNull { 
                    it.getValue(BusRoute::class.java)?.copy(id = it.key ?: "") 
                }
                trySend(routes)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        database.child("routes").addValueEventListener(listener)
        awaitClose { database.child("routes").removeEventListener(listener) }
    }

    fun updateCrowdStatus(routeId: String, status: Int) {
        val updates = mapOf(
            "crowdStatus" to status,
            "lastUpdated" to System.currentTimeMillis()
        )
        database.child("routes").child(routeId).updateChildren(updates)
    }

    fun seedData() {
        val routes = listOf(
            BusRoute("1", "101", "City College", 0, System.currentTimeMillis(), 12.9716, 77.5946),
            BusRoute("2", "202", "Rural Institute", 1, System.currentTimeMillis(), 12.2958, 76.6394),
            BusRoute("3", "303", "Polytechnic Campus", 2, System.currentTimeMillis(), 13.0827, 80.2707)
        )
        routes.forEach {
            database.child("routes").child(it.id).setValue(it)
        }
    }
}
