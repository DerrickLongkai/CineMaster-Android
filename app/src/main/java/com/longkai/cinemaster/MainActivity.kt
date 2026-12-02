package com.longkai.cinemaster

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.longkai.cinemaster.ui.theme.CineMasterTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import com.google.android.gms.location.LocationServices
import android.Manifest
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

//Main Activity: Serves as the application entry point and the main container
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // When the application starts: Initialize the local cache seat and order manager
        SeatBookingManager.init(applicationContext)
        setContent {
            CineMasterTheme {
                MainScreen()
            }
        }
    }
}

//The main page container:
//responsible for organizing the content of the home page and the floating navigation bar at the bottom
@Composable
fun MainScreen() {
    val context = LocalContext.current
    // Status Management: Record the currently selected Tab at the bottom (default selection is "Home")
    var selectedTab by remember { mutableStateOf("Home") }

    Scaffold(
        bottomBar = {
            // bottonm navigation component
            BottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    if (tab == "My Tickets") {
                        // When click on MyTickets, will be directed to MyTicketsActivity page
                        val intent = Intent(context, MyTicketsActivity::class.java)
                        context.startActivity(intent)
                    } else {
                        selectedTab = tab
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Fixed content display the home page (supporting vertical scrolling)
            HomeScreenContent()
        }
    }
}

// Home page content combination: It includes the header, welcome bar, movie list and cinema location bar
@Composable
fun HomeScreenContent(){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Spacer(modifier = Modifier.height(5.dp))
        Header()
        Welcome()
        Movies()
        Location()
        Spacer(modifier = Modifier.height(5.dp))
    }
}

//Header component: Displays the brand name and slogan
@Composable
fun Header(){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Row {
                Text(text = "Cine", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                Text(text = "Master", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF0000))
            }
            Text(text = "MOVIES BRING US TOGETHER", fontSize = 15.sp, color = Color.Gray, letterSpacing = 1.sp)
        }
    }
}

// Welcome component
@Composable
fun Welcome(){
    Surface(
        color = Color(0xFFFFF0F3),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 15.dp)) {
            Text(text = "Welcome to", fontSize = 30.sp, color = Color(0xFF4B5563))
            Text(text = "CineMaster", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Great movies. A better experience.", fontSize = 14.sp, color = Color(0xFF4B5563))
        }
    }
}

// Movies "Now Showing" component: Showcases selected movie cards
@Composable
fun Movies(){
    val context = LocalContext.current

    Column(modifier = Modifier.padding(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(text = "Now Showing", fontSize = 20.sp, fontWeight = FontWeight.Bold)

            //"See All" button: Clicking it will direct to the movie list activity
            Button(
                onClick = {
                    val intent = Intent(context, MovieListActivity::class.java)
                    context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.Red),
                elevation = null
            ){
                Text(text = "See All >")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        //Three main movie cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ){
            MovieCard(modifier = Modifier.weight(1f), title = "The Bad Guys", type = "Animation/Comedy", rate = "4.8", imageRes = R.drawable.the_bad_guys)
            MovieCard(modifier = Modifier.weight(1f), title = "NeZha 2", type = "Animation/Fantasy", rate = "4.5", R.drawable.nezha_2)
            MovieCard(modifier = Modifier.weight(1f), title = "Green Book", type = "Comedy/Drama", rate = "4.9", imageRes = R.drawable.green_book)
        }
    }
}

// movie card component: Supports poster cropping, rating display and detail jump
@Composable
fun MovieCard(modifier: Modifier = Modifier, title: String, type: String, rate: String, imageRes: Int){
    val context = LocalContext.current
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(6.dp)) {

            // movie poster
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentScale = ContentScale.Crop// Crop the picture to fill the area and prevent distortion
            )

            Spacer(modifier = Modifier.height(8.dp))

            // movie name and type
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = type, color = Color.Gray, fontSize = 10.sp, maxLines = 1)

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)){
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Star",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(text = rate, fontSize = 10.sp)
            }

            //Details Button: Match the corresponding ID based on the movie title and jump to MovieDetailActivity
            Button(
                onClick = {
                    val movieId = when (title) {
                        "The Bad Guys" -> "the_bad_guys"
                        "NeZha 2" -> "nezha_2"
                        "Green Book" -> "green_book"
                        else -> "the_bad_guys"
                    }
                    val intent = Intent(context, MovieDetailActivity::class.java).apply {
                        putExtra("MOVIE_ID", movieId)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(text = "Details", fontSize = 10.sp)
            }
        }
    }
}

//Cinema location and navigation component: GPS
@Composable
fun Location(){
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ){
                //The outer frame of the positioning icon on the left
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFE5E5)),
                    contentAlignment = Alignment.Center
                ){
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Location",
                        tint = Color.Red
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                //The name, address and real-time calculated distance information of the cinema
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "CineMaster Cork", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "Midleton, Cork", color = Color.Gray, fontSize = 12.sp)
                    val distance = distanceReturn()
                    Text(text = distance, color = Color.Gray, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                //The thumbnail decorative box of the micro-map on the right side
                Box(
                    modifier = Modifier
                        .size(60.dp, 40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFEEEEEE)),
                    contentAlignment = Alignment.Center
                ){
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Map Pin",
                        tint = Color.Red,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            //"Get Direction" button: Invoke an implicit Intent to activate Google Maps for route planning
            val context = LocalContext.current
            Button(
                onClick = {
                    val location = "51.9143,-8.1701" // Latitude and longitude of the cinema
                    val uri = Uri.parse("google.navigation:q=$location")
                    val mapIntent = Intent(Intent.ACTION_VIEW, uri)
                    mapIntent.setPackage("com.google.android.apps.maps")

                    try{
                        context.startActivity(mapIntent)
                    }catch (e: ActivityNotFoundException){
                        Toast.makeText(context, "Sorry, Google Map was not found", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = "Directions",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Get Directions")
            }
        }
    }
}

// bottom navigation component
@Composable
fun BottomNavBar(selectedTab: String, onTabSelected: (String) -> Unit) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            //Home Tag button
            Button(
                onClick = { onTabSelected("Home") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == "Home") Color(0xFFE91E63) else Color(0xFFF3F4F6),
                    contentColor = if (selectedTab == "Home") Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Home",
                    fontWeight = if (selectedTab == "Home") FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            }

            //My Tickets tag button
            Button(
                onClick = { onTabSelected("My Tickets") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedTab == "My Tickets") Color(0xFFE91E63) else Color(0xFFF3F4F6),
                    contentColor = if (selectedTab == "My Tickets") Color.White else Color.DarkGray
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "My Tickets",
                    fontWeight = if (selectedTab == "My Tickets") FontWeight.Bold else FontWeight.Normal,
                    fontSize = 14.sp
                )
            }
        }
    }
}

// distanceReturn() function:obtaining and calculating the distance between the user and the cinema
@Composable
fun distanceReturn(): String {
    val context = LocalContext.current
    var distance by remember { mutableStateOf("Distance calculating...") }

    //Launcher applies for precise location and rough location permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            //The distance is calculated after the permission is successfully obtained
            if (locationGranted) {
                calculateDistance(context) { distanceInMeters ->
                    distance = if (distanceInMeters != null) {
                        String.format("%.1f km away", distanceInMeters / 1000f)//  Convert to kilometers and keep one decimal place
                    } else {
                        "Distance unavailable"
                    }
                }
            } else {
                distance = "Location permission denied"
            }
        }
    )

    //A location permission request is automatically initiated when the page is loaded for the first time
    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    return distance
}

// calculateDistance() function:
// Using FusedLocationProviderClient for current device coordinates and the method of the underlying the distance calculation and cinemas
@SuppressLint("MissingPermission")
fun calculateDistance(context: Context, onResult: (Float?) -> Unit){
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation
        .addOnSuccessListener { userLocation: Location? ->
            if (userLocation != null){
                //Set the target latitude and longitude of the cinema
                val cinemaLocation = Location("").apply {
                    latitude = 51.9143
                    longitude = -8.1701
                }
                // Return the straight-line distance from the user's location to the cinema location (unit: meters)
                onResult(userLocation.distanceTo(cinemaLocation))
            } else {
                onResult(null)
            }
        }
        .addOnFailureListener {
            onResult(null)
        }
}