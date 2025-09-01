package com.example.helloandroid

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView
import android.widget.Button
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        // get the textView in the MainActivity2
        val textView = findViewById<TextView>(R.id.textView)
        // get the back button in the MainActivity2
        val backButton = findViewById<Button>(R.id.backButton)

        // get the text from the pressed button in MainActivity1
        val buttonText = intent.getStringExtra("button_text")

        // set the textView text to the pressed button text
        textView!!.text = buttonText

        // go back to MainActivity1 when back button is clicked
        backButton.setOnClickListener { finish() }
    }
}