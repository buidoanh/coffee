package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appadminapp.R;

public class MainActivity extends AppCompatActivity {

    Button btnLogin_main, btnRegister_main;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        btnLogin_main = findViewById(R.id.btnLogin_main);
        btnRegister_main = findViewById(R.id.btnRegister_main);

        btnLogin_main.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LoginActivity.class))
        );

        btnRegister_main.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, RegisterActivity1.class))
        );
    }
}