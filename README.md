# VoLTE Caller ID Fix

Module Xposed (Vector / LSPosed) qui corrige un bug VoLTE de certaines ROM custom
basées sur AOSP/LineageOS : **le numéro de l'appelant s'affiche suivi de votre propre numéro**,
par exemple `+41215550101+41795550199`. Le numéro ne correspond alors à aucun contact,
et aucun nom ne s'affiche.

Testé sur un **Xiaomi Mi 9 Lite (pyxis)** sous **EvolutionX (Android 15)**, réseau **Swisscom**,
avec **Vector 2.2**.

> 🤖 **Développé avec l'IA.** Ce projet a été réalisé par cercle10 avec l'assistance de
> **Claude** (Anthropic) : le diagnostic du bug, le code du module, les tests et le script de
> construction ont été écrits avec l'IA, puis validés sur un vrai téléphone.

## Cause

Avec la VoLTE, la pile IMS du modem transmet l'identité de l'appelant (extra `oi` de
`ImsCallProfile`) sous la forme :

```
+41215550101&+41795550199
```

L'app Téléphone supprime ensuite les caractères non numérotables (`&`), ce qui colle les
deux numéros. Changer le profil modem (MBN) via QPST/PDC ne change rien : le problème vient
de la manière dont Android interprète cette valeur.

## Ce que fait le module

Dans le processus `com.android.phone` uniquement :

1. **`ImsCallProfile.getCallExtra(...)`** : la valeur renvoyée est corrigée à la source.
2. **`android.telecom.Connection.setAddress(Uri, int)`** : sécurité supplémentaire sur le numéro
   transmis à Telecom (écran d'appel, journal d'appels, notifications).

Formats corrigés (on garde le premier numéro) :

| Reçu | Corrigé |
|---|---|
| `+41215550101&+41795550199` | `+41215550101` |
| `+41215550101+41795550199` | `+41215550101` |
| `+41215550101;phone-context=+41795550199` | `+41215550101` |
| `sip:+41215550101&+41795550199@ims.example;user=phone` | `sip:+41215550101@ims.example;user=phone` |

Les numéros normaux et les noms (même contenant `&`) ne sont pas modifiés.
Aucun numéro n'est écrit dans les journaux, seules les erreurs d'interception le sont.

## Installation

1. Magisk avec **Zygisk** activé + **[Vector](https://github.com/JingMatrix/Vector)** (ou LSPosed).
2. `adb install VoLTECallerFix.apk`
3. Dans Vector → **Modules** → *VoLTE Caller ID Fix* : activer le module, cocher
   **`com.android.phone`** dans la portée (ligne grise exacte, pas `com.android.server.telecom`),
   puis **Appliquer**.
4. Redémarrer.

Vérification : `adb shell "su -c 'cat /data/adb/lspd/log/modules_*.log'" | grep VoLTECallerFix`
(vide = tout va bien ; « hook impossible » = méthode introuvable sur cette ROM).

## Construction

Pas besoin du SDK Android complet :

```
pip install pyaxml lxml
DX_JAR=/chemin/vers/dex2jar/lib/dx-30.0.2.jar ./build.sh
```

`build.sh` compile, lance les tests (`test/Test.java`), produit le dex, le manifeste binaire,
puis signe l'APK (signature v1, `targetSdk 28`). La clé `signing.p12` est générée au premier
build et n'est **pas** versionnée : gardez-la pour pouvoir mettre à jour le module sans le
désinstaller.

`stubs/` contient des déclarations minimales de l'API Xposed et de `android.net.Uri`, utilisées
uniquement à la compilation (elles ne sont pas incluses dans l'APK).

## Crédits

- Réalisé par **cercle10**, avec l'assistance de **Claude** (Anthropic).
- Repose sur l'API Xposed, exécutée par [Vector](https://github.com/JingMatrix/Vector) / LSPosed.

## Licence

MIT
