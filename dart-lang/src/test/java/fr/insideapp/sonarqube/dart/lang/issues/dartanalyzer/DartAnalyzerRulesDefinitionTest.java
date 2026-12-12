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
import org.sonar.api.issue.impact.SoftwareQuality;
import org.sonar.api.rules.CleanCodeAttribute;
import org.sonar.api.rules.RuleType;
import org.sonar.api.server.rule.RulesDefinition;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class DartAnalyzerRulesDefinitionTest {

    @Test
    public void define() {

        DartAnalyzerRulesDefinition rulesDefinition = new DartAnalyzerRulesDefinition();
        RulesDefinition.Context context = new RulesDefinition.Context();
        rulesDefinition.define(context);

        RulesDefinition.Repository dartAnalyzerRepository = context.repository("dartanalyzer");
        assertThat(dartAnalyzerRepository).isNotNull();
        assertThat(dartAnalyzerRepository.name()).isEqualTo("dartanalyzer");
        assertThat(dartAnalyzerRepository.language()).isEqualTo("dart");
        assertThat(dartAnalyzerRepository.rules()).isNotEmpty();
    }

    @Test
    public void rulesShouldHaveMqrAttributes() {
        DartAnalyzerRulesDefinition rulesDefinition = new DartAnalyzerRulesDefinition();
        RulesDefinition.Context context = new RulesDefinition.Context();
        rulesDefinition.define(context);

        RulesDefinition.Repository repo = context.repository("dartanalyzer");

        // CODE_SMELL rule should map to MAINTAINABILITY + CONVENTIONAL
        RulesDefinition.Rule codeSmellRule = repo.rule("always_declare_return_types");
        assertThat(codeSmellRule).isNotNull();
        assertThat(codeSmellRule.cleanCodeAttribute()).isEqualTo(CleanCodeAttribute.CONVENTIONAL);
        assertThat(codeSmellRule.defaultImpacts()).containsKey(SoftwareQuality.MAINTAINABILITY);

        // Verify all rules have clean code attribute and at least one impact
        for (RulesDefinition.Rule rule : repo.rules()) {
            assertThat(rule.cleanCodeAttribute())
                    .as("Rule %s should have a CleanCodeAttribute", rule.key())
                    .isNotNull();
            assertThat(rule.defaultImpacts())
                    .as("Rule %s should have at least one default impact", rule.key())
                    .isNotEmpty();
        }
    }

    @Test
    public void defineIncludesTheAnalyzerWarningsAndHints() {
        RulesDefinition.Context context = new RulesDefinition.Context();
        new DartAnalyzerRulesDefinition().define(context);
        RulesDefinition.Repository repository = context.repository("dartanalyzer");

        // These are not lints: without a rule of their own SonarQube drops the findings.
        for (String key : new String[]{"dead_code", "unused_import", "unused_local_variable", "deprecated_member_use"}) {
            assertThat(repository.rule(key)).as(key).isNotNull();
        }
        assertThat(repository.rule("dead_code").type()).isEqualTo(RuleType.CODE_SMELL);
        // and the lints are still there
        assertThat(repository.rule("always_declare_return_types")).isNotNull();
    }

    @Test
    public void defineIncludesTheFallbackRules() {
        RulesDefinition.Context context = new RulesDefinition.Context();
        new DartAnalyzerRulesDefinition().define(context);
        RulesDefinition.Repository repository = context.repository("dartanalyzer");

        for (String key : new String[]{"fallback_lint", "fallback_hint", "fallback_warning", "fallback_error"}) {
            assertThat(repository.rule(key)).as(key).isNotNull();
        }
        assertThat(repository.rule("fallback_error").type()).isEqualTo(RuleType.BUG);
    }

    @Test
    public void defineIncludesTheLintsOfRecentSdks() {
        RulesDefinition.Context context = new RulesDefinition.Context();
        new DartAnalyzerRulesDefinition().define(context);
        RulesDefinition.Repository repository = context.repository("dartanalyzer");

        // The analyzer reports the code in lower case, and the rule key must match it.
        for (String key : new String[]{"no_runtimetype_tostring", "prefer_iterable_wheretype", "async_return_with_no_await", "use_null_aware_elements"}) {
            assertThat(repository.rule(key)).as(key).isNotNull();
        }
    }

    @Test
    public void analysisOptionsEnableTheLintsOfRecentSdks() throws IOException {
        // A lint that is not listed in the analysis_options.yaml handed to the analyzer is never run.
        List<String> options;
        try (InputStream in = getClass().getResourceAsStream("/dartanalyzer/analysis_options.yaml")) {
            assertThat(in).isNotNull();
            options = List.of(new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\\R"));
        }

        assertThat(options).contains("    - always_declare_return_types", "    - use_null_aware_elements",
                "    - unnecessary_underscores", "    - no_runtimetype_tostring", "    - async_return_with_no_await");
    }
}
