package com.example.assignment5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.assignment5.ui.theme.Assignment5Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Assignment5Theme {
                val marbleViewModel: MarbleViewModel = viewModel(factory = MarbleViewModel.Factory)

                MarbleGameScreen(marbleViewModel)
                }
            }
        }
    }


@Composable
fun MarbleGameScreen(viewModel: MarbleViewModel) {
    val marbleState by viewModel.marbleState.collectAsStateWithLifecycle()
    val density = LocalDensity.current

    BoxWithConstraints (
        modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray)
    ) {
        LaunchedEffect(maxWidth, maxHeight) {
            with(density ){
                val screenWidthPx = maxWidth.toPx()
                val screenHeightPx = maxHeight.toPx()
                val marbleSizePx = 40.dp.toPx()

                viewModel.setScreenSize(screenWidthPx, screenHeightPx, marbleSizePx)
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .offset(
                        x = with(density) { marbleState.x.toDp() },
                        y = with(density) { marbleState.y.toDp() }
                    )
                    .size(40.dp)
                    .background(Color.Blue, CircleShape)
            )
        }
    }
}