package no.kahoot.cli;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Parser for command-line arguments.
 * <p>
 * Supports flexible argument parsing for file input and top-N selection: - 0 args: use stdin and
 * default N. - 1 arg: numeric = use as N with stdin; non-numeric = use as file path with default N.
 * - 2 args: first is file path, second is N.
 *
 */
public class ArgsParser {

	/**
	 * Parses command-line arguments to extract file path and top-N count.
	 * <p>
	 * Argument format:
	 * <ul>
	 *   <li>0 arguments: reads from stdin, uses defaultTopN</li>
	 *   <li>1 argument: if numeric, uses as topN (reads stdin); otherwise uses as file path (defaultTopN)</li>
	 *   <li>2 arguments: first is file path, second is topN</li>
	 * </ul>
	 *
	 * @param args        The command-line arguments. May be null or empty.
	 * @param defaultTopN The default number of top domains to display. Must be positive.
	 * @return An InputOptions object containing the parsed file path (if any) and top-N value.
	 * @throws IllegalArgumentException if defaultTopN is not positive, or if more than 2 arguments
	 *                                  provided.
	 */
	public InputOptions parse(String[] args, int defaultTopN) {
		if (defaultTopN <= 0) {
			throw new IllegalArgumentException("defaultTopN must be a positive integer");
		}
		if (args == null || args.length == 0) {
			return new InputOptions(Optional.empty(), defaultTopN);
		}
		if (args.length > 2) {
			throw new IllegalArgumentException(
				"Expected at most 2 arguments: [inputPath] [topN], but received " + args.length);
		}
		if (args.length == 1) {
			Optional<Integer> topN = parsePositiveInt(args[0]);
			if (topN.isPresent()) {
				return new InputOptions(Optional.empty(), topN.get());
			}
			return new InputOptions(Optional.of(Path.of(args[0])), defaultTopN);
		}

		Optional<Path> inputPath = Optional.of(Path.of(args[0]));
		Optional<Integer> topN = parsePositiveInt(args[1]);
		return new InputOptions(inputPath, topN.orElse(defaultTopN));
	}

	/**
	 * Parses a string as a positive integer.
	 * <p>
	 * Returns an empty Optional if the string is null, blank, non-numeric, zero, or negative.
	 *
	 * @param value The string to parse.
	 * @return An Optional containing the parsed positive integer, or empty if invalid.
	 */
	private Optional<Integer> parsePositiveInt(String value) {
		if (value == null || value.isBlank()) {
			return Optional.empty();
		}
		try {
			int parsed = Integer.parseInt(value);
			if (parsed <= 0) {
				return Optional.empty();
			}
			return Optional.of(parsed);
		} catch (NumberFormatException ex) {
			return Optional.empty();
		}
	}
}
