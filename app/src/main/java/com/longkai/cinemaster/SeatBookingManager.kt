package com.longkai.cinemaster

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID
import java.util.concurrent.locks.ReentrantLock

//Ticket booking order data model: Used to describe the complete details of a single ticket purchase transaction
data class BookingTicket(
    // unique order number, random 6
    val ticketId: String = "TKT-${UUID.randomUUID().toString().take(6).uppercase()}",
    val movieTitle: String,// movie name
    val showDate: String,// date
    val showTime: String,// showtime
    val hallName: String,// hall
    val seats: List<String>,// seats: ["A1", "A2"]
    val totalPrice: Double// price
)

// seat booking manager
// manage thread safe seat status and ticket purchase data
object SeatBookingManager {

    private val lock = ReentrantLock()// create ReentrantLock

    private val soldSeatsMap = mutableMapOf<String, MutableSet<String>>()

    // store booked tickets
    val tickets = mutableStateListOf<BookingTicket>()

    private const val FILE_NAME = "booked_tickets.json"
    private val gson = Gson()
    private var isInitialized = false

    // when App is opening, load the booked orders
    fun init(context: Context) {
        lock.lock()
        try {
            if (isInitialized) return
            val file = File(context.filesDir, FILE_NAME)
            if (file.exists()) {
                try {
                    val jsonString = file.readText()
                    val type = object : TypeToken<List<BookingTicket>>() {}.type
                    val savedTickets: List<BookingTicket>? = gson.fromJson(jsonString, type)

                    if (!savedTickets.isNullOrEmpty()) {
                        tickets.clear()
                        tickets.addAll(savedTickets)

                        //Restore the occupied seat status in historical orders.
                        // by default, the sold seats will be synchronized to the corresponding sessions
                        savedTickets.forEach { ticket ->
                            val showtimeKey = "${ticket.movieTitle}_${ticket.showDate}_${ticket.showTime}"
                            val soldSet = soldSeatsMap.getOrPut(showtimeKey) {
                                defaultSoldSeats.toMutableSet()
                            }

                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            isInitialized = true
        } finally {
            lock.unlock()
        }
    }

    // add saving function: put current tickets order write into JSON File
    private fun saveLocked(context: Context) {
        try {
            val file = File(context.filesDir, FILE_NAME)
            val jsonString = gson.toJson(tickets.toList())
            file.writeText(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // default booked seats
    private val defaultSoldSeats = setOf(
        "1-3", "2-3", "2-4", "2-5", "2-8", "3-2",
        "3-6", "6-6", "6-7", "7-5", "7-7", "8-7"
    )

    // Thread-safe mechanism to read sold seats using ReentrantLock
    fun getSoldSeats(showtimeKey: String): Set<String> {
        lock.lock()
        try {
            return soldSeatsMap.getOrPut(showtimeKey) {
                defaultSoldSeats.toMutableSet()
            }.toSet()
        } finally {
            lock.unlock()
        }
    }

    // Check and update seat status atomically under ReentrantLock
    fun bookSeats(
        context: Context, // passing in the Context for persistent saving
        showtimeKey: String,
        movieTitle: String,
        showDate: String,
        showTime: String,
        hallName: String,
        selectedSeats: List<Seat>,
        unitPrice: Double
    ): BookingTicket? {
        lock.lock()
        try {
            val currentSold = soldSeatsMap.getOrPut(showtimeKey) {
                defaultSoldSeats.toMutableSet()
            }
            val seatKeys = selectedSeats.map { "${it.row}-${it.col}" }

            // Check seat availability: if any seat is already sold, return null
            if (seatKeys.any { currentSold.contains(it) }) {
                return null
            }

            // Booking successful: update sold seats set
            currentSold.addAll(seatKeys)

            // Create booking ticket
            val ticket = BookingTicket(
                movieTitle = movieTitle,
                showDate = showDate,
                showTime = showTime,
                hallName = hallName,
                seats = selectedSeats.map { it.label },
                totalPrice = selectedSeats.size * unitPrice
            )

            tickets.add(0, ticket)

            // everytime when an order is generated, add the order into JSON file
            saveLocked(context)

            return ticket
        } finally {
            lock.unlock()
        }
    }
}