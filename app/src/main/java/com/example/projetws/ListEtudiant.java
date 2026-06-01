package com.example.projetws;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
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
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * ListEtudiant — Lab 9 (Challenge)
 *
 * Affiche la liste complète des étudiants récupérée via GET.
 * Clic sur un élément → popup avec options : Modifier / Supprimer.
 * Confirmation avant suppression.
 * Actualisation automatique après chaque opération.
 */
public class ListEtudiant extends AppCompatActivity {

    // ── Vues ──────────────────────────────────────────────────────────────────
    private ListView listView;
    private Button   btnRefresh;

    // ── Données ───────────────────────────────────────────────────────────────
    private ArrayAdapter<String> adapter;
    private List<Etudiant>       etudiants = new ArrayList<>();

    // ── Volley ────────────────────────────────────────────────────────────────
    private RequestQueue requestQueue;
    private static final String LOAD_URL   = "http://10.0.2.2/projet/ws/loadEtudiant.php";
    private static final String TAG        = "LAB9";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_etudiant);

        listView   = findViewById(R.id.listView);
        btnRefresh = findViewById(R.id.btnRefresh);

        requestQueue = Volley.newRequestQueue(this);

        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, new ArrayList<>());
        listView.setAdapter(adapter);

        // Charger la liste au démarrage
        chargerEtudiants();

        // Bouton rafraîchir
        btnRefresh.setOnClickListener(v -> chargerEtudiants());

        // Clic sur un élément → popup
        listView.setOnItemClickListener((parent, view, position, id) -> {
            afficherPopup(etudiants.get(position));
        });
    }

    // ══════════════════════════════════════════════════════════════════════════
    // GET — Charger tous les étudiants
    // ══════════════════════════════════════════════════════════════════════════
    private void chargerEtudiants() {
        StringRequest request = new StringRequest(
                Request.Method.GET,
                LOAD_URL,
                response -> {
                    Log.d(TAG, "Liste : " + response);

                    Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
                    Collection<Etudiant> data = new Gson().fromJson(response, type);

                    etudiants.clear();
                    etudiants.addAll(data);

                    // Mettre à jour l'adaptateur
                    adapter.clear();
                    for (Etudiant e : etudiants) {
                        adapter.add(e.getNom() + " " + e.getPrenom()
                                + " — " + e.getVille() + " (" + e.getSexe() + ")");
                    }
                    adapter.notifyDataSetChanged();

                    Toast.makeText(this, etudiants.size() + " étudiant(s) chargé(s)",
                            Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.e(TAG, "Erreur chargement : " + error.getMessage());
                    Toast.makeText(this, "Erreur de connexion au serveur",
                            Toast.LENGTH_SHORT).show();
                }
        );
        requestQueue.add(request);
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Popup : Modifier ou Supprimer
    // ══════════════════════════════════════════════════════════════════════════
    private void afficherPopup(Etudiant etudiant) {
        String[] options = {"✏️ Modifier", "🗑️ Supprimer"};

        new AlertDialog.Builder(this)
                .setTitle(etudiant.getNom() + " " + etudiant.getPrenom())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        // Modifier → ouvrir formulaire pré-rempli (à implémenter)
                        Toast.makeText(this, "Modifier : " + etudiant.getNom(),
                                Toast.LENGTH_SHORT).show();
                    } else {
                        // Supprimer → confirmation d'abord
                        confirmerSuppression(etudiant);
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // Alerte de confirmation avant suppression
    // ══════════════════════════════════════════════════════════════════════════
    private void confirmerSuppression(Etudiant etudiant) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmer la suppression")
                .setMessage("Supprimer " + etudiant.getNom() + " " + etudiant.getPrenom() + " ?")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    supprimerEtudiant(etudiant);
                })
                .setNegativeButton("Annuler", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    // ══════════════════════════════════════════════════════════════════════════
    // POST — Supprimer un étudiant
    // ══════════════════════════════════════════════════════════════════════════
    private void supprimerEtudiant(Etudiant etudiant) {
        StringRequest request = new StringRequest(
                Request.Method.POST,
                "http://10.0.2.2/projet/ws/deleteEtudiant.php",
                response -> {
                    Toast.makeText(this, "✅ Étudiant supprimé !", Toast.LENGTH_SHORT).show();
                    chargerEtudiants(); // Actualiser la liste
                },
                error -> Toast.makeText(this, "❌ Erreur suppression", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected java.util.Map<String, String> getParams() {
                java.util.Map<String, String> params = new java.util.HashMap<>();
                params.put("id", String.valueOf(etudiant.getId()));
                return params;
            }
        };
        requestQueue.add(request);
    }
}