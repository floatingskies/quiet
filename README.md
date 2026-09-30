# Quiet

Hey I built quiet an app that stops scam calls. The idea is very simple. If your number is not on ’s list the caller cannot reach you.

I grew tired of receiving calls from numbers I had never seen silent calls that pick up my voice and the constant worry of "who is calling me at 10 p.m. On a Tuesday." Therefore I created quiet.

**Quiet is completely free. No ads, no paywall, no tracking, none of that.** quiet is simply a call blocker that works.

## How it works

The concept is very simple: you keep a **whitelist** of people you really want to hear from. Everyone else is silently dropped. No ring, no missed call notification, nothing all. The caller is hung up on. You never even notice the call happened.

Think of quiet as a bouncer for your phone.

### The " mode" thing

If your whitelist is completely empty **every single call gets blocked.** Emergency numbers (190, 192 193 197 112 911) are still allowed if you have that setting on; otherwise nobody gets through. Quiet makes this feel a little funny. It can also be really useful on a bad day when you simply do not want to talk to anyone.

## Features

**The stuff:**

- Whitelist‑based blocking. Only the people you want get through.

- 100% Silent blocking on Android 7 and above (no ring, no missed call, no notification).

- Block hidden or private numbers.

- Block international numbers (optional but handy).

- Block entire area codes (DDDs) that are known for scams.

- Night mode. Automatically block everything during hours you set.

- Emergency number bypass. 190, 192 193 197 112 911 Always get through.

- Frequent scammer detection. If a number calls you three or more times it gets flagged.

- Blocked call log so you can see who tried.

- Export to CSV if you want to file a complaint somewhere.

**Quality of life:**

- Import your contact list with one tap.

- Search your whitelist.

- Swipe to delete entries.

- Works on phones and tablets.

- Dark theme (it looks pretty good actually).

- Material Design 3.

## Android compatibility

I tested quiet on a bunch of devices. Here is the honest breakdown:

| android version | what happens

|---|---|

| **5.0. 6.0** |. Is hacky. Quiet uses reflection to call `endCall()`. You might hear one ring before it drops. This is not ’s fault; Android simply did not have a proper API yet. |

*7.0. 9.0** | Perfect. Quiet uses `CallScreeningService` directly. Completely silent. |

| **10. 15** Perfect. Quiet uses `ROLE_CALL_SCREENING`. The approach that Truecaller and similar apps use. Your default phone app stays the same; quiet simply filters calls in the background. |

### Manufacturer weirdness

Some Android skins are annoying about background apps. If quiet stops working after a while check these:

- **Xiaomi/Redmi/Poco (MIUI):** enable "auto‑start" in settings or the battery manager will absolutely kill quiet.

- **Huawei (EMUI):** battery optimization, for quiet.

- **Oppo/Realme (ColorOS):** allow background starts.

- **Samsung (OneUI):** works surprisingly.

- **Stock Android (Pixel, Motorola, etc.):** works fine.

## Building it

If you want to compile yourself (which I honestly recommend, because it is open source and you should not trust random APKs):

1. Grab [Android Studio](https://developer.android.com/studio).

2. Open this project folder.

3. Let Gradle do its thing.

4. Hit run.

From the terminal:

```bash

./gradlew assembleDebug

```

The APK ends up at `app/build/outputs/apk/debug/app-debug.apk`.

For a release build you will need to set up signing. That is standard Android stuff.

**Requirements:**

- Android Studio ( stable).

- JDK 17.

- android SDK platform 35 (studio installs this

---

## tech stuff (for the curious)

- **language:** kotlin

- **minSdk:** 21 (android 5.0. Covers about 99% of devices out there)

- **targetSdk:** 35 (android 15)

- **database:** room (for the whitelist and blocked call log)

- **UI:** material design 3 with viewbinding

- **async:** coroutines

- **architecture:** simple. Activity + viewmodel-ish pattern + room DAOs. Nothing it is a hobby project.

---

## project structure

```

Quiet/

├── app/src/main/java/org/floatingskies/quiet/

│   ├── App.kt                          # application class, notification channels

│   ├── MainActivity.kt                 # dashboard with toggle and stats

│   ├── data/

│   │   ├── AppDatabase.kt              # room database setup

│   │   ├── WhitelistDao.kt / Entity.kt # whitelist CRUD

│   │   └── BlockedCallDao.kt / Entity.kt # blocked call log

│   ├── service/

│   │   └── CallBlockerService.kt       # the call screening logic

│   ├── receiver/

│   │   ├── CallReceiver.kt             # fallback for android 5-6

│   │   └── BootReceiver.kt             # restarts service after reboot

│   ├── ui/

│   │   ├── onboarding/                 # first-run permission setup

│   │   ├── whitelist/                  # manage trusted numbers

│   │   ├── blocked/                    # view blocked call history

│   │   ├── settings/                   # all the toggles

│   │   └── dialer/                     # proxy activity for ROLE_CALL_SCREENING

│   └── util/

│       ├── PhoneUtils.kt               # number normalization & comparison

│       ├── PermissionHelper.kt         # permission checking

│       └── PrefsManager.kt             # shared preferences wrapper

└── app/src/main/res/

├── layout/                         # XML layouts (phone + tablet)

├── values/                         # colors, strings, dimens, styles

├── values-sw600dp/                 # tablet- dimensions

└── values-night/                   # dark theme

```

---

## troubleshooting

| problem | fix |

|---|---|

| calls aren't being blocked | on android 10+ make sure you set Quiet as your "call screening app" during onboarding

| the call screening dialog won't show | tap the button on the onboarding screen that says "call filtering app" |

| blocked call still shows as missed | you are probably on android 5-6. Upgrade if you can. On 7+ this does not happen. |

App stops working after a few hours | battery optimization. Go to settings. Exempt Quiet. Also check your manufacturers background restrictions. |

| MIUI keeps killing it settings > apps > Quiet > auto-start > enable. Xiaomi is like this, with everything. |

| My bank can't call me add your banks official number to the whitelist. Check their website for the number. Do not trust numbers from random SMS. |

---

## Disclaimer

this is a tool, not a legal shield. Quiet blocks calls based on phone numbers. That is all. If you are dealing with harassment or fraud please also file proper reports with your local authorities. In Brazil that would be Anatel and the civil police.

---

## license

originally created by arikcloss, fully open source and free. No paywall, no premium tier no unlock pro features button. Quiet is an app I wanted to exist.

feel free to fork Quiet modify Quiet break Quiet fix Quiet, whatever. That is the point.

*if this app saves you from one scam call it was worth building.*
