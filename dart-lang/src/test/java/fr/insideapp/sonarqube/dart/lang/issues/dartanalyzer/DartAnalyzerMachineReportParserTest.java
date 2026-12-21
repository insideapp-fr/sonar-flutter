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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DartAnalyzerMachineReportParserTest {

    private static final String FILE_PATH = "/some/path/lib/main.dart";
    private static final String RULE_ID_UNUSED_LOCAL_VARIABLE = "unused_local_variable";

    private final DartAnalyzerReportParser parser;

    public DartAnalyzerMachineReportParserTest() {
        parser = new DartAnalyzerMachineReportParser();
    }

    @Test
    public void parse() {
        String input = "INFO|LINT|CLOSE_SINKS|/some/path/lib/main.dart|63|9|10|Close instances of `dart.core.Sink`.\n"
                + "INFO|HINT|UNUSED_LOCAL_VARIABLE|/some/path/lib/main.dart|69|42|17|The value of the local variable '_controller' isn't used.\n"
                + "ERROR|COMPILE_TIME_ERROR|MISSING_DEFAULT_VALUE_FOR_PARAMETER|/some/path/lib/main.dart|26|19|13|The parameter 'dataTypeMulti' can't have a value of 'null' because of its type, but the implicit default value is 'null'.\n"
                + "WARNING|STATIC_WARNING|DEAD_NULL_AWARE_EXPRESSION|/some/path/lib/main.dart|27|47|8|The left operand can't be null, so the right operand is never executed.\n"
                + "INFO|HINT|DUMMY_RULE|/some/path/with/pipe/_\\|_/lib/main.dart|2|3|4|Some message with pipe _\\|_.";

        List<DartAnalyzerReportIssue> issues = parser.parse(input);
        assertThat(issues).hasSize(5);

        assertFilePath(issues.get(0), FILE_PATH);
        assertLineNumber(issues.get(0), 63);
        assertColNumber(issues.get(0), 9);
        assertLength(issues.get(0), 10);
        assertRuleId(issues.get(0), "close_sinks");
        assertMessage(issues.get(0), "Close instances of `dart.core.Sink`.");

        assertFilePath(issues.get(1), FILE_PATH);
        assertLineNumber(issues.get(1), 69);
        assertColNumber(issues.get(1), 42);
        assertLength(issues.get(1), 17);
        assertRuleId(issues.get(1), RULE_ID_UNUSED_LOCAL_VARIABLE);
        assertMessage(issues.get(1), "The value of the local variable '_controller' isn't used.");

        assertThat(issues.get(0).getCategory()).isEqualTo("LINT");
        assertThat(issues.get(1).getCategory()).isEqualTo("HINT");
        assertThat(issues.get(2).getCategory()).isEqualTo("COMPILE_TIME_ERROR");
        assertRuleId(issues.get(2), "missing_default_value_for_parameter");
        assertRuleId(issues.get(3), "dead_null_aware_expression");

        assertFilePath(issues.get(4), "/some/path/with/pipe/_|_/lib/main.dart");
        assertLineNumber(issues.get(4), 2);
        assertColNumber(issues.get(4), 3);
        assertLength(issues.get(4), 4);
        assertRuleId(issues.get(4), "dummy_rule");
        assertMessage(issues.get(4), "Some message with pipe _|_.");

    }

    @Test
    public void parseWindowsReportWithCrLfAndEscapedBackslashes() {
        String input = "WARNING|STATIC_WARNING|DEAD_CODE|D:\\\\Projects\\\\app\\\\lib\\\\main.dart|8|3|12|Dead code.\r\n"
                + "WARNING|STATIC_WARNING|UNUSED_IMPORT|D:\\\\Projects\\\\app\\\\lib\\\\main.dart|2|8|11|Unused import.\r\n";

        List<DartAnalyzerReportIssue> issues = parser.parse(input);

        assertThat(issues).hasSize(2);
        assertFilePath(issues.get(0), "D:\\Projects\\app\\lib\\main.dart");
        assertRuleId(issues.get(0), "dead_code");
        assertMessage(issues.get(0), "Dead code.");
        assertRuleId(issues.get(1), "unused_import");
    }

    @Test
    public void parseKeepsAnEscapedBackslashAtTheEndOfAField() {
        // A path ending in a backslash is escaped to two, directly followed by the field separator.
        String input = "INFO|HINT|DUMMY_RULE|C:\\\\|2|3|4|Message ending with a backslash \\\\";

        List<DartAnalyzerReportIssue> issues = parser.parse(input);

        assertThat(issues).hasSize(1);
        assertFilePath(issues.get(0), "C:\\");
        assertMessage(issues.get(0), "Message ending with a backslash \\");
    }

    /**
     * A multi-line message is one record: the SDK writes its line feed as \n and its carriage return as \r. A backslash
     * followed by n or r in a path is an escaped backslash and a letter, not a line break.
     */
    @Test
    public void parseRestoresEscapedLineBreaksInAMessage() {
        String input = "WARNING|STATIC_WARNING|DEAD_CODE|/p/lib/main.dart|8|3|12|First line.\\nSecond line.\\r\\nThird line.\n"
                + "WARNING|STATIC_WARNING|UNUSED_IMPORT|C:\\\\new\\\\readme.dart|2|8|11|Unused import.\n";

        List<DartAnalyzerReportIssue> issues = parser.parse(input);

        assertThat(issues).hasSize(2);
        assertRuleId(issues.get(0), "dead_code");
        assertMessage(issues.get(0), "First line.\nSecond line.\r\nThird line.");
        assertFilePath(issues.get(1), "C:\\new\\readme.dart");
    }

    @Test
    public void parseSkipsLinesThatAreNotRecords() {
        String input = "Analyzing app...\n"
                + "WARNING|STATIC_WARNING|DEAD_CODE|/p/lib/main.dart|x|3|12|Bad line number.\n"
                + "WARNING|STATIC_WARNING|DEAD_CODE|/p/lib/main.dart|8|3|12|Good.\n";

        assertThat(parser.parse(input)).hasSize(1);
    }

    private void assertFilePath(DartAnalyzerReportIssue issue, String expectedPath) {
        assertThat(issue.getFilePath()).isEqualTo(expectedPath);
    }

    private void assertLineNumber(DartAnalyzerReportIssue issue, Integer expectedLine) {
        assertThat(issue.getLineNumber()).isEqualTo(expectedLine);
    }

    private void assertColNumber(DartAnalyzerReportIssue issue, Integer expectedCol) {
        assertThat(issue.getColNumber()).isEqualTo(expectedCol);
    }

    private void assertLength(DartAnalyzerReportIssue issue, Integer expectedLength) {
        assertThat(issue.getLength()).isEqualTo(expectedLength);
    }

    private void assertRuleId(DartAnalyzerReportIssue issue, String expectedRuleId) {
        assertThat(issue.getRuleId()).isEqualTo(expectedRuleId);
    }

    private void assertMessage(DartAnalyzerReportIssue issue, String expectedMessage) {
        assertThat(issue.getMessage()).isEqualTo(expectedMessage);
    }
}
