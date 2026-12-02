package com.longkai.cinemaster

// using Object-oriented programming structure for managing the movies' information
data class Movie(
    val id: String, // movie id: unique
    val title: String,// movie name
    val type: String,// type
    val director: String,//director
    val starring: String,//main actors
    val duration: Int,//duration
    val description: String,//description
    val posterImageResId: Int,// local drawable images id
    val isComingSoon: Boolean// status for now showing or coming soon
)

//Movie Data Warehouse (Singleton Object)
//store and provide all movie data within the application, facilitating unified reading by various pages
object MovieRepository {
    // create a movie list to easily display the movies in movie list activity
    val movies = listOf(
        // === Now Showing (8 movies) ===
        Movie(
            id = "the_bad_guys",
            title = "The Bad Guys",
            type = "Animation/Comedy",
            director = "Pierre Perifel",
            starring = "Sam Rockwell, Marc Maron, Awkwafina (voices)",
            duration = 100,
            description = "Mr. Wolf leads a famous gang of animal criminals, including a snake, shark, piranha, and tarantula. After they are finally caught, the group agrees to pretend they have become good citizens. But when Wolf begins to enjoy helping others, the gang must decide whether they really want to change.",
            posterImageResId = R.drawable.the_bad_guys,
            isComingSoon = false
        ),
        Movie(
            id = "nezha_2",
            title = "NeZha 2",
            type = "Animation/Fantasy",
            director = "Jiaozi (Yu Yang)",
            starring = "Lü Yanting, Han Mo, Chen Hao (voices)",
            duration = 142,
            description = "After a terrible battle, Ne Zha and Ao Bing must find a way to restore their physical bodies. Ne Zha begins a dangerous journey involving gods, dragons, and powerful enemies. As hidden truths emerge, he faces difficult choices between protecting his family, helping his friend, and challenging the fate others have chosen for him.",
            posterImageResId = R.drawable.nezha_2,
            isComingSoon = false
        ),
        Movie(
            id = "green_book",
            title = "Green Book",
            type = "Comedy/Drama",
            director = "Peter Farrelly",
            starring = "Viggo Mortensen, Mahershala Ali, Linda Cardellini",
            duration = 130,
            description = "In 1962, Tony Lip, an Italian-American driver, is hired to take talented pianist Dr. Don Shirley on a concert tour through the southern United States. Their different backgrounds lead to arguments and misunderstandings, but the journey also brings an unexpected friendship as they face prejudice and learn to respect each other.",
            posterImageResId = R.drawable.green_book,
            isComingSoon = false
        ),
        Movie(
            id = "titanic",
            title = "Titanic",
            type = "Romance/Drama",
            director = "James Cameron",
            starring = "Leonardo DiCaprio, Kate Winslet, Billy Zane",
            duration = 195,
            description = "In 1912, Jack, a young artist, meets Rose, a wealthy passenger, aboard the Titanic on its first voyage. Despite belonging to different social classes, they fall in love. Their relationship is suddenly tested when the ship strikes an iceberg, turning a romantic journey into a desperate fight for survival.",
            posterImageResId = R.drawable.titanic,
            isComingSoon = false
        ),
        Movie(
            id = "forrest_gump",
            title = "Forrest Gump",
            type = "Drama/Romance",
            director = "Robert Zemeckis",
            starring = "Tom Hanks, Robin Wright, Gary Sinise",
            duration = 142,
            description = "Forrest Gump is a kind-hearted man from Alabama who experiences several major moments in American history. Although others often underestimate him, Forrest finds success in sports, the army, and business. Through every unexpected adventure, he never forgets Jenny, the childhood friend who remains the most important person in his life.",
            posterImageResId = R.drawable.forrest_gump,
            isComingSoon = false
        ),
        Movie(
            id = "shawshank_redemption",
            title = "The Shawshank Redemption",
            type = "Drama",
            director = "Frank Darabont",
            starring = "Tim Robbins, Morgan Freeman, Bob Gunton",
            duration = 142,
            description = "After being convicted of murdering his wife, banker Andy Dufresne is sent to Shawshank Prison. There he develops a friendship with fellow inmate Red and struggles to survive a harsh environment. Over many years, Andy uses patience, intelligence, and hope to build a life behind bars while dreaming of freedom.",
            posterImageResId = R.drawable.shawshank_redemption,
            isComingSoon = false
        ),
        Movie(
            id = "furious_7",
            title = "Furious 7",
            type = "Action/Crime",
            director = "James Wan",
            starring = "Vin Diesel, Paul Walker, Dwayne Johnson",
            duration = 137,
            description = "Dominic Toretto and his team are trying to live peaceful lives when Deckard Shaw begins targeting them to avenge his brother. Forced back into action, the crew travels across the world, facing dangerous enemies and incredible driving missions. Through every challenge, friendship, loyalty, and family remain at the heart of their journey.",
            posterImageResId = R.drawable.furious_7,
            isComingSoon = false
        ),
        Movie(
            id = "flipped",
            title = "Flipped",
            type = "Romance/Drama",
            director = "Rob Reiner",
            starring = "Madeline Carroll, Callan McAuliffe, Rebecca De Mornay",
            duration = 90,
            description = "When Juli Baker first meets Bryce Loski, she immediately likes him, but Bryce does not feel the same way. As they grow older, their feelings gradually change. Told from both children's perspectives, this warm coming-of-age story explores first love, family, friendship, and the importance of seeing people beyond first impressions.",
            posterImageResId = R.drawable.flipped,
            isComingSoon = false
        ),

        // === Coming Soon (2 movies) ===
        Movie(
            id = "spiderman_brand_new_day",
            title = "Spider-Man: Brand New Day (1.Jan)",
            type = "Action/Adventure",
            director = "Destin Daniel Cretton",
            starring = "Tom Holland, Zendaya, Sadie Sink, Jacob Batalon",
            duration = 145,
            description = "With the world having forgotten Peter Parker, Spider-Man continues protecting New York while struggling with loneliness and the loss of his old life. A new series of threats pushes him into dangerous confrontations and tests the limits of his powers. Peter must discover what kind of hero he wants to become.",
            posterImageResId = R.drawable.spiderman_brand_new_day,
            isComingSoon = true
        ),
        Movie(
            id = "batman",
            title = "The Batman (2/Jan)",
            type = "Action/Crime",
            director = "Matt Reeves",
            starring = "Robert Pattinson, Zoë Kravitz, Paul Dano",
            duration = 176,
            description = "In Gotham City, a mysterious killer known as the Riddler begins targeting powerful figures and leaving clues for Batman. As Bruce Wayne investigates, he uncovers corruption connected to the city's past and his own family. Working alongside Selina Kyle and police lieutenant James Gordon, Batman must confront a growing threat to Gotham.",
            posterImageResId = R.drawable.batman,
            isComingSoon = true
        )
    )
}
