package com.example.almostfree;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.almostfree.model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput;
    private Button registerButton;
    private TextView loginLink;
    private FirebaseAuth auth;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("users");

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);

        registerButton.setOnClickListener(v -> registerUser());

        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(
                    RegisterActivity.this,
                    LoginActivity.class
            ));
        });
    }

    private void registerUser() {

        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (TextUtils.isEmpty(name)) {
            nameInput.setError("נא להזין שם");
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("כתובת אימייל לא תקינה");
            return;
        }

        if (password.length() < 6) {
            passwordInput.setError("הסיסמה חייבת להכיל לפחות 6 תווים");
            return;
        }

        registerButton.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    registerButton.setEnabled(true);

                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        String uid = auth.getCurrentUser().getUid();
                        User newUser = new User(uid, name, email, System.currentTimeMillis());

                        // Save user in Realtime Database under "users/{uid}"
                        usersRef.child(uid).setValue(newUser)
                                .addOnCompleteListener(dbTask -> {
                                    UserProfileChangeRequest profile =
                                            new UserProfileChangeRequest.Builder()
                                                    .setDisplayName(name)
                                                    .build();

                                    auth.getCurrentUser().updateProfile(profile);

                                    Toast.makeText(
                                            RegisterActivity.this,
                                            "החשבון נוצר בהצלחה!",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    openMainScreen();
                                });
                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "אירעה שגיאה בהרשמה";

                        Toast.makeText(
                                RegisterActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    private void openMainScreen() {
        Intent intent = new Intent(
                RegisterActivity.this,
                MainActivity.class
        );

        startActivity(intent);
        finish();
    }
}
