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

import org.junit.Test;
import org.sonar.api.issue.impact.SoftwareQuality;
import org.sonar.api.rules.CleanCodeAttribute;
import org.sonar.api.server.rule.RulesDefinition;

import static org.assertj.core.api.Assertions.assertThat;

public class RiverpodLintRulesDefinitionTest {

    @Test
    public void define() {
        RulesDefinition.Context context = new RulesDefinition.Context();
        new RiverpodLintRulesDefinition().define(context);

        RulesDefinition.Repository repository = context.repository("riverpod_lint");
        assertThat(repository).isNotNull();
        assertThat(repository.name()).isEqualTo("Riverpod Lint");
        assertThat(repository.language()).isEqualTo("dart");
        assertThat(repository.rules()).hasSize(16);

        RulesDefinition.Rule rule = repository.rule("provider_dependencies");
        assertThat(rule).isNotNull();
        assertThat(rule.cleanCodeAttribute()).isEqualTo(CleanCodeAttribute.COMPLETE);
        assertThat(rule.defaultImpacts()).containsKey(SoftwareQuality.RELIABILITY);
        for (RulesDefinition.Rule r : repository.rules()) {
            assertThat(r.defaultImpacts()).as("Rule %s should have a default impact", r.key()).isNotEmpty();
        }
    }

    @Test
    public void isRiverpodLintRule() {
        assertThat(RiverpodLintRulesDefinition.isRiverpodLintRule("provider_dependencies")).isTrue();
        assertThat(RiverpodLintRulesDefinition.isRiverpodLintRule("avoid_public_notifier_properties")).isTrue();
        assertThat(RiverpodLintRulesDefinition.isRiverpodLintRule("always_declare_return_types")).isFalse();
    }
}
