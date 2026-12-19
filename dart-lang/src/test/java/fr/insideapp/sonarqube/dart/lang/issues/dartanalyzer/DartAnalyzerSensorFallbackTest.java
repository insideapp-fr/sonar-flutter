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

import org.junit.Before;
import org.junit.Test;
import org.sonar.api.batch.fs.internal.DefaultInputFile;
import org.sonar.api.batch.fs.internal.TestInputFileBuilder;
import org.sonar.api.batch.sensor.internal.SensorContextTester;
import org.sonar.api.batch.sensor.issue.Issue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DartAnalyzerSensorFallbackTest {

    private SensorContextTester context;
    private String path;

    @Before
    public void prepare() throws IOException {
        final String contents = "import 'dart:core';\n\nmain() {\n  print('test');\n}";
        final Path baseDir = Files.createTempDirectory("dartsensor");
        final Path source = baseDir.resolve("main.dart");
        Files.writeString(source, contents, StandardCharsets.UTF_8);
        context = SensorContextTester.create(baseDir);
        DefaultInputFile file = TestInputFileBuilder.create("test", baseDir.toFile(), source.toFile())
                .setContents(contents)
                .setCharset(StandardCharsets.UTF_8)
                .build();
        context.fileSystem().add(file);
        path = file.absolutePath();
    }

    private Issue recordOne(DartAnalyzerReportIssue issue) {
        new DartAnalyzerSensor().recordIssues(context, List.of(issue));
        assertThat(context.allIssues()).hasSize(1);
        return context.allIssues().iterator().next();
    }

    @Test
    public void aCodeWithARuleIsRecordedOnItsRule() {
        Issue issue = recordOne(new DartAnalyzerReportIssue("avoid_print", "Don't invoke 'print'.", path, 4, 3, 5, "LINT"));

        assertThat(issue.ruleKey().toString()).isEqualTo("dartanalyzer:avoid_print");
        assertThat(issue.primaryLocation().message()).isEqualTo("Don't invoke 'print'.");
    }

    @Test
    public void aWarningOfTheAnalyzerIsRecordedOnItsRule() {
        Issue issue = recordOne(new DartAnalyzerReportIssue("dead_code", "Dead code.", path, 4, 3, 5, "STATIC_WARNING"));

        assertThat(issue.ruleKey().toString()).isEqualTo("dartanalyzer:dead_code");
    }

    @Test
    public void aCompileErrorIsRecordedOnTheErrorFallbackRule() {
        Issue issue = recordOne(new DartAnalyzerReportIssue("undefined_identifier", "Undefined name 'x'.", path, 4, 3, 5, "COMPILE_TIME_ERROR"));

        assertThat(issue.ruleKey().toString()).isEqualTo("dartanalyzer:fallback_error");
        assertThat(issue.primaryLocation().message()).isEqualTo("undefined_identifier: Undefined name 'x'.");
    }

    @Test
    public void anUnknownCodeFallsBackAccordingToItsCategory() {
        Issue lint = recordOne(new DartAnalyzerReportIssue("some_future_lint", "A lint.", path, 4, 3, 5, "LINT"));
        assertThat(lint.ruleKey().toString()).isEqualTo("dartanalyzer:fallback_lint");
    }

    @Test
    public void anUnknownCodeFromTheLegacyOutputFallsBackAccordingToItsSeverityWord() {
        Issue hint = recordOne(new DartAnalyzerReportIssue("some_future_hint", "A hint.", path, 4, "hint"));
        assertThat(hint.ruleKey().toString()).isEqualTo("dartanalyzer:fallback_hint");
    }

    @Test
    public void aCodeWithoutCategoryFallsBackToTheWarningRule() {
        Issue issue = recordOne(new DartAnalyzerReportIssue("some_future_code", "Something.", path, 4));

        assertThat(issue.ruleKey().toString()).isEqualTo("dartanalyzer:fallback_warning");
    }

    @Test
    public void aDeactivatedRuleDoesNotFallBack() {
        // The rule exists, only the built-in profile has it off: deactivating a rule means its findings are not wanted.
        Issue issue = recordOne(new DartAnalyzerReportIssue("always_require_non_null_named_parameters", "Msg.", path, 4, 3, 5, "LINT"));

        assertThat(issue.ruleKey().toString()).isEqualTo("dartanalyzer:always_require_non_null_named_parameters");
    }

    @Test
    public void hasRuleCoversTheRiverpodRulesAndTheAnalyzerRules() {
        assertThat(DartAnalyzerSensor.hasRule("PROVIDER_DEPENDENCIES")).isTrue();
        assertThat(DartAnalyzerSensor.hasRule("DEAD_CODE")).isTrue();
        assertThat(DartAnalyzerSensor.hasRule("some_future_code")).isFalse();
    }
}
