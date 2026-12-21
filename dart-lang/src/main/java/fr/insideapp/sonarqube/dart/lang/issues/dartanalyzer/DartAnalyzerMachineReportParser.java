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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A machine readable output. The format is:
 * 'SEVERITY|TYPE|ERROR_CODE|FILE_PATH|LINE|COLUMN|LENGTH|ERROR_MESSAGE'
 * The Dart SDK escapes every backslash (as two), every pipe (as a backslash and a pipe), every line feed (as a backslash
 * and an n) and every carriage return (as a backslash and an r) in the file path and error message fields, so a
 * Windows path arrives as D:\\Projects\\app\\lib\\main.dart and a two-line message stays on one record. Lines end with the line separator of
 * the machine that ran the analyzer, which need not be the one parsing the report, so any line break ends a record.
 */
public class DartAnalyzerMachineReportParser implements DartAnalyzerReportParser {

    private static final int FIELD_COUNT = 8;

    @Override
    public List<DartAnalyzerReportIssue> parse(String input) {
        List<DartAnalyzerReportIssue> issues = new ArrayList<>();
        for (String line : input.split("\\R")) {
            List<String> fields = splitFields(line);
            if (fields.size() != FIELD_COUNT) {
                continue;
            }
            try {
                issues.add(new DartAnalyzerReportIssue(
                        fields.get(2).trim().toLowerCase(Locale.ROOT),
                        fields.get(7).trim(),
                        fields.get(3).trim(),
                        Integer.parseInt(fields.get(4).trim()),
                        Integer.parseInt(fields.get(5).trim()),
                        Integer.parseInt(fields.get(6).trim()),
                        fields.get(1)));
            } catch (NumberFormatException e) {
                // Not a report record (a header or a stray message): skipped like any other line that does not fit.
            }
        }
        return issues;
    }

    /**
     * Splits on the pipes that are not escaped, removing the escaping: a backslash makes the next character literal,
     * except that an n or an r after it stands for the line feed or carriage return the SDK replaced.
     */
    private static List<String> splitFields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) {
                current.append(unescape(line.charAt(++i)));
            } else if (c == '|' && fields.size() < FIELD_COUNT - 1) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static char unescape(char escaped) {
        switch (escaped) {
            case 'n':
                return '\n';
            case 'r':
                return '\r';
            default:
                return escaped;
        }
    }
}
