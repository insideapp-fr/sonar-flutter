# release: publish version 0.6.1

Publish 0.6.1 with the fixes that landed on `master` after the 0.6.0 tag, including Dart analyzer compatibility and SonarQube 26.x issue-location handling.

## Changes

- `pom.xml`, `dart-lang/pom.xml`, and `sonar-flutter-plugin/pom.xml` - set the release version to 0.6.1.
- `CHANGELOG.md` - document the fixes included in 0.6.1.
- `.github/workflows/release.yml` - pass the matching changelog section to the GitHub release instead of referencing an undefined step output.
