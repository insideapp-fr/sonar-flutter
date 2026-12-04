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

public class DartAnalyzerRulesDefinition extends JsonRulesDefinition {
    public static final String REPOSITORY_KEY = "dartanalyzer";
    public static final String REPOSITORY_NAME = REPOSITORY_KEY;
    public static final String RULES_FILE = "/dartanalyzer/rules.json";

    public DartAnalyzerRulesDefinition() {
        super(REPOSITORY_KEY, REPOSITORY_NAME, RULES_FILE);
    }
}
