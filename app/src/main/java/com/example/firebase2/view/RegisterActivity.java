package com.example.firebase2.view;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.firebase2.R;
import com.example.firebase2.model.AuthRepository;


public class RegisterActivity extends AppCompatActivity
        implements AuthRepository.AuthCallback {

    private AuthRepository authRepository;
    private EditText etEmail, etPassword, etPassword2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        authRepository = new AuthRepository();
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        etPassword2 = findViewById(R.id.etRegPassword2);
        Button btnCreate = findViewById(R.id.btnCreate);

        btnCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                register();
            }
        });
    }

    private void register() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String password2 = etPassword2.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "צריך למלא אימייל וסיסמה", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "הסיסמה צריכה 6 תווים לפחות", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(password2)) {
            Toast.makeText(this, "שתי הסיסמאות לא זהות", Toast.LENGTH_SHORT).show();
            return;
        }

        authRepository.register(email, password, this);
    }

    @Override
    public void onSuccess() {
        Toast.makeText(this, "נרשמת בהצלחה", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onError(String message) {
        Toast.makeText(this, "ההרשמה נכשלה: " + message, Toast.LENGTH_LONG).show();
    }
}