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
import kotlin.jvm.java
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await
import android.Manifest
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // when App starts up, loading all the orders stored locally.
        SeatBookingManager.init(applicationContext)
        setContent {
            CineMasterTheme {
                // call and display the home page
                Home()
            }
        }
    }
}

// Home page implementation and combination
@Composable
fun Home(){
    // Using Scaffold structure to organize the home page
    Scaffold(bottomBar = {Bottom()}) {// fix the bottom buttons at the end.
        paddingValues ->
        Column(// column to stack the components
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(15.dp)// change the space between two components
        ) {
            // Break down each component in home screen for easier maintain
            Spacer(modifier = Modifier.height(5.dp))
            Header()
            Welcome()
            Movies()
            Location()
            Spacer(modifier = Modifier.height(5.dp))
        }
    }
}

// Home page - Header function
@Composable
fun Header(){
    Row(
        // modifier to set the padding to the content
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 5.dp),
        horizontalArrangement = Arrangement.Start
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            // header contents
            Row {
                Text(text = "Cine", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
                Text(text = "Master", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF0000)
                )
            }
            Text(text = "MOVIES BRING US TOGETHER",fontSize = 15.sp, color = Color.Gray, letterSpacing = 1.sp)
        }
    }
}
// Home page - Welcome function
@Composable
fun Welcome(){
    Surface(// surface to add background color to the content
        color = Color(0xFFFFF0F3),
        modifier = Modifier.fillMaxWidth()// modifier to set the padding to the content
    ) {
            //  Welcome contents
        Column(modifier = Modifier.padding(horizontal = 15.dp, vertical = 15.dp)) {
            Text(text = "Welcome to", fontSize = 30.sp, color = Color(0xFF4B5563))
            Text(text = "CineMaster", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Great movies. A better experience.", fontSize = 14.sp, color = Color(0xFF4B5563))
        }
    }
}

// Home page - Movies function
@Composable
fun Movies(){
    // get current page context
    val context = LocalContext.current

    Column(modifier = Modifier.padding(5.dp)) {
        // title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){
            Text(text = "Now Showing", fontSize = 20.sp, fontWeight = FontWeight.Bold)

            // "See all"  button
            Button(
                // will move to Movie list activity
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

        //Movie List
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)// distance between each movie
        ){
            // Movies description
            MovieCard(modifier = Modifier.weight(1f), title = "The Bad Guys", type = "Animation/Comedy", rate = "4.8", imageRes = R.drawable.the_bad_guys)
            MovieCard(modifier = Modifier.weight(1f), title = "NeZha 2", type = "Animation/Fantasy", rate = "4.5", R.drawable.nezha_2)
            MovieCard(modifier = Modifier.weight(1f), title = "Green Book", type = "Comedy/Drama", rate = "4.9", imageRes = R.drawable.green_book)
        }
    }
}

@Composable
// movie card function to display movies in Home page
fun MovieCard(modifier: Modifier = Modifier, title: String, type: String, rate:String, imageRes: Int){
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            // poster
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentScale = ContentScale.Crop // Crop the picture to fill the area and prevent distortion
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Movie name, if the length is longer than one row, then using ellipsis.
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)

            // type
            Text(text = type, color = Color.Gray, fontSize = 10.sp, maxLines = 1)

            // rate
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

            // Detail Button
            Button(
                onClick = {},
                modifier  = Modifier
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
// Home page - Location function
@Composable
fun Location(){
    // using Card() to organise  the location components
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White)// background color: white
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            // components 1 location icon and content. Row()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ){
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

                // text content
                Column(modifier = Modifier.weight(1f)) {
                    // display the cinema name
                    Text(text = "CineMaster Cork", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    // display cinema's address
                    Text(text = "Midleton, Cork", color = Color.Gray, fontSize = 12.sp)
                    // call the distance between users location and cinema's location
                    val distance = distanceReturn()
                    Text(text = distance, color = Color.Gray, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                //Location icon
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

            val context = LocalContext.current
            // get direction button
            Button(
                onClick = {
                    // get direction: to open google map
                    // cinema location by passing latitude and longitude
                    val location = "51.9143,-8.1701"
                    val uri = Uri.parse("google.navigation:q=$location")

                    // create implicit intent
                    val mapIntent = Intent(Intent.ACTION_VIEW,uri)
                    mapIntent.setPackage("com.google.android.apps.maps")

                    // execute and handle the phone without Google map
                    try{
                        context.startActivity(mapIntent)
                    }catch (e: ActivityNotFoundException){
                        // if there is no Google map on this phone
                        Toast.makeText(context,"Sorry, Google Map was not found", Toast.LENGTH_SHORT).show()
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
// Home page - Bottom buttons function
@Composable
fun Bottom(){
    val context = LocalContext.current
    Surface(
        // add a background color to the bottom buttons
        color = Color.LightGray,
        modifier = Modifier.fillMaxWidth()
    ){
        // variable to remember the current selected button
        var selectedTab by remember { mutableStateOf("Home") }

        Row(// add padding to the buttons
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Home button
            Button(
                onClick = { selectedTab = "Home" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,// background color white
                    contentColor = Color.Black// text color black
                )) {
                // content to display Home
                Text(text = if (selectedTab == "Home") "Home   " else "Home")
            }
            // My Ticket button
            Button(
                onClick = {
                    selectedTab = "My Tickets"
                    val intent = Intent(context, MyTicketsActivity::class.java)
                    context.startActivity(intent) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,// background color white
                    contentColor = Color.Black// text color black
                )) {
                // content to display My Ticket
                Text(text = if (selectedTab == "My Tickets") "My Tickets" else "My Tickets")
            }
        }


    }
}


// remember the distance and then return String
@Composable
fun distanceReturn(): String {
    // get current cotext
    val context = LocalContext.current
    // store the distance value and show the message
    var distance by remember { mutableStateOf("Distance calculating...") }

    // permission launcher for dynamic location
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        // callback process: waiting for permission to execute
        onResult = { permissions ->

            // check if user give the permission to access GPS
            val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (locationGranted) {
                // location granted then calculating the distance
                calculateDistance(context) { distanceInMeters ->
                    distance = if (distanceInMeters != null) {
                        // convert to km and keep 1 decimal
                        String.format("%.1f km away", distanceInMeters / 1000f)
                    } else {
                        // distance failed to access
                        "Distance unavailable"
                    }
                }
            } else {
                // user refused to access GPS
                distance = "Location permission denied"
            }
        }
    )

    // first time load the page will automatically request location permit.
    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // return result
    return distance
}

// function to calculate the distance between user and cinema by using a callback listener.
@SuppressLint("MissingPermission")// make sure to get location permission before calling it
fun calculateDistance(context: Context, onResult: (Float?) -> Unit){ // Unit = void

    // get fusedLocationProviderClient example to access users location
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    // get the last time of users location then wait to reply from Google play
    fusedLocationClient.lastLocation
        // if location obtained successfully
        .addOnSuccessListener { userLocation: Location? ->
            // then check if its null
            if (userLocation != null){
                // if not, create cinema's location
                val cinemaLocation = Location("").apply {
                    latitude = 51.9143
                    longitude = -8.1701
                }

                // calculate the distance and return the number based on meters.
                onResult(userLocation.distanceTo(cinemaLocation))
            }
            else{
                onResult(null)
            }
        }
        .addOnFailureListener {
            onResult(null)
        }

}


