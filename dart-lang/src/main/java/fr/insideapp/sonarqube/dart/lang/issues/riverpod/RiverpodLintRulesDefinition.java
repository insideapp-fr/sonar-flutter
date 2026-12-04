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
package fr.insideapp.sonarqube.dart.lang.issues.riverpod;

import fr.insideapp.sonarqube.dart.lang.issues.JsonRulesDefinition;
import fr.insideapp.sonarqube.dart.lang.issues.RepositoryRule;
import fr.insideapp.sonarqube.dart.lang.issues.RepositoryRuleParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Rules of the <a href="https://pub.dev/packages/riverpod_lint">riverpod_lint</a> analyzer plugin.
 * <p>
 * Since riverpod_lint 3, its diagnostics are reported by {@code dart analyze} / {@code flutter analyze}
 * alongside the built-in lints, so they come through the regular analyzer report.
 */
public class RiverpodLintRulesDefinition extends JsonRulesDefinition {
    private static final Logger LOGGER = LoggerFactory.getLogger(RiverpodLintRulesDefinition.class);

    public static final String REPOSITORY_KEY = "riverpod_lint";
    public static final String REPOSITORY_NAME = "Riverpod Lint";
    public static final String RULES_FILE = "/riverpod_lint/rules.json";

    private static final Set<String> RULE_KEYS = loadRuleKeys();

    public RiverpodLintRulesDefinition() {
        super(REPOSITORY_KEY, REPOSITORY_NAME, RULES_FILE);
    }

    /**
     * @return whether the given analyzer diagnostic code is a riverpod_lint rule
     */
    public static boolean isRiverpodLintRule(String ruleKey) {
        return RULE_KEYS.contains(ruleKey);
    }

    private static Set<String> loadRuleKeys() {
        try {
            return new RepositoryRuleParser().parse(RULES_FILE).stream()
                    .map(rule -> rule.key)
                    .collect(Collectors.toSet());
        } catch (IOException e) {
            LOGGER.error("Failed to load {} rules", REPOSITORY_KEY, e);
            return Collections.emptySet();
        }
    }
}
