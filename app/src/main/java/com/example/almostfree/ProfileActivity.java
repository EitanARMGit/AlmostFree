package com.example.almostfree;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Button myProductsButton =
                findViewById(R.id.myProductsButton);

        Button favoritesButton =
                findViewById(R.id.favoritesButton);

        Button addProductButton =
                findViewById(R.id.addProductButton);

        Button logoutButton =
                findViewById(R.id.logoutButton);

        Button homeButton =
                findViewById(R.id.homeButton);

        myProductsButton.setOnClickListener(v ->
                Toast.makeText(this,
                        "נוסיף כאן את רשימת המוצרים שלך",
                        Toast.LENGTH_SHORT).show()
        );

        favoritesButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    Favorits.class
            );
            startActivity(intent);
        });

        addProductButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    AddProductActivity.class
            );
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        homeButton.setOnClickListener(v -> finish());
    }
}
