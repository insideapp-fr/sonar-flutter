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
import fr.insideapp.sonarqube.dart.lang.issues.RepositoryRuleParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class DartAnalyzerRulesDefinition extends JsonRulesDefinition {
    private static final Logger LOGGER = LoggerFactory.getLogger(DartAnalyzerRulesDefinition.class);

    public static final String REPOSITORY_KEY = "dartanalyzer";
    public static final String REPOSITORY_NAME = REPOSITORY_KEY;
    /** The lints. */
    public static final String RULES_FILE = "/dartanalyzer/rules.json";
    /** The warnings and hints of the analyzer itself (dead_code, unused_import ...), see scripts/generateAnalyzerRules.py. */
    public static final String ANALYZER_RULES_FILE = "/dartanalyzer/analyzer-rules.json";
    /** One rule per kind of diagnostic, for the codes that have no rule in the files above, see {@link FallbackRules}. */
    public static final String FALLBACK_RULES_FILE = "/dartanalyzer/fallback-rules.json";
    public static final List<String> RULES_FILES = List.of(RULES_FILE, ANALYZER_RULES_FILE, FALLBACK_RULES_FILE);

    private static final Set<String> RULE_KEYS = loadRuleKeys();

    public DartAnalyzerRulesDefinition() {
        super(REPOSITORY_KEY, REPOSITORY_NAME, RULES_FILES.toArray(new String[0]));
    }

    /**
     * @return whether the plugin has a rule for the given diagnostic code: if not, an issue on that code is reported
     * on a fallback rule, since SonarQube drops the issues whose rule does not exist
     */
    public static boolean isDefined(String ruleKey) {
        return RULE_KEYS.contains(ruleKey);
    }

    private static Set<String> loadRuleKeys() {
        try {
            return new RepositoryRuleParser().parse(RULES_FILES).stream()
                    .map(rule -> rule.key)
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            LOGGER.error("Failed to load {} rules", REPOSITORY_KEY, e);
            return Collections.emptySet();
        }
    }
}
