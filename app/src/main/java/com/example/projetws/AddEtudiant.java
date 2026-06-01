package com.example.projetws;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.projetws.beans.Etudiant;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * AddEtudiant — Lab 9
 *
 * Activité principale qui permet d'ajouter un étudiant
 * en envoyant une requête POST au Web Service PHP via Volley.
 *
 * Flux :
 *   Formulaire Android → Volley POST → PHP createEtudiant.php
 *   → MySQL INSERT → JSON → Gson parse → Log
 */
public class AddEtudiant extends AppCompatActivity implements View.OnClickListener {

    // ── Vues ──────────────────────────────────────────────────────────────────
    private EditText   nom, prenom;
    private Spinner    ville;
    private RadioButton m, f;
    private Button     btnAdd, btnVoirListe;
    private TextView   txtStatut;

    // ── Volley ────────────────────────────────────────────────────────────────
    private RequestQueue requestQueue;

    // ── URL du Web Service ────────────────────────────────────────────────────
    // 10.0.2.2 = adresse de localhost vue depuis l'émulateur Android
    private static final String INSERT_URL = "http://10.0.2.2/projet/ws/createEtudiant.php";
    private static final String TAG        = "LAB9";

    // ── Cycle de vie ──────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_etudiant);

        // Initialisation des vues
        nom          = findViewById(R.id.nom);
        prenom       = findViewById(R.id.prenom);
        ville        = findViewById(R.id.ville);
        m            = findViewById(R.id.m);
        f            = findViewById(R.id.f);
        btnAdd       = findViewById(R.id.btnAdd);
        btnVoirListe = findViewById(R.id.btnVoirListe);
        txtStatut    = findViewById(R.id.txtStatut);

        // File d'attente Volley (une seule instance par application)
        requestQueue = Volley.newRequestQueue(this);

        // Listeners
        btnAdd.setOnClickListener(this);
        btnVoirListe.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == btnAdd) {
            if (validerFormulaire()) {
                envoyerEtudiant();
            }
        } else if (v == btnVoirListe) {
            startActivity(new Intent(this, ListEtudiant.class));
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Validation du formulaire
    // ══════════════════════════════════════════════════════════════════════════
    private boolean validerFormulaire() {
        if (nom.getText().toString().trim().isEmpty()) {
            nom.setError("Le nom est obligatoire");
            nom.requestFocus();
            return false;
        }
        if (prenom.getText().toString().trim().isEmpty()) {
            prenom.setError("Le prénom est obligatoire");
            prenom.requestFocus();
            return false;
        }
        return true;
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Envoi de la requête POST via Volley
    // ══════════════════════════════════════════════════════════════════════════
    private void envoyerEtudiant() {
        btnAdd.setEnabled(false);
        txtStatut.setText("⏳ Envoi en cours...");

        StringRequest request = new StringRequest(
                Request.Method.POST,
                INSERT_URL,

                // ── Succès : réponse reçue ────────────────────────────────────
                response -> {
                    Log.d(TAG, "Réponse brute : " + response);

                    // Désérialiser le JSON avec Gson
                    Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
                    Collection<Etudiant> etudiants = new Gson().fromJson(response, type);

                    // Afficher dans Logcat
                    for (Etudiant e : etudiants) {
                        Log.d(TAG, "ETUDIANT : " + e.toString());
                    }

                    txtStatut.setText("✅ Ajout réussi ! " + etudiants.size() + " étudiant(s) en base.");
                    btnAdd.setEnabled(true);
                    viderFormulaire();

                    Toast.makeText(this, "Étudiant ajouté avec succès !", Toast.LENGTH_SHORT).show();
                },

                // ── Erreur réseau ou serveur ──────────────────────────────────
                error -> {
                    Log.e(TAG, "Erreur Volley : " + error.getMessage());
                    txtStatut.setText("❌ Erreur : " + error.getMessage()
                            + "\nVérifiez que XAMPP est démarré.");
                    btnAdd.setEnabled(true);
                }

        ) {
            // ── Paramètres POST envoyés au serveur PHP ────────────────────
            @Override
            protected Map<String, String> getParams() {
                String sexe = m.isChecked() ? "homme" : "femme";

                Map<String, String> params = new HashMap<>();
                params.put("nom",    nom.getText().toString().trim());
                params.put("prenom", prenom.getText().toString().trim());
                params.put("ville",  ville.getSelectedItem().toString());
                params.put("sexe",   sexe);
                return params;
            }
        };

        // Ajouter la requête à la file d'attente Volley
        requestQueue.add(request);
    }

    // Réinitialiser le formulaire après un ajout réussi
    private void viderFormulaire() {
        nom.setText("");
        prenom.setText("");
        m.setChecked(true);
        ville.setSelection(0);
    }
}