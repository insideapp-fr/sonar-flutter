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
package fr.insideapp.sonarqube.flutter.tests;

import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import org.sonar.api.utils.log.Logger;
import org.sonar.api.utils.log.Loggers;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Parses Flutter/Dart JSON test output from a file or string source.
 *
 * Test event types are based on https://github.com/dart-lang/test/blob/master/pkgs/test/doc/json_reporter.md
 */
public class FlutterTestReportParser {
    private static final Logger LOGGER = Loggers.get(FlutterTestReportParser.class);

    List<FlutterUnitTestSuite> parse(File reportFile) throws IOException {
        if (reportFile.exists()) {
            try (Scanner scanner = new Scanner(reportFile, StandardCharsets.UTF_8.name())) {
                return parse(scanner);
            }
        } else {
            LOGGER.warn("Test report file {} not found", reportFile.getAbsolutePath());
            return new ArrayList<>();
        }
    }

    List<FlutterUnitTestSuite> parse(String input) {
        try (Scanner scanner = new Scanner(input)) {
            return parse(scanner);
        }
    }

    private List<FlutterUnitTestSuite> parse(Scanner scanner) {
        final List<FlutterUnitTestSuite> results = new ArrayList<>();

        while (scanner.hasNextLine()) {
            final String line = scanner.nextLine();
            if (line.matches("^\\{.*}$")) {
                parseLine(results, line);
            } else {
                LOGGER.debug("Skipping line as it does not match expected pattern: {}", line);
            }
        }
        return results;
    }

    private static void parseLine(List<FlutterUnitTestSuite> results, String line) {
        final JSONObject obj = (JSONObject) JSONValue.parse(line);
        if (!obj.containsKey("type")) {
            LOGGER.debug("Skipping line as it does not contain a type: {}", line);
            return;
        }

        String type = (String) obj.get("type");
        if ("suite".equals(type)) {
            addSuite(results, obj);
        } else if ("testStart".equals(type)) {
            addTestStart(results, obj);
        } else if ("testDone".equals(type)) {
            updateTestDone(results, obj);
        } else if ("error".equals(type)) {
            markTestAsFailed(results, obj);
        }
    }

    private static void addSuite(List<FlutterUnitTestSuite> results, JSONObject obj) {
        JSONObject suiteObj = (JSONObject) obj.get("suite");
        FlutterUnitTestSuite suite = new FlutterUnitTestSuite();
        suite.setId((Long) suiteObj.get("id"));
        suite.setPath((String) suiteObj.get("path"));
        results.add(suite);
    }

    private static void addTestStart(List<FlutterUnitTestSuite> results, JSONObject obj) {
        JSONObject testObj = (JSONObject) obj.get("test");
        FlutterUnitTest testResult = new FlutterUnitTest();
        testResult.setName((String) testObj.get("name"));
        testResult.setId((Long) testObj.get("id"));
        testResult.setStartTime((Long) obj.get("time"));

        results.stream()
                .filter(s -> s.getId().equals(testObj.get("suiteID")))
                .findFirst()
                .ifPresent(s -> s.getTests().add(testResult));
    }

    private static void updateTestDone(List<FlutterUnitTestSuite> results, JSONObject obj) {
        results.stream()
                .flatMap(s -> s.getTests().stream())
                .filter(t -> t.getId().equals(obj.get("testID")))
                .findFirst()
                .ifPresent(test -> {
                    test.setHidden((boolean) obj.get("hidden"));
                    if (!FlutterUnitTest.STATUS_FAILURE.equals(test.getResult())) {
                        test.setResult((String) obj.get("result"));
                    }
                    test.setEndTime((Long) obj.get("time"));
                    test.setSkipped((Boolean) obj.get("skipped"));
                });
    }

    private static void markTestAsFailed(List<FlutterUnitTestSuite> results, JSONObject obj) {
        results.stream()
                .flatMap(s -> s.getTests().stream())
                .filter(t -> t.getId().equals(obj.get("testID")))
                .findFirst()
                .ifPresent(test -> test.setResult(FlutterUnitTest.STATUS_FAILURE));
    }
}
