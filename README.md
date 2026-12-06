# 🤍 Petit Suivi

**L'appli de suivi bébé pensée pour les parents fatigués.** Tétées, biberons, changes, dodo, soins : un toucher pour noter, rien d'autre.
Gratuite, sans compte, sans pub, sans internet : les données restent sur le téléphone.

*A dead-simple, offline, privacy-first baby tracker for Android (breastfeeding, bottles, diapers, sleep). French UI.*

<p align="center">
  <img src="docs/accueil.png" width="250" alt="Écran d'accueil">
  <img src="docs/journee.png" width="250" alt="Journée">
  <img src="docs/nuit.png" width="250" alt="Mode nuit avec chrono de tétée">
</p>

## Pourquoi

À la maternité on reçoit un carnet papier pour noter les tétées et les changes. À 3 h du matin, on ne retrouve ni le carnet ni le stylo, et on ne sait plus quel sein était le dernier.
Petit Suivi remplace ce carnet : de grosses tuiles, et la réponse aux deux questions qui comptent la nuit : **« c'était il y a combien de temps ? »** et **« quel sein maintenant ? »**

## Fonctionnalités

- 🤱 **Tétées** avec chrono, bouton *changer de sein*, et le sein **à suivre** indiqué automatiquement
- 🍼 **Biberons** en un toucher (30, 60, 90… ml)
- 🧷 **Changes** pipi / selles
- 🌙 **Sommeil** avec durée
- 🛁 **Soins & santé** : nez, visage, vitamines, bain, cordon, médicaments, température
- 📊 **Bilan** sur 7 ou 30 jours : moyennes par jour (repas, ml ou minutes au sein, changes, sommeil, intervalle entre repas) et détail jour par jour
- 📋 Résumé du jour, historique jour par jour, notes pour la sage-femme ou le pédiatre, humeur du jour
- ✏️ Heure modifiable pour noter après coup, modification et suppression des entrées
- 🌗 Mode sombre automatique pour les tétées de nuit
- 🏠 **Widget** d'écran d'accueil : chrono de la tétée ou du dodo en direct, dernier repas, sein à suivre, boutons rapides
- 🔄 **Mise à jour automatique** depuis les releases GitHub
- 🌍 **Langue du téléphone** détectée automatiquement : français, English, español, Deutsch, italiano, português (ajouter une langue : copier un bloc dans [`assets/i18n.js`](assets/i18n.js))
- 🔒 Aucune donnée ne quitte le téléphone, aucun compte, aucun traceur

## Installation

### iPhone (et tout navigateur)

1. Ouvrir **https://jessux.github.io/petit-suivi/** dans **Safari**
2. Bouton **Partager** → **Sur l'écran d'accueil**
3. L'appli s'ouvre en plein écran et fonctionne hors ligne. Mise à jour automatique au lancement suivant.

### Android

1. Télécharger `Petit-Suivi.apk` depuis la [dernière release](https://github.com/jessux/petit-suivi/releases/latest)
2. L'ouvrir sur le téléphone et autoriser l'installation (Android 8+)
3. Optionnel : appui long sur l'écran d'accueil → Widgets → Petit Suivi

## Développement

Volontairement minimaliste : une seule page HTML (`assets/index.html`) dans une WebView, quelques classes Java, **sans Gradle ni dépendance**.

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1   # Android SDK (build-tools 35, platform 35) + JDK
```

Chaque tag `v*` est compilé par GitHub Actions et publié en release. Pour tester l'interface dans un navigateur, il suffit de servir le dossier `assets/`.

## Contribuer

Idées, bugs, traductions : les [issues](https://github.com/jessux/petit-suivi/issues) et pull requests sont les bienvenues. Gardons l'appli simple : chaque ajout doit rester utilisable d'une main à 3 h du matin.

## Licence

[MIT](LICENSE)
