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
package fr.insideapp.sonarqube.dart.lang.issues;

import org.junit.Test;
import org.sonar.api.server.rule.RulesDefinition;

import static org.assertj.core.api.Assertions.assertThat;

public class JsonRulesDefinitionTest {

    private static final String RULES_FILE = "/rules/rules.json";

    private static class TestRulesDefinition extends JsonRulesDefinition {
        TestRulesDefinition(String... rulesFiles) {
            super("test", "Test", rulesFiles);
        }
    }

    @Test
    public void defineReadsOneFile() {
        RulesDefinition.Context context = new RulesDefinition.Context();
        new TestRulesDefinition(RULES_FILE).define(context);

        assertThat(context.repository("test").rules()).extracting(RulesDefinition.Rule::key).containsExactlyInAnyOrder("rule1", "rule2");
    }

    @Test
    public void aKeyDefinedInSeveralFilesIsDefinedOnce() {
        RulesDefinition.Context context = new RulesDefinition.Context();
        new TestRulesDefinition(RULES_FILE, RULES_FILE).define(context);

        assertThat(context.repository("test").rules()).hasSize(2);
    }
}
