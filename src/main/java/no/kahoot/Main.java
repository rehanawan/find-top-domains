package no.kahoot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import no.kahoot.cli.ArgsParser;
import no.kahoot.cli.InputOptions;
import no.kahoot.service.DomainCounter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application entry point for counting and displaying top-N email domains.
 * <p>
 * Orchestrates the CLI argument parsing, domain counting, and result output. Reads email addresses
 * from a file or stdin, counts domain occurrences, and prints the top N domains sorted by
 * frequency.
 */
public class Main {

	private static final Logger LOGGER = LoggerFactory.getLogger(Main.class);
	static final int DEFAULT_TOP_N = 10;

	/**
	 * Main entry point for the application.
	 * <p>
	 * Usage: read README.md for details:
	 *
	 * @param args Command-line arguments: optional file path and optional top-N count.
	 * @throws IOException If an I/O error occurs during file reading or processing.
	 */
	public static void main(String[] args) throws IOException {
		ArgsParser parser = new ArgsParser();
		InputOptions options = parser.parse(args, DEFAULT_TOP_N);
		DomainCounter counter = new DomainCounter();

		if (options.inputPath().isPresent()) {
			Path inputPath = options.inputPath().get();
			try (BufferedReader reader = Files.newBufferedReader(inputPath,
				StandardCharsets.UTF_8)) {
				printTopDomains(counter, reader, options.topN());
			}
			return;
		}

		System.out.println("No input file provided. Please enter email addresses (one per line). " +
			"Press Ctrl+D (Unix) or Ctrl+Z (Windows) to end input and see results.");
		try (BufferedReader reader = new BufferedReader(
			new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
			printTopDomains(counter, reader, options.topN());
		}
	}

	/**
	 * Reads email data, counts domain occurrences, and prints the top N domains with their counts.
	 *
	 * @param counter The DomainCounter instance used to count domain occurrences.
	 * @param reader  A BufferedReader to read email data line by line.
	 * @param topN    The number of top domains to display, sorted by frequency.
	 * @throws IOException If an I/O error occurs while reading from the input.
	 */
	private static void printTopDomains(DomainCounter counter,
		BufferedReader reader,
		int topN) throws IOException {
		Map<String, Integer> counts = counter.countDomains(reader);
		List<Map.Entry<String, Integer>> top = counter.topN(counts, topN);
		LOGGER.info("Printing results ------------------------");
		for (Map.Entry<String, Integer> entry : top) {
			System.out.printf("%s %s%n", entry.getKey(), entry.getValue());
		}
	}
}