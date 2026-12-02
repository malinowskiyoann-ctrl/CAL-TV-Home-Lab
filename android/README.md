# TV Home Lab — Android application

Current source version: 0.7.7. See the [public README](../README.md) ([French](../README.fr.md)) for features, configuration and limitations.

## Build

JDK 17, Android SDK platform 36, included Gradle wrapper.

```bash
bash ./gradlew clean assembleRelease
```

Run from this directory. On Windows use `gradlew.bat clean assembleRelease`.

Output: `app/build/outputs/apk/release/app-release.apk`. The current release configuration uses debug signing and R8 optimization. The generated Inter resource is prepared by a Gradle task.

- Application ID: `fr.geekyoann.tv`
- Minimum SDK: 28
- Compile and target SDK: 36
- Weather configuration: `gradle.properties`

## Deployment

Use the repository-root PowerShell scripts in `tools/deployment/` and `tools/rollback/`. See the [rollback plan](../shared/reports/ROLLBACK_PLAN.md) before enabling Home-button redirection. Compatibility is established only for the reference Xiaomi TV.

## Origins

Based on [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher), commit `d514608`, MIT, © 2026 Prince Jain. See [original license](LICENSE-product-noob) and [initial audit](../research/repositories/AUDIT_product-noob_android-tv-launcher.md).

The original V0.1 scope was a standalone launcher with removed network and accessibility features. That description is historical: later versions added optional accessibility, weather and other widgets. Consult the current manifest and source for actual permissions.

See [third-party notices](../THIRD_PARTY_NOTICES.md).
