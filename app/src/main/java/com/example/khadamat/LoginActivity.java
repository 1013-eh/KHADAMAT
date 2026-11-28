/*
 * Projet : KHADAMAT
 * Fichier : LoginActivity.java
 * Description : Écran de connexion avec choix du rôle (Client / Prestataire) et cycle de vie
 * Responsable(s) :
 * - BOUSSAK Abderrahman
 */
package com.example.khadamat;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "KhadamatCycleVie";

    private EditText etEmail;
    private EditText etPassword;
    private RadioGroup rgRole;
    private Button btnLogin;
    private Button btnCreateAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        Log.d(TAG, "LoginActivity : onCreate()");

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        rgRole = findViewById(R.id.rgRole);
        btnLogin = findViewById(R.id.btnLogin);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        // Clic sur "Se connecter"
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString();

                if (email.isEmpty()) {
                    Toast.makeText(LoginActivity.this,
                            R.string.msg_login_empty, Toast.LENGTH_SHORT).show();
                } else if (password.length() < 5) {
                    Toast.makeText(LoginActivity.this,
                            R.string.msg_password_short, Toast.LENGTH_SHORT).show();
                } else {
                    Intent intent;
                    if (rgRole.getCheckedRadioButtonId() == R.id.rbPrestataire) {
                        intent = new Intent(LoginActivity.this, BookingConfirmationActivity.class);
                    } else {
                        intent = new Intent(LoginActivity.this, ServiceSearchActivity.class);
                    }
                    intent.putExtra("username", email);
                    startActivity(intent);
                }
            }
        });

        // Clic sur "Créer un compte"
        btnCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    // ----- Cycle de vie (visible dans Logcat, filtre : KhadamatCycleVie) -----
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "LoginActivity : onStart()");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "LoginActivity : onResume()");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "LoginActivity : onPause()");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "LoginActivity : onStop()");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "LoginActivity : onDestroy()");
    }
}
