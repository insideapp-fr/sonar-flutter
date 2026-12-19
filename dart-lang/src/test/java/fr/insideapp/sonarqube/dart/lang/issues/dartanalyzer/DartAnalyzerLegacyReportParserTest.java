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

public class DartAnalyzerLegacyReportParserTest {

	private static final String FILE_PATH = "lib/main.dart";
	private static final String RULE_ID_UNUSED_LOCAL_VARIABLE = "unused_local_variable";

	private final DartAnalyzerReportParser parser;

	public DartAnalyzerLegacyReportParserTest() {
		parser = new DartAnalyzerLegacyReportParser();
	}

	@Test
	public void parseWithCircles() {

		String input = "  lint • lib/main.dart:63:9 • Close instances of `dart.core.Sink`. • close_sinks\n"
				+ "  hint • lib/main.dart:63:9 • The value of the local variable '_controller' isn't used. • unused_local_variable\n"
				+ "  info • lib/main.dart:61:5 • Use Flutter TODO format: // TODO(username): message, https://URL-to-issue. • flutter_style_todos";

		List<DartAnalyzerReportIssue> issues = parser.parse(input);
		assertThat(issues).hasSize(3);

		assertFilePath(issues.get(0), FILE_PATH);
		assertLineNumber(issues.get(0), 63);
		assertRuleId(issues.get(0), "close_sinks");
		assertMessage(issues.get(0), "Close instances of `dart.core.Sink`.");

		assertFilePath(issues.get(1), FILE_PATH);
		assertLineNumber(issues.get(1), 63);
		assertRuleId(issues.get(1), RULE_ID_UNUSED_LOCAL_VARIABLE);
		assertMessage(issues.get(1), "The value of the local variable '_controller' isn't used.");

		assertThat(issues.get(0).getCategory()).isEqualTo("lint");
		assertThat(issues.get(1).getCategory()).isEqualTo("hint");
		assertThat(issues.get(2).getCategory()).isEqualTo("info");

		assertFilePath(issues.get(2), FILE_PATH);
		assertLineNumber(issues.get(2), 61);
		assertRuleId(issues.get(2), "flutter_style_todos");
		assertMessage(issues.get(2), "Use Flutter TODO format: // TODO(username): message, https://URL-to-issue.");

	}

	@Test
    public void parseWithTraces() {
    	String input = "Analyzing D:\\workspace\\samples-master\\platform_design\\lib\\main.dart, D:\\workspace\\samples-master\\platform_design\\lib\\utils.dart, D:\\workspace\\samples-master\\platform_design\\lib\\songs_tab.dart, D:\\workspace\\samples-master\\platform_design\\lib\\news_tab.dart, D:\\workspace\\samples-master\\platform_design\\lib\\song_detail_tab.dart...\r\n" +
    			"  error - lib/main.dart:1:8 - Target of URI doesn't exist: 'package:flutter/material.dart'. - uri_does_not_exist\r\n" +
    			"  hint - lib/main.dart:7:7 - The value of the local variable 'a' isn't used. - unused_local_variable\r\n" +
    			"  hint - lib/main.dart:8:7 - The value of the local variable 'b' isn't used. - unused_local_variable\r\n" +
    			"  hint - lib/main.dart:9:7 - The value of the local variable 'c' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:10:7 - The value of the local variable 'd' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:11:7 - The value of the local variable 'e' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:12:7 - The value of the local variable 'f' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:13:7 - The value of the local variable 'g' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:14:7 - The value of the local variable 'h' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:15:7 - The value of the local variable 'i' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:16:7 - The value of the local variable 'j' isn't used. - unused_local_variable\r\n" +
				"  hint - lib/main.dart:17:7 - The value of the local variable 'k' isn't used. - unused_local_variable\r\n" +
    			"1 errors and 11 hints found.";

    	List<DartAnalyzerReportIssue> issues = parser.parse(input);

    	assertThat(issues).hasSize(12);

    	assertFilePath(issues.get(0), FILE_PATH);
    	assertLineNumber(issues.get(0), 1);
    	assertRuleId(issues.get(0), "uri_does_not_exist");
    	assertMessage(issues.get(0), "Target of URI doesn't exist: 'package:flutter/material.dart'.");


    	assertFilePath(issues.get(10), FILE_PATH);
    	assertLineNumber(issues.get(10), 16);
    	assertRuleId(issues.get(10), RULE_ID_UNUSED_LOCAL_VARIABLE);
    	assertMessage(issues.get(10), "The value of the local variable 'j' isn't used.");
    }

	private void assertFilePath(DartAnalyzerReportIssue issue, String expectedPath) {
		assertThat(issue.getFilePath()).isEqualTo(expectedPath);
	}

	private void assertLineNumber(DartAnalyzerReportIssue issue, Integer expectedLine) {
		assertThat(issue.getLineNumber()).isEqualTo(expectedLine);
	}

	private void assertRuleId(DartAnalyzerReportIssue issue, String expectedRuleId) {
		assertThat(issue.getRuleId()).isEqualTo(expectedRuleId);
	}

	private void assertMessage(DartAnalyzerReportIssue issue, String expectedMessage) {
		assertThat(issue.getMessage()).isEqualTo(expectedMessage);
	}
}