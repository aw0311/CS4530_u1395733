package com.example.helloandroid

import android.os.Bundle
import android.content.Intent
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val button1 = findViewById<Button>(R.id.button)
        val button2 = findViewById<Button>(R.id.button2)
        val button3 = findViewById<Button>(R.id.button3)
        val button4 = findViewById<Button>(R.id.button4)
        val button5 = findViewById<Button>(R.id.button5)

        setOnClick(button1);
        setOnClick(button2);
        setOnClick(button3);
        setOnClick(button4);
        setOnClick(button5);

    }

    private fun setOnClick(button : Button) {
        button.setOnClickListener {
            val intent = Intent(this, MainActivity2::class.java)

            //Put the button text from the pressed button into the extras intent with name button_text.
            intent.putExtra("button_text", button.text.toString())
            startActivity(intent)
        }
    }
}