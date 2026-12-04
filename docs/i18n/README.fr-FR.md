# SanGuoSha — Client Android WebView non officiel

**Une application Android WebView permettant d'accéder au jeu par navigateur officiel SanGuoSha, créée avec Kotlin et Jetpack Compose.** Elle vise l'apprentissage et l'usage personnel, avec un affichage immersif en mode paysage.

> **Projet non officiel.** Aucune affiliation, approbation ou autorisation des exploitants du jeu. L'application ne fournit ni serveur de jeu ni version hors ligne.

**Langues de la documentation :** [English](../../README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja-JP.md) · [한국어](README.ko-KR.md) · [Español](README.es-ES.md) · **Français**

## Télécharger l’APK

Téléchargez l’APK de la préversion destinée à un usage personnel dans la section **Assets** de [GitHub Releases](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/releases/tag/v1.0-personal).

## Présentation

| Élément | Détail |
| --- | --- |
| Application | SanGuoSha (三国杀) |
| Type | Enveloppe Android WebView non officielle |
| Technologies | Kotlin, Jetpack Compose, Material 3 |
| Moteur Web | Android System WebView |
| Site officiel | [www.sanguosha.com](https://www.sanguosha.com/) |
| Android minimum | Android 7.0 (API 24) |
| Version configurée | `versionName = "1.0"`, `versionCode = 1` |
| Identifiant de l'application | `com.aistudio.sanguosha.webapp` |

## Fonctionnalités

- **Accès au jeu Web officiel :** le site est chargé dans WebView ; les liens externes sont confiés à Android lorsque nécessaire.
- **Mode paysage immersif :** affichage plein écran pour jouer.
- **Écran de démarrage Fox :** courte animation vidéo et affichage de secours en cas d'échec.
- **Avertissement et préférences :** message lors de la première utilisation et option locale « ne plus afficher ».
- **Gestion de session Web :** cookies, DOM Storage et cache par défaut ; la persistance de la connexion dépend aussi du site.
- **Cycle de vie :** gestion des minuteries WebView et tentative de pause/reprise des éléments HTML `<audio>` / `<video>` lors des changements de premier plan. Cela ne garantit pas le contrôle de Web Audio ou des contenus intégrés dans des iframes.
- **Gestion des erreurs :** différencie les erreurs réseau, de certificat SSL et d'arrêt du processus Renderer.
- **Récupération du Renderer :** sur les versions Android compatibles, détruit le WebView défaillant et crée une nouvelle session après un appui sur « Recharger ».
- **Navigation retour :** historique WebView et confirmation de sortie avec deux appuis à la racine.

**Attention :** un rechargement après un arrêt du Renderer peut faire perdre une partie non enregistrée.

## Architecture

Une seule `MainActivity`, des écrans Jetpack Compose et un `WebView` intégré grâce à `AndroidView`. `WebViewLifecycleCoordinator` gère le cycle de vie, les rappels JavaScript asynchrones et le nettoyage. `GameWebViewSessionManager` gère les identifiants de session et les états d'erreur/récupération. Le projet inclut des tests JUnit/Robolectric et la dépendance Roborazzi.

Fichiers importants : `MainActivity.kt`, `ui/screens/GameScreen.kt`, `FoxStartupScreen.kt`, `DisclaimerScreen.kt`, `ui/components/ErrorOverlay.kt`, `WebViewLifecycleCoordinatorTest.kt`.

## Installation et compilation

1. Installez Android Studio et configurez des versions compatibles du SDK Android, du JDK et de Gradle.
2. Clonez le dépôt :

   ```bash
   git clone https://github.com/fox5211111/Legends-of-the-Three-Kingdoms.git
   ```

3. Ouvrez le projet dans Android Studio et synchronisez Gradle.
4. Vérifiez la configuration locale de signature Debug.
5. Lancez la variante **Debug** sur un appareil Android 7.0+ avec le débogage USB activé. Une connexion au site officiel est nécessaire.

Sous macOS/Linux ou dans un shell compatible :

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

**Windows :** le dépôt contient `gradlew` mais pas actuellement `gradlew.bat`. Utilisez les tâches Gradle d'Android Studio ou un shell compatible.

**Signature :** la configuration Debug référence `debug.keystore` à la racine du projet, fichier exclu de Git. Un nouvel environnement peut nécessiter une configuration locale. Pour installer une mise à jour sans supprimer l'application existante, conservez le même identifiant et certificat de signature. Ne publiez jamais les clés ou mots de passe.

Ce dépôt est principalement destiné aux **compilations Debug pour un usage personnel**.

## Historique et limites

| Étape | Réalisation |
| --- | --- |
| 1 | Cycle de vie WebView, audio en arrière-plan, nettoyage |
| 2 | Suppression de dépendances Gradle inutilisées |
| 3A | Observations et relevés mémoire sur OPPO K13 Turbo |
| 3B | Récupération Renderer, isolation des sessions, gestion des erreurs |

Une comparaison locale de l'étape 2 indiquait une réduction de l'APK Debug d'environ **21,72 MiB à 16,04 MiB** (soit **26,12 %**). Le résultat n'est pas garanti dans tous les environnements et ne démontre pas la compatibilité de tous les appareils.

Commit de référence : [`0dd22e5`](https://github.com/fox5211111/Legends-of-the-Three-Kingdoms/commit/0dd22e517298d2dd55bbdd962d5ecbfbe3bf7caa).

L'application dépend du site officiel, d'Internet et d'Android System WebView. L'API `onRenderProcessGone()` est disponible à partir d'API 26 ; les versions API 24–25 ne disposent pas du même mécanisme de récupération.

**Ces traductions concernent uniquement la documentation GitHub. L'interface de l'application Android n'a pas été localisée dans ces langues.**

**Mentions légales :** ce projet n'est pas une application officielle SanGuoSha et n'est lié ni à l'éditeur ni aux exploitants. Les marques, illustrations et contenus Web appartiennent à leurs ayants droit. Respectez les conditions du site et les lois applicables. Aucun fichier `LICENSE` n'est actuellement fourni : la visibilité publique du code ne constitue pas une autorisation de redistribution.
