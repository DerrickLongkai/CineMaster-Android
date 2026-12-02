package com.longkai.cinemaster

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.longkai.cinemaster.ui.theme.CineMasterTheme

// Movie Details Activity:
// Responsible for receiving the movie ID passed from the previous page and
// rendering and displaying the complete details and operation buttons of the movie
class MovieDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1.Receive the passed movie id string from the Intent
        val movieId = intent.getStringExtra("MOVIE_ID")
        // 2. Search for the corresponding movie object from the unified data source (MovieRepository) based on the id.
        //If it cannot be found, the first movie will be displayed by default
        val movie = MovieRepository.movies.find { it.id == movieId } ?: MovieRepository.movies[0]

        setContent {
            CineMasterTheme {
                MovieDetailsScreen(
                    movie = movie,
                    onBackClick = { finish() },// Close the current page when you click the back icon
                    onActionClick = {
                        if (!movie.isComingSoon) {
                            // Now Showing: move to show time activity
                            val intent = Intent(this, ShowTimeActivity::class.java)
                            intent.putExtra("MOVIE_TITLE", movie.title)
                            startActivity(intent)
                        } else {
                            // Coming Soon: can not book a ticket.
                        }
                    }
                )
            }
        }
    }
}

//UI combination function of the movie details page
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailsScreen(
    movie: Movie,
    onBackClick: () -> Unit,
    onActionClick: () -> Unit
) {
    Scaffold(
        //Top navigation bar: Only a back button
        topBar = {
            TopAppBar(
                title = { Text(text = "", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.Black
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White//background color white

    ) { paddingValues ->
        //Detailed content area
        //Supports vertical scrolling
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // movie poster
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = movie.posterImageResId),
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // movie title
            Text(
                text = movie.title,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            // type and duration
            Text(
                text = "${movie.type} · ${movie.duration} min",
                fontSize = 14.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(10.dp))

            // director
            Text(
                text = "Director: ${movie.director}",
                fontSize = 14.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(4.dp))

            // main actors
            Text(
                text = "Starring: ${movie.starring}",
                fontSize = 14.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Description title
            Text(
                text = "Description",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Description content
            Text(
                text = movie.description,
                fontSize = 14.sp,
                color = Color.Black,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // bottom dynamic bottons to display different text and colors based on whether the movie isComingSoon or not
            Button(
                onClick = onActionClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (movie.isComingSoon) Color.Gray else Color(0xFFE91E63)
                ),
                shape = RoundedCornerShape(25.dp)
            ) {
                Text(
                    text = if (movie.isComingSoon) "Coming Soon" else "Select Showtime",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}