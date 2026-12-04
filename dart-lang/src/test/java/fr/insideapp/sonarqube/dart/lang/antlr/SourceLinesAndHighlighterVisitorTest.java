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
package fr.insideapp.sonarqube.dart.lang.antlr;

import org.junit.Test;
import org.sonar.api.batch.fs.internal.DefaultInputFile;
import org.sonar.api.batch.fs.internal.TestInputFileBuilder;
import org.sonar.api.batch.sensor.internal.SensorContextTester;
import org.sonar.api.batch.sensor.highlighting.TypeOfText;
import org.sonar.api.measures.CoreMetrics;

import java.nio.charset.StandardCharsets;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

public class SourceLinesAndHighlighterVisitorTest {

    private static final String SOURCE = "class A {\n"
            + "  // a comment\n"
            + "  var value = 'text';\n"
            + "  /* a multiline\n"
            + "     comment */\n"
            + "}\n";

    @Test
    public void recordsCodeAndCommentLines() throws Exception {
        DefaultInputFile file = inputFile();
        SensorContextTester context = SensorContextTester.create(java.nio.file.Paths.get("."));
        context.fileSystem().add(file);

        new SourceLinesVisitor().fillContext(context, AntlrContext.fromInputFile(file, StandardCharsets.UTF_8));

        assertThat(context.measure(file.key(), CoreMetrics.NCLOC).value()).isEqualTo(2);
        assertThat(context.measure(file.key(), CoreMetrics.COMMENT_LINES).value()).isEqualTo(3);
    }

    @Test
    public void highlightsCommentsStringsAndKeywordsAndAddsCpdTokens() throws Exception {
        DefaultInputFile file = inputFile();
        SensorContextTester context = SensorContextTester.create(java.nio.file.Paths.get("."));
        context.fileSystem().add(file);

        new HighlighterVisitor().fillContext(context, AntlrContext.fromInputFile(file, StandardCharsets.UTF_8));

        assertThat(context.highlightingTypeAt(file.key(), 1, 0)).contains(TypeOfText.KEYWORD);
        assertThat(context.highlightingTypeAt(file.key(), 2, 2)).contains(TypeOfText.COMMENT);
        assertThat(context.highlightingTypeAt(file.key(), 3, 14)).contains(TypeOfText.STRING);
        assertThat(context.cpdTokens(file.key())).isNotEmpty();
    }

    @Test
    public void ignoresMissingFiles() {
        assertThatCode(() -> new HighlighterVisitor().fillContext(SensorContextTester.create(java.nio.file.Paths.get(".")),
                new AntlrContext(null, null, null, new fr.insideapp.sonarqube.dart.lang.SourceLine[0])))
                .doesNotThrowAnyException();
    }

    private DefaultInputFile inputFile() {
        return new TestInputFileBuilder("test", "sample.dart")
                .setContents(SOURCE)
                .setCharset(StandardCharsets.UTF_8)
                .build();
    }
}
