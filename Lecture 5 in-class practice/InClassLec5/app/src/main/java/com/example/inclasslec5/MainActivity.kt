package com.example.inclasslec5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.inclasslec5.ui.theme.InClassLec5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Concat()
        }
    }
}

@Composable
fun Concat() {
    var text1 by remember { mutableStateOf("") }
    var text2 by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = text1,
            onValueChange = { text1 = it },
            label = { Text("Input 1") },
            modifier = Modifier.fillMaxWidth()
        )
        TextField(
            value = text2,
            onValueChange = { text2 = it },
            label = { Text("Input 2") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                result = text1 + text2
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Concatenate")
        }
        if (result.isNotEmpty()) {
            Text(
                text = "$result"
            )
        }
    }
}