# Scooter Companion v2

> Your scooter's memory: what it cost, what was fixed, what is due next, and when the insurance runs out.

**Quick start:** 1. clone this repo · 2. create the debug key and run `./gradlew assembleDebug` · 3. install the APK: it opens in French, set up for Morocco.

![Garage with the monthly target, the service logbook, and the insurance tab, in French](./docs/preview.png)
_Real screens, filled with a sample save file._

## What it is

An Android app for people who ride a scooter every day and want to know what it really costs them. You log fuel,
repairs, insurance and everything else; it keeps the history, reminds you about maintenance and papers, and shows
whether this month stays under your own target.

It was made for Morocco first: dirhams, the Moroccan licence and points rules, local insurers, and a maintenance
guide for the Kymco Agility 50 taken from its manual and Moroccan service passport. 29 other scooters from Kymco,
SYM, Honda, Yamaha and Zontes are built in. French, English and Arabic.

The odd thing about it: it was built in **Google AI Studio**, by prompting, and it still is. There is no account
and no server. Your data stays on the phone; the app goes online only for fuel prices, exchange rates and update checks.

## Install & run

You need JDK 17 or newer and the Android SDK with platform 37 (`ANDROID_HOME` set).

```bash
git clone https://github.com/achma-learning/scooter-companion-v2.git
cd scooter-companion-v2

# once: the debug key is not in the repo
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"

./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

No API key is needed. To run the tests:

```bash
./gradlew testDebugUnitTest
```

## Practise for the permis A

**Entretien → Assurance → Examen du permis A.** 115 questions in French or Arabic, by topic or as a 46-question mock exam
like NARSA's. Every answer is explained and names its article of law. They are original questions, not the official exam
bank, so use your driving school and [Perminou](https://perminou.narsa.gov.ma/) as well.

## Usage

A stop at the petrol station, start to finish:

1. On the Garage screen, tap **Plein**.
2. Enter the odometer and tap what you paid, for example **30**. The app works out the litres from the price per litre.
3. Switch on **full tank** only if you filled it up. Two full tanks give you your L/100 km.
4. Save. The monthly target on the Garage screen moves.

After an oil change, open **Entretien**, tap **Fait** on the job, and add the parts, labour and garage. It goes into
the logbook and the next reminder starts from there.

### Coming from Scooter Companion v1?

1. In v1: **Plus → Réglages et sauvegarde → Exporter**.
2. In v2: **J'ai un fichier de sauvegarde** on the Garage screen, or **Restaurer JSON** in the settings.
3. Check the summary, then **Importer**.

Fuel, services, insurance, expenses, documents, your photo and your own service intervals come with you. Importing
replaces what is already in v2. Save files from the older Agility Companion work too.

## What's new

**Unreleased** — import your v1 save file, a service logbook with costs, documents with expiry reminders, and a
monthly target, and practice for the permis A theory test. [Full changelog →](./CHANGELOG.md)

## Why I built this

It started as a companion for one scooter, a Kymco Agility 50 in Marrakech, and grew into Scooter Companion v1. v2
exists for two reasons: updates go out easily through the Play Store, and Google AI Studio is free to build with. My
data was still in v1, so v2 learned to read it, and took over the parts of v1 that were worth keeping.

## See also

- [`CONTEXT.md`](./CONTEXT.md) — for AI assistants joining the project
- [`CHANGELOG.md`](./CHANGELOG.md) — what shipped when
- [`TRAJECTORY.md`](./TRAJECTORY.md) — the final goal and the to-do list
- [`TROUBLESHOOTING.md`](./TROUBLESHOOTING.md) — errors already solved
- [Scooter Companion v1](https://github.com/achma-learning/Scooter-companion) — the first version, now paused
