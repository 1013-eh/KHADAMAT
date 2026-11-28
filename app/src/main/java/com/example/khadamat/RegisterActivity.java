/*
 * Projet : KHADAMAT
 * Fichier : RegisterActivity.java
 * Description : Écran de création de compte (Client ou Prestataire)
 * Responsable(s) :
 * - BOUSSAK Abdellah
 */
package com.example.khadamat;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private RadioGroup rgAccountType;
    private EditText etNom, etPrenom, etRegEmail, etNumTel;
    private EditText etCin, etPrixProposer;
    private Spinner spinnerProfession;
    private LinearLayout layoutPrestataire;
    private ImageView imgPhoto;
    private Button btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        rgAccountType = findViewById(R.id.rgAccountType);
        etNom = findViewById(R.id.etNom);
        etPrenom = findViewById(R.id.etPrenom);
        etRegEmail = findViewById(R.id.etRegEmail);
        etNumTel = findViewById(R.id.etNumTel);
        etCin = findViewById(R.id.etCin);
        etPrixProposer = findViewById(R.id.etPrixProposer);
        spinnerProfession = findViewById(R.id.spinnerProfession);
        layoutPrestataire = findViewById(R.id.layoutPrestataire);
        imgPhoto = findViewById(R.id.imgPhoto);
        btnRegister = findViewById(R.id.btnRegister);

        // Données fictives du Spinner (profession)
        String[] professions = {
                getString(R.string.prof_plombier),
                getString(R.string.prof_electricien),
                getString(R.string.prof_menage),
                getString(R.string.prof_reparation)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, professions);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProfession.setAdapter(adapter);

        // Afficher / cacher les champs du Prestataire
        rgAccountType.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbRegPrestataire) {
                    layoutPrestataire.setVisibility(View.VISIBLE);
                } else {
                    layoutPrestataire.setVisibility(View.GONE);
                }
            }
        });

        // Photo de profil (simple espace réservé)
        imgPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(RegisterActivity.this,
                        R.string.msg_photo_soon, Toast.LENGTH_SHORT).show();
            }
        });

        // Clic sur "S'inscrire"
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                inscrire();
            }
        });
    }

    private void inscrire() {
        String nom = etNom.getText().toString().trim();
        String prenom = etPrenom.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String numTel = etNumTel.getText().toString().trim();

        if (nom.isEmpty() || prenom.isEmpty() || email.isEmpty() || numTel.isEmpty()) {
            Toast.makeText(this, R.string.msg_fields_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!email.contains("@")) {
            Toast.makeText(this, R.string.msg_email_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        if (numTel.length() != 10) {
            Toast.makeText(this, R.string.msg_phone_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validation supplémentaire pour le Prestataire
        if (rgAccountType.getCheckedRadioButtonId() == R.id.rbRegPrestataire) {
            String cin = etCin.getText().toString().trim();
            String prix = etPrixProposer.getText().toString().trim();

            if (cin.isEmpty()) {
                Toast.makeText(this, R.string.msg_cin_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            double prixProposer;
            try {
                prixProposer = Double.parseDouble(prix);
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.msg_prix_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            if (prixProposer <= 0) {
                Toast.makeText(this, R.string.msg_prix_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_LONG).show();
        finish(); // retour à LoginActivity
    }
}
