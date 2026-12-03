package com.example.firebase2.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.firebase2.R;
import com.example.firebase2.model.AuthRepository;

/**
 * Lesson 5: the login screen. This is the screen that opens first now (see the manifest).
 *
 * Notice what is NOT imported here: there is no Firebase anywhere in this file.
 * This screen only knows AuthRepository, and AuthRepository calls it back when the
 * answer arrives from the cloud - exactly like GameView in Hangman.
 */
public class LoginActivity extends AppCompatActivity
        implements AuthRepository.AuthCallback,
        AuthRepository.ResetCallback {

    private AuthRepository authRepository;
    private EditText etEmail, etPassword;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authRepository = new AuthRepository();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);
        TextView tvForgot = findViewById(R.id.tvForgot);

        tvForgot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                forgotPassword();
            }
        });
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnLogin.setEnabled(false);
                login();
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));

            }
        });
    }
    private void forgotPassword() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            Toast.makeText(this, "כתבו קודם את האימייל", Toast.LENGTH_SHORT).show();
            return;
        }

        authRepository.resetPassword(email, this);
    }

    @Override
    public void onMailSent() {
        Toast.makeText(this, "אם הכתובת רשומה, שלחנו אליה מייל", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onMailError(String message) {
        Toast.makeText(this, "לא הצלחנו: " + message, Toast.LENGTH_LONG).show();
    }
    // Already logged in from last time? Skip this screen.
    @Override
    protected void onStart() {
        super.onStart();
        if (authRepository.isLoggedIn()) {
            openMainScreen();
        }
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "צריך אימייל וסיסמה", Toast.LENGTH_SHORT).show();
            return;
        }
        authRepository.login(email, password, this);   // "tell me when you know"
    }

    // ---- the two methods AuthRepository calls back ----
    // Registering also logs the user in, so both buttons end exactly the same way.

    @Override
    public void onSuccess() {
        btnLogin.setEnabled(true);
        btnLogin.setAlpha(1f);
        openMainScreen();
    }

    @Override
    public void onError(String message) {
        // wrong password, no such user, email already in use, no internet...
        btnLogin.setEnabled(false);

        Toast.makeText(this, "לא הצלחנו: " + message, Toast.LENGTH_LONG).show();
    }

    private void openMainScreen() {
        startActivity(new Intent(this, MainActivity.class));
        finish();     // so that "back" does not return to the login screen
    }
}