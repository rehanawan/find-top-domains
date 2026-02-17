package no.kahoot.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ArgsParserTest {

	private final ArgsParser parser = new ArgsParser();

	@Test
	void noArgsUsesDefaults() {
		InputOptions options = parser.parse(new String[0], 10);
		assertTrue(options.inputPath().isEmpty());
		assertEquals(10, options.topN());
	}

	@Test
	void singleNumberArgIsTopN() {
		InputOptions options = parser.parse(new String[]{"5"}, 10);
		assertTrue(options.inputPath().isEmpty());
		assertEquals(5, options.topN());
	}

	@Test
	void singleNonNumberArgIsPath() {
		InputOptions options = parser.parse(new String[]{"input.txt"}, 10);
		assertEquals(Path.of("input.txt"), options.inputPath().orElseThrow());
		assertEquals(10, options.topN());
	}

	@Test
	void fileAndTopNArgsAreParsed() {
		InputOptions options = parser.parse(new String[]{"emails.txt", "7"}, 10);
		assertEquals(Path.of("emails.txt"), options.inputPath().orElseThrow());
		assertEquals(7, options.topN());
	}

	@Test
	void invalidTopNFallsBack() {
		InputOptions options = parser.parse(new String[]{"emails.txt", "-1"}, 10);
		assertEquals(Path.of("emails.txt"), options.inputPath().orElseThrow());
		assertEquals(10, options.topN());
	}

	@Test
	void nullArgsUsesDefaults() {
		InputOptions options = parser.parse(null, 10);
		assertTrue(options.inputPath().isEmpty());
		assertEquals(10, options.topN());
	}

	@Test
	void tooManyArgsThrows() {
		assertThrows(IllegalArgumentException.class,
			() -> parser.parse(new String[]{"a.txt", "5", "extra"}, 10));
	}
}
