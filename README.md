# KHADAMAT - TP1 Développement Mobile (Groupe G8)

Application Android (Java + XML) de mise en relation clients / prestataires.

## Ouvrir le projet
1. Android Studio > File > Open > choisir le dossier `Khadamat`.
2. Attendre la synchronisation Gradle (Internet requis la 1re fois).
3. Lancer sur un émulateur ou un téléphone (Android 8.0 / API 26 minimum).

## Parcours de test
- Login (Client)      -> ServiceSearchActivity
- Login (Prestataire) -> BookingConfirmationActivity
- "Créer un compte"   -> RegisterActivity -> retour au Login
- Mot de passe : 5 caractères minimum (aucune base de données pour l'instant)

## Responsables
- BOUSSAK Abderrahman : LoginActivity
- BOUSSAK Abdellah    : RegisterActivity
- EL OUALI Ahmed      : ServiceSearchActivity, BookingConfirmationActivity

## Cycle de vie (TP1 partie 6)
LoginActivity écrit dans Logcat (filtre : KhadamatCycleVie) :
onCreate / onStart / onResume / onPause / onStop / onDestroy.
Tester : pivoter l'écran, puis observer onPause > onStop > onDestroy > onCreate...
