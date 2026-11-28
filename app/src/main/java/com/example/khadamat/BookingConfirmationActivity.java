/*
 * Projet : KHADAMAT
 * Fichier : BookingConfirmationActivity.java
 * Description : Écran prestataire : consultation des demandes, prix final, Accepter / Refuser
 * Responsable(s) :
 * - EL OUALI Ahmed
 */
package com.example.khadamat;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class BookingConfirmationActivity extends AppCompatActivity {

    private TextView tvBookingWelcome, tvSelectedRequest;
    private ListView listRequests;
    private EditText etPrixFinal;
    private Button btnAccept, btnRefuse;

    // ----- Données fictives (champs alignés sur la future table Bricole : date_bricole, prix_final, status) -----
    private ArrayList<String> clients = new ArrayList<>();
    private ArrayList<String> services = new ArrayList<>();
    private ArrayList<String> dates = new ArrayList<>();
    private ArrayList<String> statuts = new ArrayList<>();
    private ArrayList<String> prixFinaux = new ArrayList<>(); // "" tant qu'aucun prix final

    private ArrayAdapter<String> adapter;
    private int selectedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        tvBookingWelcome = findViewById(R.id.tvBookingWelcome);
        tvSelectedRequest = findViewById(R.id.tvSelectedRequest);
        listRequests = findViewById(R.id.listRequests);
        etPrixFinal = findViewById(R.id.etPrixFinal);
        btnAccept = findViewById(R.id.btnAccept);
        btnRefuse = findViewById(R.id.btnRefuse);

        // Message de bienvenue (donnée reçue par Intent)
        String username = getIntent().getStringExtra("username");
        if (username == null) {
            username = "";
        }
        tvBookingWelcome.setText(getString(R.string.welcome_message, username));

        // Données fictives
        ajouterDemande("Youssef Alaoui", getString(R.string.prof_plombier), "25/12/2026 10:00", getString(R.string.status_pending));
        ajouterDemande("Salma Bennani", getString(R.string.prof_menage), "26/12/2026 14:30", getString(R.string.status_pending));
        ajouterDemande("Karim Idrissi", getString(R.string.prof_electricien), "27/12/2026 09:00", getString(R.string.status_pending));
        ajouterDemande("Fatima Zahra El Fassi", getString(R.string.prof_reparation), "28/12/2026 16:00", getString(R.string.status_pending));
        ajouterDemande("Omar Tazi", getString(R.string.prof_plombier), "29/12/2026 11:15", getString(R.string.status_refused));

        // ListView + ArrayAdapter (simple_list_item_2 avec getView() redéfini)
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_2,
                android.R.id.text1, clients) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                TextView text2 = ligne.findViewById(android.R.id.text2);
                String texte = getString(R.string.booking_row_format,
                        services.get(position), dates.get(position), statuts.get(position));
                if (!prixFinaux.get(position).isEmpty()) {
                    texte = getString(R.string.booking_row_price_format,
                            texte, prixFinaux.get(position));
                }
                text2.setText(texte);
                return ligne;
            }
        };
        listRequests.setAdapter(adapter);

        // Sélection d'une demande
        listRequests.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            etPrixFinal.setText("");
            afficherDemandeSelectionnee();
        });

        // Bouton Accepter
        btnAccept.setOnClickListener(v -> {
            if (selectedPosition < 0) {
                Toast.makeText(this, R.string.msg_select_request, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!statuts.get(selectedPosition).equals(getString(R.string.status_pending))) {
                Toast.makeText(this, R.string.msg_already_processed, Toast.LENGTH_SHORT).show();
                return;
            }
            String prixTexte = etPrixFinal.getText().toString().trim();
            double prix;
            try {
                prix = Double.parseDouble(prixTexte);
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.msg_prix_final_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            if (prix <= 0) {
                Toast.makeText(this, R.string.msg_prix_final_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            final int position = selectedPosition;
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_accept_title)
                    .setMessage(getString(R.string.dialog_accept_message,
                            clients.get(position), prixTexte))
                    .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                        statuts.set(position, getString(R.string.status_accepted));
                        prixFinaux.set(position, prixTexte);
                        adapter.notifyDataSetChanged();
                        etPrixFinal.setText("");
                        afficherDemandeSelectionnee();
                        Toast.makeText(this, R.string.msg_request_accepted, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_no, null)
                    .show();
        });

        // Bouton Refuser
        btnRefuse.setOnClickListener(v -> {
            if (selectedPosition < 0) {
                Toast.makeText(this, R.string.msg_select_request, Toast.LENGTH_SHORT).show();
                return;
            }
            if (!statuts.get(selectedPosition).equals(getString(R.string.status_pending))) {
                Toast.makeText(this, R.string.msg_already_processed, Toast.LENGTH_SHORT).show();
                return;
            }
            final int position = selectedPosition;
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_refuse_title)
                    .setMessage(getString(R.string.dialog_refuse_message, clients.get(position)))
                    .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                        statuts.set(position, getString(R.string.status_refused));
                        adapter.notifyDataSetChanged();
                        afficherDemandeSelectionnee();
                        Toast.makeText(this, R.string.msg_request_refused, Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton(R.string.btn_no, null)
                    .show();
        });
    }

    private void ajouterDemande(String client, String service, String date, String statut) {
        clients.add(client);
        services.add(service);
        dates.add(date);
        statuts.add(statut);
        prixFinaux.add("");
    }

    private void afficherDemandeSelectionnee() {
        if (selectedPosition >= 0) {
            tvSelectedRequest.setText(getString(R.string.booking_selected_format,
                    clients.get(selectedPosition), services.get(selectedPosition),
                    dates.get(selectedPosition), statuts.get(selectedPosition)));
        }
    }

    // ----- Options Menu -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_about_title)
                    .setMessage(R.string.dialog_about_message)
                    .setPositiveButton(R.string.btn_ok, null)
                    .show();
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
