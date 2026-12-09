package com.glucoseforwatch.mobile.ui.compose

// English translation of the four reading pages (French original in CguScreen, PrivacyPolicyScreen,
// MedicalWarningScreen and NoticeScreen). To be reviewed by the lawyer before release.

internal val CGU_SECTIONS_EN =
    listOf(
        LegalSection(
            heading = "1. Publisher",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The Glucose For Watch app (the “App”) is published by ToXY, " +
                        "a private individual (the “Publisher”). Contact: [adresse e-mail de contact].",
                ),
            ),
        ),
        LegalSection(
            heading = "2. Purpose",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The App, made of an Android phone app and a Wear OS watch app, copies to your watch the " +
                        "glucose readings of your Dexcom sensor, received by the phone over Bluetooth or, if you turn " +
                        "it on, through the Dexcom Share service. It is provided free of charge. These terms of use " +
                        "(the “Terms”) set the rules for using it.",
                ),
            ),
        ),
        LegalSection(
            heading = "3. Acceptance",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "You accept the Terms by ticking the box shown at first launch. This acceptance is required to " +
                        "use the App. If you do not accept the Terms, do not use the App and uninstall it.",
                ),
            ),
        ),
        LegalSection(
            heading = "4. What the App is not",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "**The App is not a medical device.** It has no CE marking and has not been authorised or " +
                        "assessed by any health authority. It is not intended to diagnose, monitor, prevent or treat " +
                        "any disease.",
                ),
                LegalBlock.Paragraph(
                    "The values it shows are a mere copy, for information only. They may be delayed, missing, old " +
                        "or wrong. They must never be the only basis for a treatment decision (insulin dose, taking " +
                        "sugar…). The App gives no hypoglycaemia or hyperglycaemia alert. Read the medical warning, " +
                        "which is part of the Terms.",
                ),
            ),
        ),
        LegalSection(
            heading = "5. Licence to use",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The Publisher grants you a personal, free, non-exclusive, non-transferable and revocable " +
                        "permission to install and use the official versions of the App released by the Publisher, " +
                        "for your private and non-commercial use, on devices that you own or control.",
                ),
                LegalBlock.Paragraph("Unless the Publisher agrees in writing, you may not:"),
                LegalBlock.Bullets(
                    listOf(
                        "copy, redistribute, sell, rent or make the App available;",
                        "modify it, repackage it or publish a derived version;",
                        "publish it on an app store or a download site;",
                        "use it commercially or professionally, in particular in a care setting;",
                        "bypass its protections or use it in a way that breaks the law.",
                    ),
                ),
                LegalBlock.Paragraph(
                    "The App, its code, texts, images and name remain the property of the Publisher. Any access to " +
                        "its source code gives you no additional right.",
                ),
            ),
        ),
        LegalSection(
            heading = "6. Watch setup",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Installing the app on the watch requires you to turn on the watch’s developer options and " +
                        "wireless debugging. These settings, provided by Google for developers, lower the watch’s " +
                        "security: someone on the same Wi-Fi network could try to connect to it.",
                ),
                LegalBlock.Paragraph(
                    "You turn them on at your own risk. Set up the watch only on a trusted Wi-Fi network (never on " +
                        "public Wi-Fi) and turn wireless debugging off once the setup is done.",
                ),
            ),
        ),
        LegalSection(
            heading = "7. Third-party services and trademarks",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The App is an independent project. It is not developed, approved or endorsed by Dexcom, Inc. or " +
                        "Google LLC. Dexcom, Dexcom G7 and Dexcom Share are trademarks of Dexcom, Inc.; Android, " +
                        "Wear OS and Pixel are trademarks of Google LLC. These names are used only to say which " +
                        "products the App works with.",
                ),
                LegalBlock.Paragraph(
                    "The App relies on behaviours of Dexcom products that are not publicly documented. An update " +
                        "from Dexcom, Google or Android may stop it from working, at any time and without notice. Your " +
                        "use of Dexcom services, including Dexcom Share, remains subject to Dexcom’s terms, which you " +
                        "must follow.",
                ),
            ),
        ),
        LegalSection(
            heading = "8. Your commitments",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Keep the official Dexcom app installed with its alerts on, and rely on it for every decision.",
                        "Check the time of the last reading before trusting a value.",
                        "Protect your phone and your watch with a screen lock.",
                        "Do not use the App if a healthcare professional advises against it.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "9. Minors",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "A minor may use the App only with the consent and under the supervision of a person with " +
                        "parental authority, who accepts the Terms on their behalf and makes sure the medical warning " +
                        "is followed.",
                ),
            ),
        ),
        LegalSection(
            heading = "10. No warranty",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The App is provided free of charge, “as is” and “as available”. To the extent permitted by law, " +
                        "the Publisher does not guarantee that it is accurate, complete, always available, error-free " +
                        "or compatible with your devices, nor that it will keep being maintained. An update may " +
                        "require uninstalling the App, which erases its local data.",
                ),
            ),
        ),
        LegalSection(
            heading = "11. Liability",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "You alone decide what you do for your health. To the extent permitted by law, the Publisher is " +
                        "not liable for:",
                ),
                LegalBlock.Bullets(
                    listOf(
                        "decisions taken, or not taken, based on the information shown;",
                        "a delayed, missing, old or wrong value, or an interruption of the service;",
                        "a malfunction, data loss or security issue of your devices, in particular one linked to the " +
                            "developer settings;",
                        "third-party products and services (Dexcom, Google, device makers, watch face publishers);",
                        "use contrary to the Terms or to the medical warning.",
                    ),
                ),
                LegalBlock.Paragraph(
                    "Nothing in the Terms excludes or limits a liability that the law forbids excluding or limiting, " +
                        "in particular in case of gross negligence or wilful misconduct, nor the rights you hold under " +
                        "mandatory consumer protection rules.",
                ),
            ),
        ),
        LegalSection(
            heading = "12. Duration, termination and changes",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "You can stop using the App at any time by uninstalling it from the phone and the watch. The " +
                        "Publisher may stop releasing or maintaining the App at any time. Your permission to use it " +
                        "ends automatically if you do not comply with the Terms.",
                ),
                LegalBlock.Paragraph(
                    "The Publisher may change the Terms. The new version is published in the App with its date. If " +
                        "you keep using the App after it is published, you accept it; otherwise, uninstall the App.",
                ),
            ),
        ),
        LegalSection(
            heading = "13. Governing law and disputes",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The Terms are governed by French law. If you live in another European Union country, you keep " +
                        "the protection of the mandatory rules of your country. In case of disagreement, first write " +
                        "to the Publisher to seek an amicable solution. Failing that, the dispute will be brought " +
                        "before the competent courts under the ordinary rules.",
                ),
                LegalBlock.Paragraph(
                    "If a clause of the Terms is held invalid, the other clauses remain in force.",
                ),
            ),
        ),
        LegalSection(
            heading = "14. Contact",
            blocks = listOf(
                LegalBlock.Paragraph("For any question: ToXY, [adresse e-mail de contact]."),
            ),
        ),
    )

internal val PRIVACY_SECTIONS_EN =
    listOf(
        LegalSection(
            heading = "In short",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "Your data stays on your phone and your watch.",
                        "The Publisher runs no server and receives, sees and keeps none of your data.",
                        "No advertising, no audience measurement, no tracking, no resale.",
                        "Only exception, at your request: Dexcom Share, which connects to Dexcom’s servers.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "1. Who is responsible",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "The Glucose For Watch app (the “App”) is published by ToXY (the “Publisher”), " +
                        "contact: [adresse e-mail de contact]. The processing described here is carried out by the " +
                        "App, on your own devices; the Publisher has no access to it.",
                ),
            ),
        ),
        LegalSection(
            heading = "2. Data used",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Glucose readings** (value, trend, time): received from your Dexcom sensor over Bluetooth " +
                            "or through Dexcom Share. This is health data.",
                        "**Sensor**: its Bluetooth name and number, to recognise it.",
                        "**Watch**: its model, name, battery, connection state and the chosen watch.",
                        "**Dexcom Share sign-in details**, only if you turn it on: encrypted on the phone.",
                        "**Sync state**: sending times, acknowledgements, errors.",
                        "**Watch setup**: the watch’s address on the local Wi-Fi and the pairing code, used only to " +
                            "install the app on the watch.",
                        "**Settings**: glucose unit, automatic sending, acceptance of the terms.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "3. Why",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "This data is used only to run the service you ask for: showing your sensor’s readings on your " +
                        "watch. It is used for no other purpose (no profiling, no statistics, no advertising). Health " +
                        "data is used only because you choose to install and use the App for this; you can stop at " +
                        "any time by uninstalling it.",
                ),
            ),
        ),
        LegalSection(
            heading = "4. Where it goes",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**To your watch**, through the Wear OS link of Google Play services. If the watch is out of " +
                            "Bluetooth range, Google may route these exchanges through its servers, under Google’s rules.",
                        "**To Dexcom**, only if you turn on Dexcom Share: your sign-in details are sent to the servers " +
                            "of Dexcom (Dexcom, Inc., a US company) to fetch your readings, under Dexcom’s privacy policy.",
                        "**To a watch face from another publisher**, only if you show the Glucose For Watch " +
                            "complication on it: that watch face then receives the value shown.",
                    ),
                ),
                LegalBlock.Paragraph("No data is sent to the Publisher or to any other recipient."),
            ),
        ),
        LegalSection(
            heading = "5. Permissions requested",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Nearby devices (Bluetooth)**: find your sensor and receive its readings. It is not used to " +
                            "locate you.",
                        "**Local network**: find the watch on Wi-Fi during its setup.",
                        "**Internet**: Dexcom Share, if you turn it on.",
                        "**Notifications**: show that sending is running and report a connection problem.",
                        "**Running in the background and at start-up**: keep sending to the watch when the screen is " +
                            "off and after the phone restarts.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "6. Retention",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Data stays on your devices as long as the App is installed; the latest reading is replaced by " +
                        "the next one. Dexcom Share sign-in details are erased when you sign out. Uninstalling the App " +
                        "from the phone and the watch erases all its data. Android automatic backup is turned off: the " +
                        "data is not copied to your Google account.",
                ),
            ),
        ),
        LegalSection(
            heading = "7. Security",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Dexcom Share sign-in details are encrypted with the Android keystore. The App’s technical logs " +
                        "contain no glucose value. Security also depends on you: lock your phone and your watch, and " +
                        "turn off the watch’s wireless debugging once its setup is done.",
                ),
            ),
        ),
        LegalSection(
            heading = "8. Your rights",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "You have the rights given by the General Data Protection Regulation (GDPR) and the French Data " +
                        "Protection Act: access, rectification, erasure, restriction, objection and portability. As " +
                        "your data stays on your devices, you control it directly: you can erase it at any time by " +
                        "uninstalling the App. For data held by Dexcom, contact Dexcom.",
                ),
                LegalBlock.Paragraph(
                    "For any question, write to the Publisher: [adresse e-mail de contact]. You can also lodge a " +
                        "complaint with the CNIL (www.cnil.fr).",
                ),
            ),
        ),
        LegalSection(
            heading = "9. Minors",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "A minor may use the App only with the consent and under the supervision of a person with " +
                        "parental authority.",
                ),
            ),
        ),
        LegalSection(
            heading = "10. Changes",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "This policy may change, in particular if the App changes. The new version is published in the " +
                        "App with its date.",
                ),
            ),
        ),
    )

internal val MEDICAL_WARNING_SECTIONS_EN =
    listOf(
        LegalSection(
            blocks = listOf(
                LegalBlock.Paragraph("**Glucose For Watch is not a medical device.**"),
                LegalBlock.Paragraph(
                    "It has no CE marking and has not been authorised or assessed by any health authority. It is not " +
                        "intended to diagnose, monitor, prevent or treat any disease. It copies the readings of your " +
                        "Dexcom sensor to your watch, for information only.",
                ),
            ),
        ),
        LegalSection(
            heading = "Never decide on a treatment with the app",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "An insulin dose, taking sugar or any other care action must never rely on a value shown by " +
                        "Glucose For Watch. Before any decision:",
                ),
                LegalBlock.Bullets(
                    listOf(
                        "check the value in the official Dexcom app or on its receiver;",
                        "follow your care team’s instructions;",
                        "if the value does not match how you feel, or if in doubt, do a finger-stick blood glucose test.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "No alerts",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Glucose For Watch does not warn you of hypoglycaemia or hyperglycaemia. Its messages about the " +
                        "connection state do not replace Dexcom’s signal loss alerts. **Keep the Dexcom app alerts on** " +
                        "and never replace them with the watch.",
                ),
            ),
        ),
        LegalSection(
            heading = "Limits of the app",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "A value may arrive late, be missing or be wrong: sensor out of range, Bluetooth off, watch " +
                            "disconnected, phone putting the app to sleep, Dexcom, Google or Android update, app error.",
                        "An old value is not a current value: always look at the time of the last reading.",
                        "“HI” means above 400 mg/dL (22.2 mmol/L) and “LOW” below 40 mg/dL (2.2 mmol/L): the exact " +
                            "value is not known.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "In an emergency",
            blocks = listOf(
                LegalBlock.Paragraph(
                    "If you feel unwell or have unusual symptoms, follow your care plan and call the emergency " +
                        "services (15 or 112 in France) without waiting for the watch.",
                ),
            ),
        ),
        LegalSection(
            blocks = listOf(
                LegalBlock.Paragraph(
                    "Glucose For Watch is an independent project, not linked to Dexcom, Inc. or Google LLC. You use it " +
                        "at your own risk, under the conditions set by the terms of use.",
                ),
            ),
        ),
    )

internal val NOTICE_SECTIONS_EN =
    listOf(
        LegalSection(
            heading = "Before you start",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "An Android phone and a Wear OS watch already linked to this phone.",
                        "A Dexcom sensor in use, used by the Dexcom app on this phone.",
                        "For the setup: watch and phone on the same Wi-Fi.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "First setup",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Choose my watch**: tap the watch that will receive the glucose.",
                        "**Set up the watch**: on the watch, turn on developer options (Build number, 7 times), then " +
                            "ADB debugging and Wireless debugging, then “Pair new device”.",
                        "**Read the code**: the app finds the watch on Wi-Fi; copy the 6 digits shown on the watch, " +
                            "then tap Set up.",
                        "**Bluetooth**: allow the search, the app finds the sensor in use.",
                        "**Dexcom Share**: optional, a second source when the sensor is out of range.",
                        "**After the setup**: turn off Wireless debugging on the watch. Turn it back on only to set up " +
                            "the watch again, always on a trusted Wi-Fi.",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "Every day",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "The home screen shows the state of the watch (with its battery) and of the sensor.",
                        "Green: all good. Red: needs attention soon.",
                        "Add the Glucose For Watch tile or complication from the watch face.",
                        "Keep automatic sending on and the battery unrestricted (menu ☰, Background).",
                    ),
                ),
            ),
        ),
        LegalSection(
            heading = "If something goes wrong",
            blocks = listOf(
                LegalBlock.Bullets(
                    listOf(
                        "**Sensor out of range**: move the phone closer to the sensor.",
                        "**Bluetooth off**: tap “Turn on Bluetooth” on the home screen.",
                        "**Watch not connected**: check that it is on, near the phone, with Bluetooth on.",
                        "**Complication does nothing when tapped** (after reinstalling): on the watch face, remove " +
                            "it and add it again.",
                        "**Value not updating**: look at the time of the last reading and check in the Dexcom app.",
                        "**Before any care decision**: always check in the Dexcom app (see the medical warning).",
                    ),
                ),
            ),
        ),
    )
