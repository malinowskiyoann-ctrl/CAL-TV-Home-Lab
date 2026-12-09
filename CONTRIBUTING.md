# Contributing / Contribuer

TV Home Lab is an experimental Android TV project. Small, focused pull requests are welcome.

- Open an issue describing the problem, device model, Android version and expected behavior.
- Branch from main; explain the change and include relevant tests.
- Build with JDK 17 and Android SDK 36: from android/, run bash ./gradlew clean assembleRelease (gradlew.bat on Windows).
- For visual changes, record D-pad navigation and performance on real hardware when possible; distinguish measurements from assumptions.
- Never submit private TV inventories, local IP addresses, personal paths, account identifiers, credentials or unlicensed artwork.
- Preserve third-party notices and explain any new dependency.
- Keep deployment and rollback reversible. Do not claim compatibility with untested devices.

Code synchronization from the private development environment uses reviewed public-export branches. Public documentation changes should remain separate from application changes.

Les contributions en français sont les bienvenues. Indiquez le modèle de TV, la version Android, les étapes de reproduction et les tests effectués. Ne publiez aucune donnée personnelle.

## Source ownership and synchronization

The public repository is a reviewed projection of the development source. Application code, build configuration, deployment tools and technical reports are synchronized from development; changes to these files must be reconciled with the development source before the next export. Public-facing documentation (including android/README.md), screenshots, license notices and .github/ are maintained separately. Keep changes to each ownership domain in separate pull requests. A synchronization must preserve public-owned files and should stop if unexpected changes to development-owned files would be overwritten.

The export pipeline is maintained separately from this public repository. Its local validation results do not replace public CI or review of the exported diff.
