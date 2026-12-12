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

import fr.insideapp.sonarqube.dart.lang.Dart;
import org.sonar.api.issue.impact.Severity;
import org.sonar.api.issue.impact.SoftwareQuality;
import org.sonar.api.rules.CleanCodeAttribute;
import org.sonar.api.rules.RuleType;
import org.sonar.api.server.rule.RulesDefinition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Rules repository whose rules are described in one or more JSON resource files
 * (see {@link RepositoryRule} for the format). When a rule key is defined in several files,
 * the first definition is used.
 */
public abstract class JsonRulesDefinition implements RulesDefinition {
    private static final Logger LOGGER = LoggerFactory.getLogger(JsonRulesDefinition.class);

    private final String repositoryKey;
    private final String repositoryName;
    private final List<String> rulesFiles;

    protected JsonRulesDefinition(String repositoryKey, String repositoryName, String... rulesFiles) {
        this.repositoryKey = repositoryKey;
        this.repositoryName = repositoryName;
        this.rulesFiles = List.of(rulesFiles);
    }

    @Override
    public void define(Context context) {
        NewRepository repository = context.createRepository(repositoryKey, Dart.KEY).setName(repositoryName);
        RepositoryRuleParser repositoryRuleParser = new RepositoryRuleParser();

        try {
            Set<String> defined = new HashSet<>();
            for (RepositoryRule rule : repositoryRuleParser.parse(rulesFiles)) {

                if (!defined.add(rule.key)) {
                    LOGGER.warn("Rule {} is defined more than once in the {} rule files, the first definition is used", rule.key, repositoryKey);
                } else if (rule.name == null || rule.severity == null || rule.type == null || rule.description == null) {
                    LOGGER.warn("Cannot load {} rule from {}, rule data is missing in {}", rule.key, repositoryKey, rulesFiles);
                } else {
                    RulesDefinition.NewRule newRule = repository.createRule(rule.key)
                            .setName(rule.name)
                            .setSeverity(rule.severity.name())
                            .setType(RuleType.valueOf(rule.type.name()))
                            .setActivatedByDefault(rule.active)
                            .setHtmlDescription(rule.description);
                    newRule.setDebtRemediationFunction(newRule.debtRemediationFunctions().constantPerIssue(rule.debt));

                    // MQR Mode: Set clean code attribute
                    if (rule.cleanCodeAttribute != null) {
                        try {
                            newRule.setCleanCodeAttribute(CleanCodeAttribute.valueOf(rule.cleanCodeAttribute));
                        } catch (IllegalArgumentException e) {
                            LOGGER.warn("Unknown CleanCodeAttribute '{}' for rule {}, using default", rule.cleanCodeAttribute, rule.key);
                        }
                    } else {
                        // Default based on type
                        newRule.setCleanCodeAttribute(mapTypeToCleanCodeAttribute(rule.type));
                    }

                    // MQR Mode: Set impacts
                    if (rule.impacts != null && !rule.impacts.isEmpty()) {
                        for (RepositoryRule.Impact impact : rule.impacts) {
                            try {
                                newRule.addDefaultImpact(
                                        SoftwareQuality.valueOf(impact.softwareQuality),
                                        Severity.valueOf(impact.severity)
                                );
                            } catch (IllegalArgumentException e) {
                                LOGGER.warn("Invalid impact definition for rule {}: {} / {}", rule.key, impact.softwareQuality, impact.severity);
                            }
                        }
                    } else {
                        // Auto-map from legacy type/severity
                        newRule.addDefaultImpact(
                                mapTypeToSoftwareQuality(rule.type),
                                mapSeverityToImpactSeverity(rule.severity)
                        );
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Failed to load {} rules", repositoryKey, e);
        }

        repository.done();
    }

    private static CleanCodeAttribute mapTypeToCleanCodeAttribute(RepositoryRule.Type type) {
        switch (type) {
            case BUG:
                return CleanCodeAttribute.LOGICAL;
            case VULNERABILITY:
            case SECURITY_HOTSPOT:
                return CleanCodeAttribute.TRUSTWORTHY;
            case CODE_SMELL:
            default:
                return CleanCodeAttribute.CONVENTIONAL;
        }
    }

    private static SoftwareQuality mapTypeToSoftwareQuality(RepositoryRule.Type type) {
        switch (type) {
            case BUG:
                return SoftwareQuality.RELIABILITY;
            case VULNERABILITY:
            case SECURITY_HOTSPOT:
                return SoftwareQuality.SECURITY;
            case CODE_SMELL:
            default:
                return SoftwareQuality.MAINTAINABILITY;
        }
    }

    private static Severity mapSeverityToImpactSeverity(RepositoryRule.Severity severity) {
        switch (severity) {
            case BLOCKER:
                return Severity.BLOCKER;
            case CRITICAL:
                return Severity.HIGH;
            case MAJOR:
                return Severity.MEDIUM;
            case MINOR:
                return Severity.LOW;
            case INFO:
            default:
                return Severity.INFO;
        }
    }
}
