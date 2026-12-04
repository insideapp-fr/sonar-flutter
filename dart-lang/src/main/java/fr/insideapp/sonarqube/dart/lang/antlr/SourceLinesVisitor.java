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

import fr.insideapp.sonarqube.dart.lang.SourceLine;
import fr.insideapp.sonarqube.dart.lang.antlr.generated.Dart2Parser;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.sonar.api.batch.fs.InputFile;
import org.sonar.api.batch.sensor.SensorContext;
import org.sonar.api.measures.CoreMetrics;
import org.sonar.api.measures.Metric;
import org.sonar.api.utils.log.Logger;
import org.sonar.api.utils.log.Loggers;

public class SourceLinesVisitor implements ParseTreeItemVisitor {

    private static final Logger LOGGER = Loggers.get(SourceLinesVisitor.class);

    private static int[] getLineAndColumn(final SourceLine[] lines, final int global) {

        for (final SourceLine line : lines) {
            if (line.getEnd() > global) {
                return new int[] { line.getLine(), global - line.getStart() };
            }
        }
        return new int[0];
    }

    @Override
    public void apply(ParseTree tree) {
        // No implementation needed
    }

    @Override
    public void fillContext(SensorContext context, AntlrContext antlrContext) {
        try  {
            final SourceLine[] lines = antlrContext.getLines();
            final Token[] allTokens = antlrContext.getTokens();
            final int[] total = new int[lines.length];
            final InputFile file = antlrContext.getFile();

            markCodeLines(allTokens, lines, total);
            markCommentLines(allTokens, lines, total);
            final int[] counts = countLines(total);

            synchronized (SourceLinesVisitor.class) {
                saveMeasure(context, file, CoreMetrics.NCLOC, counts[0],
                        String.format("Unexpected adding nloc measures on file %s", file.key()));
                saveMeasure(context, file, CoreMetrics.COMMENT_LINES, counts[1],
                        String.format("Unexpected error while adding comment_lines measures on file %s", file.key()));
            }

        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    private static void markCodeLines(final Token[] tokens, final SourceLine[] lines, final int[] total) {
        for (final Token token : tokens) {
            final int[] endLines = getLineAndColumn(lines, token.getStopIndex());
            if (isInvalidToken(token, endLines) || isComment(token)) {
                continue;
            }
            markLines(token, endLines[0], total, 1);
        }
    }

    private static void markCommentLines(final Token[] tokens, final SourceLine[] lines, final int[] total) {
        for (final Token token : tokens) {
            final int[] endLines = getLineAndColumn(lines, token.getStopIndex());
            if (isInvalidToken(token, endLines) || !isComment(token)) {
                continue;
            }
            markLines(token, endLines[0], total, 2);
        }
    }

    private static boolean isInvalidToken(final Token token, final int[] endLines) {
        return token.getType() == Recognizer.EOF || endLines.length == 0
                || token.getStartIndex() >= token.getStopIndex();
    }

    private static boolean isComment(final Token token) {
        return token.getType() == Dart2Parser.SINGLE_LINE_COMMENT
                || token.getType() == Dart2Parser.MULTI_LINE_COMMENT;
    }

    private static void markLines(final Token token, final int endLine, final int[] total, final int lineType) {
        for (int i = token.getLine() - 1; i < endLine; i++) {
            if (lineType == 1 || total[i] == 0) {
                total[i] = lineType;
            }
        }
    }

    private static int[] countLines(final int[] total) {
        int locs = 0;
        int comments = 0;
        for (final int lineType : total) {
            if (lineType == 1) {
                locs++;
            } else if (lineType == 2) {
                comments++;
            }
        }
        return new int[] { locs, comments };
    }

    private static void saveMeasure(final SensorContext context, final InputFile file,
                                    final Metric<Integer> metric, final int value, final String message) {
        try {
            context.<Integer>newMeasure().on(file).forMetric(metric).withValue(value).save();
        } catch (final Exception e) {
            LOGGER.warn(message, e);
        }
    }
}
