# Contributing / Contribuer

TV Home Lab is an experimental Android TV project. Small, focused pull requests are welcome.

- Open an issue describing the problem, device model, Android version and expected behavior.
- Branch from main; explain the change and include relevant tests.
- Build with JDK 17 and Android SDK 36: from android/, run ./gradlew clean assembleRelease (gradlew.bat on Windows).
- For visual changes, record D-pad navigation and performance on real hardware when possible; distinguish measurements from assumptions.
- Never submit private TV inventories, local IP addresses, personal paths, account identifiers, credentials or unlicensed artwork.
- Preserve third-party notices and explain any new dependency.
- Keep deployment and rollback reversible. Do not claim compatibility with untested devices.

Code synchronization from the private development environment uses reviewed public-export branches. Public documentation changes should remain separate from application changes.

Les contributions en français sont les bienvenues. Indiquez le modèle de TV, la version Android, les étapes de reproduction et les tests effectués. Ne publiez aucune donnée personnelle.
