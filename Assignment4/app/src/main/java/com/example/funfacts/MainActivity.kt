package com.example.funfacts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.funfacts.factsviewmodel.FactsViewModel
import com.example.funfacts.factsviewmodel.FactsViewModelProvider
import com.example.funfacts.ui.theme.FunFactsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: FactsViewModel by viewModels{ FactsViewModelProvider.Factory }
            FunFactsTheme {
                FactsScreen(vm)
            }
        }
    }
}

@Composable
fun FactsScreen(factsVM: FactsViewModel) {
    Column(
        Modifier.fillMaxWidth().padding(50.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        val factsListState = factsVM.factsList.collectAsState()
        val factsList = factsListState.value

        Row {
            Button(onClick = { factsVM.fetchNewFact() }) { Text("Fetch Fact")}
        }

        Spacer(Modifier.height(20.dp))
        Text("Fun Facts", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold,
            color = Color.Blue, modifier=Modifier.padding(10.dp))
        Row {
            LazyColumn {
                items(factsList) { fact ->
                    Text(text = fact.text,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(20.dp))}
            }
        }
    }

}
