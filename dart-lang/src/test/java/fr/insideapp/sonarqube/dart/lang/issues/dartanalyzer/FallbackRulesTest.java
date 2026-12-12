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

import static org.assertj.core.api.Assertions.assertThat;

public class FallbackRulesTest {

    @Test
    public void keyForMapsEveryCategoryTheAnalyzerReports() {
        assertThat(FallbackRules.keyFor("LINT")).isEqualTo(FallbackRules.LINT);
        assertThat(FallbackRules.keyFor("lint")).isEqualTo(FallbackRules.LINT);
        assertThat(FallbackRules.keyFor("HINT")).isEqualTo(FallbackRules.HINT);
        assertThat(FallbackRules.keyFor("info")).isEqualTo(FallbackRules.HINT);
        assertThat(FallbackRules.keyFor("STATIC_WARNING")).isEqualTo(FallbackRules.WARNING);
        assertThat(FallbackRules.keyFor("warning")).isEqualTo(FallbackRules.WARNING);
        assertThat(FallbackRules.keyFor("COMPILE_TIME_ERROR")).isEqualTo(FallbackRules.ERROR);
        assertThat(FallbackRules.keyFor("SYNTACTIC_ERROR")).isEqualTo(FallbackRules.ERROR);
        assertThat(FallbackRules.keyFor("error")).isEqualTo(FallbackRules.ERROR);
        assertThat(FallbackRules.keyFor(null)).isEqualTo(FallbackRules.WARNING);
    }

    @Test
    public void everyFallbackRuleIsDefinedAndActive() {
        for (String key : new String[]{FallbackRules.LINT, FallbackRules.HINT, FallbackRules.WARNING, FallbackRules.ERROR}) {
            assertThat(DartAnalyzerRulesDefinition.isDefined(key)).as(key).isTrue();
        }
    }

    @Test
    public void onlyCodesWithoutARuleFallBack() {
        assertThat(DartAnalyzerRulesDefinition.isDefined("dead_code")).isTrue();
        assertThat(DartAnalyzerRulesDefinition.isDefined("avoid_print")).isTrue();
        // A compile error is in none of the rule files: the fallback rule takes it.
        assertThat(DartAnalyzerRulesDefinition.isDefined("undefined_identifier")).isFalse();
    }
}
