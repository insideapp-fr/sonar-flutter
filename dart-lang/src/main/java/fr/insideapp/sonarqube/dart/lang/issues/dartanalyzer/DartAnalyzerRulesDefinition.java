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

import fr.insideapp.sonarqube.dart.lang.issues.JsonRulesDefinition;

import java.util.List;

public class DartAnalyzerRulesDefinition extends JsonRulesDefinition {
    public static final String REPOSITORY_KEY = "dartanalyzer";
    public static final String REPOSITORY_NAME = REPOSITORY_KEY;
    /** The lints. */
    public static final String RULES_FILE = "/dartanalyzer/rules.json";
    /** The warnings and hints of the analyzer itself (dead_code, unused_import ...), see scripts/generateAnalyzerRules.py. */
    public static final String ANALYZER_RULES_FILE = "/dartanalyzer/analyzer-rules.json";
    public static final List<String> RULES_FILES = List.of(RULES_FILE, ANALYZER_RULES_FILE);

    public DartAnalyzerRulesDefinition() {
        super(REPOSITORY_KEY, REPOSITORY_NAME, RULES_FILES.toArray(new String[0]));
    }
}
