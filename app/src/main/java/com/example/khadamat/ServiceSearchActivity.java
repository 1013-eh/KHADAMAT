/*
 * Projet : KHADAMAT
 * Fichier : ServiceSearchActivity.java
 * Description : Écran client : recherche de prestataires par catégorie et demande de service
 * Responsable(s) :
 * - EL OUALI Ahmed
 */
package com.example.khadamat;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ServiceSearchActivity extends AppCompatActivity {

    private TextView tvWelcome, tvDetails;
    private Spinner spinnerCategory;
    private ListView listProviders;
    private LinearLayout layoutDetails;
    private Button btnPickDate, btnPickTime, btnMore, btnRequest;

    // ----- Données fictives (champs alignés sur la future base : nom, profession, prix_proposer, ville, numTel) -----
    private String[] allNoms;
    private String[] allProfessions;
    private String[] allVilles;
    private String[] allTels;
    private String[] allPrix;

    // ----- Liste filtrée affichée dans le ListView -----
    private ArrayList<String> noms = new ArrayList<>();
    private ArrayList<Integer> indexes = new ArrayList<>(); // indice dans les tableaux ci-dessus
    private ArrayAdapter<String> adapter;
    private String[] categories;

    private int selectedIndex = -1;
    private String dateChoisie = "";
    private String heureChoisie = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_search);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvDetails = findViewById(R.id.tvDetails);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        listProviders = findViewById(R.id.listProviders);
        layoutDetails = findViewById(R.id.layoutDetails);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnMore = findViewById(R.id.btnMore);
        btnRequest = findViewById(R.id.btnRequest);

        // Message de bienvenue (donnée reçue par Intent)
        String username = getIntent().getStringExtra("username");
        if (username == null) {
            username = "";
        }
        tvWelcome.setText(getString(R.string.welcome_message, username));

        // Données fictives
        String plomberie = getString(R.string.prof_plombier);
        String electricite = getString(R.string.prof_electricien);
        String menage = getString(R.string.prof_menage);
        String reparation = getString(R.string.prof_reparation);

        allNoms = new String[]{"Hassan Benali", "Rachid El Amrani", "Khadija Naciri",
                "Mohamed Chraibi", "Said Ouazzani", "Nadia Berrada", "Amine Lahlou"};
        allProfessions = new String[]{plomberie, electricite, menage,
                reparation, plomberie, menage, electricite};
        allVilles = new String[]{"Marrakech", "Casablanca", "Rabat",
                "Fès", "Casablanca", "Marrakech", "Rabat"};
        allTels = new String[]{"0661000001", "0662000002", "0663000003",
                "0664000004", "0665000005", "0666000006", "0667000007"};
        allPrix = new String[]{"150", "200", "120", "180", "170", "100", "220"};

        // Spinner des catégories
        categories = new String[]{getString(R.string.cat_all), plomberie, electricite, menage, reparation};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(spinnerAdapter);

        // ListView + ArrayAdapter (simple_list_item_2 avec getView() redéfini)
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_2,
                android.R.id.text1, noms) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                TextView text2 = ligne.findViewById(android.R.id.text2);
                int i = indexes.get(position);
                text2.setText(getString(R.string.provider_price_format,
                        allProfessions[i], allPrix[i]));
                return ligne;
            }
        };
        listProviders.setAdapter(adapter);

        // Filtrage par catégorie
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrer(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Sélection d'un prestataire
        listProviders.setOnItemClickListener((parent, view, position, id) -> {
            selectedIndex = indexes.get(position);
            dateChoisie = "";
            heureChoisie = "";
            btnPickDate.setText(R.string.btn_pick_date);
            btnPickTime.setText(R.string.btn_pick_time);
            tvDetails.setText(getString(R.string.provider_details_format,
                    allNoms[selectedIndex], allProfessions[selectedIndex],
                    allVilles[selectedIndex], allPrix[selectedIndex], allTels[selectedIndex]));
            layoutDetails.setVisibility(View.VISIBLE);
        });

        // DatePickerDialog (date_bricole)
        btnPickDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(this,
                    (view, year, month, day) -> {
                        dateChoisie = String.format(Locale.FRANCE, "%02d/%02d/%d", day, month + 1, year);
                        btnPickDate.setText(getString(R.string.date_chosen, dateChoisie));
                    },
                    c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dialog.show();
        });

        // TimePickerDialog
        btnPickTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this,
                    (view, hour, minute) -> {
                        heureChoisie = String.format(Locale.FRANCE, "%02d:%02d", hour, minute);
                        btnPickTime.setText(getString(R.string.time_chosen, heureChoisie));
                    },
                    c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        // PopupMenu associé au bouton "Plus d'actions"
        btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, btnMore);
            popup.getMenuInflater().inflate(R.menu.menu_provider_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (selectedIndex < 0) {
                    return false;
                }
                if (item.getItemId() == R.id.popup_call) {
                    Toast.makeText(this, getString(R.string.msg_call_provider,
                            allNoms[selectedIndex]), Toast.LENGTH_SHORT).show();
                    return true;
                } else if (item.getItemId() == R.id.popup_city) {
                    Toast.makeText(this, getString(R.string.msg_provider_city,
                            allVilles[selectedIndex]), Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
            popup.show();
        });

        // Demande de service + AlertDialog de confirmation
        btnRequest.setOnClickListener(v -> {
            if (selectedIndex < 0) {
                return;
            }
            if (dateChoisie.isEmpty()) {
                Toast.makeText(this, R.string.msg_select_date, Toast.LENGTH_SHORT).show();
                return;
            }
            if (heureChoisie.isEmpty()) {
                Toast.makeText(this, R.string.msg_select_time, Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_request_title)
                    .setMessage(getString(R.string.dialog_request_message,
                            allNoms[selectedIndex], dateChoisie, heureChoisie))
                    .setPositiveButton(R.string.btn_yes, (dialog, which) -> {
                        Toast.makeText(this, R.string.msg_request_sent, Toast.LENGTH_LONG).show();
                        layoutDetails.setVisibility(View.GONE);
                        selectedIndex = -1;
                    })
                    .setNegativeButton(R.string.btn_no, null)
                    .show();
        });
    }

    // Remplit la liste selon la catégorie choisie puis rafraîchit l'affichage
    private void filtrer(int categoryPosition) {
        noms.clear();
        indexes.clear();
        for (int i = 0; i < allNoms.length; i++) {
            if (categoryPosition == 0 || allProfessions[i].equals(categories[categoryPosition])) {
                noms.add(allNoms[i]);
                indexes.add(i);
            }
        }
        adapter.notifyDataSetChanged();
        selectedIndex = -1;
        layoutDetails.setVisibility(View.GONE);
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
