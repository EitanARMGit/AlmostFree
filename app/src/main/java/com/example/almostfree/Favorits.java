package com.example.almostfree;



import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;


public class Favorits extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorits);

        Button backButton = findViewById(R.id.backButton);

        backButton.setOnClickListener(v -> finish());
    }
}
