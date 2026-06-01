# Lab 9 — Consommer un Web Service PHP depuis Android avec Volley

> Module : Programmation Mobile Android  
> Sujet : Web Service PHP 8 + MySQL + Android (Volley + Gson)

---

## 🎬 Démonstration

https://github.com/zkrmyeyes/projetws/blob/main/demo.mp4

---

## 📋 Objectifs

- Créer une base de données **MySQL** pour gérer les étudiants
- Développer un **Web Service PHP** capable d'ajouter et retourner des données en JSON
- Construire une **application Android** qui consomme ce service via **Volley**
- Utiliser **Gson** pour parser la réponse JSON et afficher les résultats

---

## 🏗️ Architecture globale

```
Android (Volley)  →  HTTP POST/GET  →  PHP Web Service  →  MySQL (PDO)
         ↑                                    ↓
      Gson parse  ←  JSON response  ←  json_encode()
```

---

## 🗂️ Structure du projet

```
projetws/
├── demo.mp4                               <- Vidéo de démonstration
├── app/src/main/
│   ├── java/com/example/projetws/
│   │   ├── beans/
│   │   │   └── Etudiant.java             <- Bean (Gson)
│   │   ├── AddEtudiant.java              <- Formulaire + Volley POST
│   │   ├── ListEtudiant.java             <- Liste + popup (challenge)
│   │   └── MainActivity.java
│   ├── res/
│   │   ├── layout/
│   │   │   ├── activity_add_etudiant.xml
│   │   │   └── activity_list_etudiant.xml
│   │   ├── values/
│   │   │   ├── strings.xml
│   │   │   ├── styles.xml
│   │   │   └── themes.xml
│   │   └── xml/
│   │       └── network_security_config.xml
│   └── AndroidManifest.xml
└── build.gradle.kts
```

---

## ⚙️ Mise en place — Partie PHP

### 1. Prérequis
- XAMPP installé — démarrer **Apache** et **MySQL**

### 2. Base de données
Dans `http://localhost/phpmyadmin` → onglet SQL :

```sql
CREATE DATABASE school1 CHARACTER SET utf8;
USE school1;

CREATE TABLE Etudiant (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nom    VARCHAR(50) NOT NULL,
    prenom VARCHAR(50) NOT NULL,
    ville  VARCHAR(50) NOT NULL,
    sexe   VARCHAR(10) NOT NULL
);

INSERT INTO Etudiant (nom, prenom, ville, sexe) VALUES
    ('Lachgar', 'Mohamed', 'Rabat',     'homme'),
    ('Safi',    'Amine',   'Marrakech', 'homme');
```

### 3. Fichiers PHP
Copier le dossier `projet/` dans `C:\xampp\htdocs\projet\`

Structure :
```
C:\xampp\htdocs\projet\
├── classes\Etudiant.php
├── connexion\Connexion.php
├── dao\IDao.php
├── service\EtudiantService.php
└── ws\
    ├── createEtudiant.php
    ├── loadEtudiant.php
    └── deleteEtudiant.php
```

### 4. Tester le Web Service
Ouvrir dans le navigateur :
```
http://localhost/projet/ws/loadEtudiant.php
```

Réponse attendue :
```json
[
  {"id":"1","nom":"Lachgar","prenom":"Mohamed","ville":"Rabat","sexe":"homme"},
  {"id":"2","nom":"Safi","prenom":"Amine","ville":"Marrakech","sexe":"homme"}
]
```

---

## 📱 Mise en place — Partie Android

### 1. Dépendances (`build.gradle.kts`)
```kotlin
implementation("com.android.volley:volley:1.2.1")
implementation("com.google.code.gson:gson:2.10.1")
```

### 2. URL importante
```java
// 10.0.2.2 = localhost vu depuis l'émulateur Android
private static final String INSERT_URL = "http://10.0.2.2/projet/ws/createEtudiant.php";
private static final String LOAD_URL   = "http://10.0.2.2/projet/ws/loadEtudiant.php";
```

### 3. Structure d'une requête Volley POST
```java
StringRequest request = new StringRequest(Request.Method.POST, url,
    response -> {
        Type type = new TypeToken<Collection<Etudiant>>(){}.getType();
        Collection<Etudiant> etudiants = new Gson().fromJson(response, type);
    },
    error -> Log.e("VOLLEY", error.getMessage())
) {
    @Override
    protected Map<String, String> getParams() {
        Map<String, String> params = new HashMap<>();
        params.put("nom", nom.getText().toString());
        return params;
    }
};
requestQueue.add(request);
```

---

## 🧪 Validation — Checklist des tests

| # | Test | Résultat attendu |
|---|---|---|
| 1 | XAMPP démarré | Apache + MySQL verts |
| 2 | `loadEtudiant.php` dans le navigateur | JSON des étudiants |
| 3 | Remplir formulaire + cliquer Ajouter | Toast "Ajout réussi" |
| 4 | Cliquer Voir la liste | Liste des étudiants affichée |
| 5 | Clic sur un étudiant | Popup Modifier / Supprimer |
| 6 | Confirmer suppression | Liste actualisée |

---

## ⚠️ Erreurs courantes

### `NoConnectionError`
**Cause** : XAMPP non démarré ou utilisation de `localhost` au lieu de `10.0.2.2`.  
**Solution** : Vérifier XAMPP et utiliser `10.0.2.2` dans le code Android.

### `Theme.Material3` not found
**Cause** : Thème Material3 non inclus dans les dépendances.  
**Solution** : Utiliser `Theme.AppCompat.Light.DarkActionBar` dans `themes.xml`.

### HTTP bloqué (Android 9+)
**Solution** : Ajouter `network_security_config.xml` + `android:usesCleartextTraffic="true"` dans le Manifest.

---

## 👤 Auteur

- **Nom** : _à compléter_
- **Module** : Programmation Mobile Android
- **Lab** : 9 — Web Service PHP + Volley + Gson