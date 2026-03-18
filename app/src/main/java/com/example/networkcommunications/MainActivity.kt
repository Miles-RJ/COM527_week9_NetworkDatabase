package com.example.networkcommunications

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.networkcommunications.ui.theme.NetworkCommunicationsTheme
import com.github.kittinunf.fuel.gson.responseObject
import com.github.kittinunf.fuel.httpGet
import com.github.kittinunf.result.Result

class MainActivity : ComponentActivity() {

    val serverUrl = "http://10.0.2.2:3000"

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NetworkCommunicationsTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        MediumTopAppBar(
                            title = { Text("Artists Database") },
                            actions = {
                                Button(
                                    onClick = {
                                        navController.navigate("searchArtistsScreen") { popUpTo("searchArtistsScreen") }
                                    }
                                ) {
                                    Text("Search Artists")
                                }
                                Button(
                                    onClick = {
                                        navController.navigate("createArtistScreen")
                                    }
                                ) {
                                    Text("Create Artist")
                                }
                            }
                        )
                    }
                ) { innerPadding ->


                    Column(modifier = Modifier.padding(innerPadding)) {
                        NavHost(navController, startDestination = "searchArtistsScreen") {
                            composable("searchArtistsScreen") {
                                SearchArtists()
                            }
                            composable("createArtistScreen") {
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun SearchArtists() {

        var artistName by remember { mutableStateOf("") }
        var results = remember { mutableStateListOf<Song>() }
        var errorMsg by remember { mutableStateOf("") }

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {

            TextField(
                value = artistName,
                onValueChange = {
                    artistName = it
                },
                singleLine = true
            )
            Button(
                onClick = {
                    getResults(artistName,
                        onError = {
                            results.clear()
                            errorMsg = it
                        },
                        onResultsFound = {
                            errorMsg = ""
                            it.forEach() {
                                results.add(it)
                            }
                        }
                    )
                }
            ) {
                Text("Search For Artist")
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                DisplayResults(results)
                Text(errorMsg)
            }


        }
    }

    @Composable
    fun DisplayResults(results: List<Song>) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(results) {song ->
                Text("- ID: ${song.id}, Title: ${song.title}, Artist: ${song.artist}, Year: ${song.year}, Downloads: ${song.downloads}, Price: £${song.price}, Quantity: ${song.quantity}\n")
            }
        }
    }

    fun getResults(artistName: String, onError: (String) -> Unit, onResultsFound: (List<Song>) -> Unit)  {

        val url = "$serverUrl/artist/$artistName"
        url.httpGet().responseObject<List<Song>> { request, response, result ->
            when (result) {
                is Result.Success -> {
                    onResultsFound(result.get())
                }

                is Result.Failure -> {
                    onError("ERROR ${result.error.message}\n server URL: $url")
                }
            }
        }
    }

    @Composable
    fun CreateSong() {

        var titleState by remember { mutableStateOf("") }
        var artistState by remember { mutableStateOf("") }
        var yearState by remember { mutableStateOf("") }
        var downloadsState by remember { mutableStateOf("") }
        var priceState by remember { mutableStateOf("") }
        var quantityState by remember { mutableStateOf("") }
        var errorMsgState by remember { mutableStateOf("") }


        Column(modifier = Modifier.fillMaxSize()) {

            // Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val labelModifier = Modifier.padding(4.dp).weight(1f)
                val entryModifier = Modifier.padding(2.dp).weight(2f)

                Text("Title: ", modifier = labelModifier)

                TextField(
                    modifier = entryModifier,
                    singleLine = true,
                    value = titleState,
                    onValueChange = {
                        titleState = it
                    }
                )
            }

            // Artist
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val labelModifier = Modifier.padding(4.dp).weight(1f)
                val entryModifier = Modifier.padding(2.dp).weight(2f)

                Text("Artist: ", modifier = labelModifier)

                TextField(
                    modifier = entryModifier,
                    singleLine = true,
                    value = artistState,
                    onValueChange = {
                        artistState = it
                    }
                )
            }

            // Year
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val labelModifier = Modifier.padding(4.dp).weight(1f)
                val entryModifier = Modifier.padding(2.dp).weight(2f)

                Text("Year: ", modifier = labelModifier)

                TextField(
                    modifier = entryModifier,
                    singleLine = true,
                    value = yearState,
                    onValueChange = {
                        yearState = it
                    }
                )
            }

            // Downloads
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val labelModifier = Modifier.padding(4.dp).weight(1f)
                val entryModifier = Modifier.padding(2.dp).weight(2f)

                Text("Downloads: ", modifier = labelModifier)

                TextField(
                    modifier = entryModifier,
                    singleLine = true,
                    value = downloadsState,
                    onValueChange = {
                        downloadsState = it
                    }
                )
            }

            // Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val labelModifier = Modifier.padding(4.dp).weight(1f)
                val entryModifier = Modifier.padding(2.dp).weight(2f)

                Text("Price: ", modifier = labelModifier)

                TextField(
                    modifier = entryModifier,
                    singleLine = true,
                    value = priceState,
                    onValueChange = {
                        priceState = it
                    }
                )
            }

            // Quantity
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                val labelModifier = Modifier.padding(4.dp).weight(1f)
                val entryModifier = Modifier.padding(2.dp).weight(2f)

                Text("Quantity: ", modifier = labelModifier)

                TextField(
                    modifier = entryModifier,
                    singleLine = true,
                    value = quantityState,
                    onValueChange = {
                        quantityState = it
                    }
                )
            }

            Button(
                onClick = {
                    errorMsgState = "Functionality not yet implemented"
                }
            ) {
                Text("Create Song")
            }

            Text(errorMsgState)
        }
    }
}