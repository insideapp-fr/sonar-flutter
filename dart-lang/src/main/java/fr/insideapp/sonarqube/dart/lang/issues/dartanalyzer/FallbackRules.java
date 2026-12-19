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

import java.util.Locale;

/**
 * One rule per kind of diagnostic (see fallback-rules.json) for the diagnostic codes the plugin has no rule for:
 * a code added to the Dart SDK after the rule files were generated, a compile error. SonarQube drops, without a
 * message, an issue whose rule does not exist, so these are recorded on a fallback rule instead.
 * <p>
 * A code that has a rule never falls back: if that rule is deactivated in the quality profile, its findings stay
 * dropped, which is what deactivating a rule means.
 */
public final class FallbackRules {

    public static final String LINT = "fallback_lint";
    public static final String HINT = "fallback_hint";
    public static final String WARNING = "fallback_warning";
    public static final String ERROR = "fallback_error";

    private FallbackRules() {
    }

    /**
     * @param category the kind of diagnostic: the TYPE column of the machine report, or the severity word of the
     *                 legacy and Flutter output (lint, hint, info, warning, error)
     * @return the key of the fallback rule for that kind of diagnostic
     */
    public static String keyFor(String category) {
        final String c = category == null ? "" : category.toUpperCase(Locale.ROOT);
        if (c.equals("LINT")) {
            return LINT;
        }
        if (c.equals("HINT") || c.equals("INFO")) {
            return HINT;
        }
        if (c.contains("ERROR")) {
            return ERROR;
        }
        return WARNING;
    }
}
