# Changelog

## develop

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- None.

#### Bug Fixes

- None.


## 0.7.0

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- New `dartanalyzer` rules for the analyzer's own warnings and hints (`dead_code`, `unused_import`, `unused_local_variable`, `deprecated_member_use` ...): 145 rules from the Dart SDK 3.13.7 diagnostics, active in the built-in profile. `dart analyze` reported these findings but SonarQube dropped them, as no rule existed.
- Four fallback rules (`fallback_lint`, `fallback_hint`, `fallback_warning`, `fallback_error`) take the issues whose diagnostic code the plugin has no rule for (compile errors, codes newer than the rule files), which SonarQube used to drop silently. The code is at the start of the message, and the codes that fell back are logged. `fallback_error` is not activated in the built-in profile (a project analyzed without its dependencies or generated files can have many compile errors): it stays available to activate in your own profile.
- The newly active rules can raise the number of issues on existing projects, and so affect their quality gates.
- Update dependencies: snakeyaml 2.7, jsoup 1.24.1, commons-lang3 3.22.0 and sonar-plugin-api 13.11.0.4459 (build version only: the minimum supported SonarQube plugin API version stays 7.9.0).

#### Bug Fixes

- Machine report parser: read the file path and the message with the Dart SDK's escaping (a backslash makes the next character literal), so Windows paths, escaped pipes and multi-line messages (a line feed or carriage return is written as `\n` or `\r`) are read correctly and their issues are recorded.
- 14 lints added to `rules.json` earlier (`use_null_aware_elements`, `unnecessary_underscores`, `omit_obvious_property_types` ...) were not in the `analysis_options.yaml` handed to the analyzer, so they never ran. They are now listed.
- Lint list refreshed for Dart SDK 3.13.7: 15 lints were missing (`async_return_with_no_await`, `use_primary_constructors`, `no_raw_types` ...). `no_runtimetype_tostring`, `prefer_iterable_wheretype` and `prefer_for_elements_to_map_fromiterable` are added in lower case: the analyzer reports the code in lower case and the sensor looks the rule up that way, so the rules with an upper case letter in their key never matched.


## 0.6.2

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- None.

#### Bug Fixes

- Fix the Dart sensor slowness and `OutOfMemoryError` present since 0.6.0: prediction caches are released after each file and the grammar needs less lookahead ([#283](https://github.com/insideapp-fr/sonar-flutter/issues/283), [#284](https://github.com/insideapp-fr/sonar-flutter/pull/284)).
- Update Guava to 33.8.0.


## 0.6.1

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- None.

#### Bug Fixes

- Avoid SonarQube internal APIs when reporting Dart analyzer issue locations, restoring compatibility with SonarQube 26.x.
- Keep legacy Dart lints in generated analyzer options for SDKs that still support them.
- Generate analyzer options without diagnostic messages that Dart rejects as unknown lints, while ignoring SDK-specific lint compatibility warnings.
- Update Maven dependencies, including Jackson, Commons IO, and jproc.


## 0.6.0

#### Breaking

- Requires Java 17+.

#### Experimental

- None.

#### Enhancements

- Dart 3 grammar support (records, patterns, sealed/base/interface/final class modifiers, ...).
- New `Dart Security` rule repository: hardcoded credentials and encryption keys, cleartext HTTP, weak hash, insecure random, bad certificate trust, insecure storage, WebView JavaScript, sensitive data in logs, SQL injection and command injection.
- Cognitive complexity metric, plus classes / functions / statements size metrics.
- Migration to SonarQube Plugin API 13.4 (Java 17+).
- Declares SonarQube Plugin API 7.9.0 as the minimum runtime API; compatibility was verified with Community Build 25.10 through 26.12.
- New `Riverpod Lint` rule repository: [riverpod_lint](https://pub.dev/packages/riverpod_lint) 3.x diagnostics reported by `dart analyze` / `flutter analyze` are recorded (they were dropped before).

#### Bug Fixes

- README: `sonar.dart.analyzer.options.override` must be set to `false` (not `true`) to keep the project's `analysis_options.yaml`.
- Updated vulnerable Maven dependencies and enabled Maven Dependabot monitoring.


## 0.5.2

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Analyzer rules update: there are now 279 rules available

#### Bug Fixes

- [#187](https://github.com/insideapp-fr/sonar-flutter/issues/187) pubspec.yaml parser fails when no dependencies are declared
- [#223](https://github.com/insideapp-fr/sonar-flutter/issues/223) some dartanalyzer rules disappeared

## 0.5.1

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Analyzer rules update (2 added)

#### Bug Fixes

- [#177](https://github.com/insideapp-fr/sonar-flutter/issues/177) analyzer execution fails when errors detected.
- [#212](https://github.com/insideapp-fr/sonar-flutter/issues/212) source file not indexed with SonarQube 10.4+
- [PR #201](https://github.com/insideapp-fr/sonar-flutter/pull/201) bump snakeyaml and jackson-databind to latest versions
- Updated Apache Ivy to 2.5.2

## 0.5.0

#### Breaking

- SonarQube API update to 7.9 for latest LTS support (9.9)
- Removed `dartanalyzer` implementation that scans each file individual, this may affect projects running on a (pretty) old Dart SDK.
  The replacement runs legacy `dartanalyzer .` instead which is much faster.
- Renamed `sonar.flutter.analyzer.mode` to `sonar.dart.analyzer.mode` and reworked implementation.
  - Available options `DETECT|DART|FLUTTER|MANUAL|DARTANALYZER`
  - Defaults to automatic detection by parsing the `pubspec.yaml`.
  - Uses `flutter analyze` when `environment.flutter` is configured in `pubspec.yaml`.
  - Uses `dart analyze` when `environment.flutter` is NOT configured in `pubspec.yaml`.
  - Allows to be configured for legacy `dartanalyzer` if required (`DARTANALYZER`)
  - Allows to be configured for pre-existing analysis reports (`MANUAL`)
- Renamed `sonar.dart.analysis.useExistingOptions` to `sonar.dart.analyzer.options.override`, now defaults to `true`
- Renamed `sonar.dart.analysis.reportPath` to `sonar.dart.analyzer.report.path` - this is only evaluated when `sonar.dart.analyzer.mode`is set to `MANUAL`
- Added `sonar.dart.analyzer.report.mode` option
  - Available options `DETECT|MACHINE|LEGACY`
  - Defaults to automatic detection by parsing the Dart SDK version and defaults to `--format=machine` for Dart when SDK >= 2.12
  - Can be set to legacy mode when using pre-existing analysis report or an older Dart SDK

#### Experimental

- None.

#### Enhancements

- Add a `pubspec.yaml` sensor which adds the file to SonarQube and allow showing lints for this file
- Add support for multi-module projects (`sonar.modules=mylib,mylib_generator,example`) 
- Added missing dart keywords and corrected some
  - `try`
  - `hide`
  - `show`
  - `late`
  - `of`
  - `continue`
  - `covariant`
  - `out`
  - `do`
  - `dynamic`
  - `native`
- Rules update
- Better rules description

#### Bug Fixes

- [#160](https://github.com/insideapp-fr/sonar-flutter/issues/160) dart analysis with an exception of NumberFormatException


## 0.4.0

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- (#65) Support SonarQube 9 - (thanks to @kuhnroyal)
- (#32) make perfer final issue type to CODE_SMELL - (thanks to @magaofei)
- (#70) Automate changelog and releases - (thanks to @kuhnroyal)
- (#66) CI improvements - (thanks to @kuhnroyal)
- (#56) Update README.md - (thanks to @thiagoloureiro)

#### Bug Fixes

- None.

## 0.3.2

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Allow re-using an existing dartanalyzer report with `sonar.dart.analysis.reportPath` (thanks to [Peter Leibiger](https://github.com/kuhnroyal))
- Add missing dart keywords `extension`, `on`, `mixin` (thanks to [Peter Leibiger](https://github.com/kuhnroyal))
- Add pedantic 1.9.0 profile (thanks to [Daniel Morawetz](https://github.com/dmorawetz))
- Faster analysis with 'flutter analyze' and support for different analysis modes with `sonar.flutter.analyzer.mode` (thanks to [Marc Reichelt](https://github.com/mreichelt))

#### Bug Fixes

- Ensure analyzer encoding is UTF-8 (thanks to [Daniel Morawetz](https://github.com/dmorawetz))


## 0.3.1

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Better handling of missing test report file.
- Faster analysis on large projects (increased analyser page size to 50).

#### Bug Fixes

- Test report parsing fix for Windows (thanks to [victorgilc](https://github.com/victorgilc)).
- Removed duplicated issues on the same file.

## 0.3.0

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Add Flutter 1.20.0 test report compatibility (thanks to [Peter Leibiger](https://github.com/kuhnroyal)), fixes [#19](https://github.com/insideapp-fr/sonar-flutter/issues/19)
- Improve test report parsing (thanks to [Peter Leibiger](https://github.com/kuhnroyal)), fixes [#13](https://github.com/insideapp-fr/sonar-flutter/issues/13)
- Ability to use existing analysis options (configurable behavior) (thanks to [Stephane Janicaud](https://github.com/stephanecodes])), fixes [#23](https://github.com/insideapp-fr/sonar-flutter/issues/23), [#18](https://github.com/insideapp-fr/sonar-flutter/issues/18)
- Paginated analysis with dartanalyzer (thanks to [victorgilc](https://github.com/victorgilc))

#### Bug Fixes

- Report the correct test case count (thanks to [Peter Leibiger](https://github.com/kuhnroyal))
- Better test report parsing (thanks to [victorgilc](https://github.com/victorgilc))
- Restore Java 8 compatibility required by the sonar-scanner (thanks to [Peter Leibiger](https://github.com/kuhnroyal))
- Restore the original analysis options file when analysis crashes (thanks to [amond](https://github.com/amondnet))
- Windows support (thanks to [victorgilc](https://github.com/victorgilc)), fixes [#12](https://github.com/insideapp-fr/sonar-flutter/issues/12), [#24](https://github.com/insideapp-fr/sonar-flutter/issues/24)
- Running sonar-scanner does not result no 0 exit code anymore when issues are found by dartanalyzer (thanks to [amond](https://github.com/amondnet)), fixes [#11](https://github.com/insideapp-fr/sonar-flutter/issues/11)

## 0.2.1

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Added diagnostic rules (thanks to [etiennecadicidean](https://github.com/etiennecadicidean))

#### Bug Fixes

- None

## 0.2.0

#### Breaking

- None.

#### Experimental

- None.

#### Enhancements

- Syntax coloration
- Cyclomatic complexity computation
- More accurate code line count 

#### Bug Fixes

- None

## 0.1.0

#### Breaking

- Initial release.

#### Experimental

- None.

#### Enhancements

- None.

#### Bug Fixes

- None.
