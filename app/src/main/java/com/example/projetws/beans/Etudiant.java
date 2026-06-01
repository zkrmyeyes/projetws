package com.example.projetws.beans;

/**
 * Classe Etudiant — Lab 9 (côté Android)
 * Bean utilisé par Gson pour désérialiser la réponse JSON du serveur PHP.
 * Les noms des attributs DOIVENT correspondre aux clés JSON retournées par PHP.
 */
public class Etudiant {
    private int    id;
    private String nom;
    private String prenom;
    private String ville;
    private String sexe;

    // Constructeur vide requis par Gson
    public Etudiant() {}

    public Etudiant(int id, String nom, String prenom, String ville, String sexe) {
        this.id     = id;
        this.nom    = nom;
        this.prenom = prenom;
        this.ville  = ville;
        this.sexe   = sexe;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int    getId()     { return id;     }
    public String getNom()    { return nom;    }
    public String getPrenom() { return prenom; }
    public String getVille()  { return ville;  }
    public String getSexe()   { return sexe;   }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setId(int id)          { this.id     = id;     }
    public void setNom(String nom)     { this.nom    = nom;    }
    public void setPrenom(String p)    { this.prenom = p;      }
    public void setVille(String ville) { this.ville  = ville;  }
    public void setSexe(String sexe)   { this.sexe   = sexe;   }

    @Override
    public String toString() {
        return nom + " " + prenom + " — " + ville + " (" + sexe + ")";
    }
}