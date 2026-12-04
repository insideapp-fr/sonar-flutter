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
 */
package fr.insideapp.sonarqube.flutter.coverage;

import org.junit.Test;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.batch.fs.internal.TestInputFileBuilder;
import org.sonar.api.batch.sensor.coverage.internal.DefaultCoverage;
import org.sonar.api.batch.sensor.internal.SensorContextTester;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;

public class LCOVParserTest {

    @Test
    public void should_parse_lines_branches_and_report_invalid_records() throws Exception {
        File projectDir = Files.createTempDirectory("lcov-parser-test").toFile();
        File report = new File(projectDir, "lcov.info");
        Files.write(report.toPath(), (
                "SF:lib/example.dart\n"
                        + "DA:1,2\n"
                        + "DA:1,3\n"
                        + "DA:2,0\n"
                        + "BRDA:2,0,0,1\n"
                        + "BRDA:2,0,1,-\n"
                        + "DA:not-a-line,1\n"
                        + "BRDA:2,0\n"
                        + "SF:lib/missing.dart\n"
                        + "DA:1,1\n").getBytes(StandardCharsets.UTF_8));

        SensorContextTester context = SensorContextTester.create(projectDir);
        InputFile inputFile = new TestInputFileBuilder("module", "lib/example.dart")
                .setContents("void main() {\n  print('hello');\n  print('done');\n}\n")
                .build();
        context.fileSystem().add(inputFile);

        LCOVParser parser = LCOVParser.create(context, Collections.singletonList(report),
                new FileLocator(Collections.singleton(inputFile)));

        assertThat(parser.coverageByFile()).containsKey(inputFile);
        DefaultCoverage coverage = (DefaultCoverage) parser.coverageByFile().get(inputFile);
        assertThat(coverage.hitsByLine()).containsEntry(1, 5).containsEntry(2, 0);
        assertThat(coverage.conditionsByLine()).containsEntry(2, 2);
        assertThat(coverage.coveredConditionsByLine()).containsEntry(2, 1);
        assertThat(parser.unresolvedPaths()).containsExactly("lib/missing.dart");
        assertThat(parser.inconsistenciesNumber()).isEqualTo(2);
    }
}
