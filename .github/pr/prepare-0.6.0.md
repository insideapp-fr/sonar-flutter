# release: prepare version 0.6.0

Prepare the 0.6.0 release with the compatibility, documentation, and integration-test updates verified against multiple SonarQube Community Build versions.

## Changes

- `pom.xml` and `sonar-flutter-plugin/pom.xml` - declare SonarQube Plugin API 7.9.0 as the runtime compatibility floor while compiling against the current API.
- `README.md` and `CHANGELOG.md` - document the tested compatibility range and runtime requirements.
- `screenshots/main.png` - replace the outdated README dashboard screenshot with a current analysis result.
