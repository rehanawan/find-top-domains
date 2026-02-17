package no.kahoot.cli;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Immutable container for parsed command-line input options.
 * <p>
 * Holds the optional input file path and the number of top domains to display.
 *
 * @param inputPath An Optional containing the file path to read from, or empty if reading from
 *                  stdin.
 * @param topN      The number of top domains to retrieve and display. Must be positive.
 */
public record InputOptions(Optional<Path> inputPath, int topN) {

}

