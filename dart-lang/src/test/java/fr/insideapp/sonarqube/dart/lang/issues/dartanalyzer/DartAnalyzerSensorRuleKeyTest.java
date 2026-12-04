/*
 * SonarQube Flutter Plugin - Enables analysis of Dart and Flutter projects into SonarQube.
 * Copyright © 2020 inside|app (contact@insideapp.fr)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package fr.insideapp.sonarqube.dart.lang.issues.dartanalyzer;

import org.junit.Test;
import org.sonar.api.rule.RuleKey;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DartAnalyzerSensorRuleKeyTest {

    @Test
    public void builtInLintsGoToDartAnalyzerRepository() {
        assertThat(DartAnalyzerSensor.ruleKeyFor("ALWAYS_DECLARE_RETURN_TYPES"))
                .isEqualTo(RuleKey.of("dartanalyzer", "always_declare_return_types"));
    }

    @Test
    public void riverpodLintDiagnosticsGoToRiverpodRepository() {
        // Real `dart analyze --format=machine` output with riverpod_lint 3.2.0 enabled
        String output = "WARNING|STATIC_WARNING|PROVIDER_DEPENDENCIES|/app/lib/user.dart|14|1|9|Missing dependencies: scoped\n"
                + "INFO|STATIC_WARNING|AVOID_PUBLIC_NOTIFIER_PROPERTIES|/app/lib/counter.dart|6|3|20|Notifiers should not have public properties/getters.\n";
        List<DartAnalyzerReportIssue> issues = new DartAnalyzerMachineReportParser().parse(output);

        assertThat(issues).extracting(issue -> DartAnalyzerSensor.ruleKeyFor(issue.getRuleId()))
                .containsExactly(
                        RuleKey.of("riverpod_lint", "provider_dependencies"),
                        RuleKey.of("riverpod_lint", "avoid_public_notifier_properties"));
    }

    @Test
    public void riverpodLintDiagnosticsFromFlutterAnalyze() {
        // Real `flutter analyze` output with riverpod_lint 3.2.0 enabled
        String output = "warning • Missing dependencies: scoped • lib/user.dart:14:1 • provider_dependencies\n";
        List<DartAnalyzerReportIssue> issues = new FlutterAnalyzerReportParser().parse(output);

        assertThat(issues).extracting(issue -> DartAnalyzerSensor.ruleKeyFor(issue.getRuleId()))
                .containsExactly(RuleKey.of("riverpod_lint", "provider_dependencies"));
    }
}
