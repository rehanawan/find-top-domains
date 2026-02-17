package no.kahoot.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service for counting and ranking email domains.
 * <p>
 * Provides functionality to extract domains from email addresses with validation, count their
 * occurrences, and retrieve the top N domains by frequency.
 */
public class DomainCounter {

	private static final Logger LOGGER = LoggerFactory.getLogger(DomainCounter.class);

	/**
	 * Reads email addresses from a BufferedReader and counts domain occurrences.
	 * <p>
	 * Skips blank lines and invalid emails, logging a summary of skipped entries.
	 *
	 * @param reader The BufferedReader providing email addresses, one per line.
	 * @return A map of domain names to their occurrence counts.
	 * @throws IOException If an I/O error occurs during reading.
	 */
	public Map<String, Integer> countDomains(BufferedReader reader) throws IOException {
		Map<String, Integer> counts = new HashMap<>();
		int invalidCount = 0;
		String line;
		while ((line = reader.readLine()) != null) {
			if (line.isBlank()) {
				continue;
			}
			Optional<String> domain = extractDomain(line);
			if (domain.isPresent()) {
				counts.merge(domain.get(), 1, Integer::sum);
			} else {
				invalidCount++;
			}
		}
		if (invalidCount > 0) {
			LOGGER.warn("Skipped {} invalid email input(s)", invalidCount);
		}
		return counts;
	}

	/**
	 * Extracts and validates a domain from an email address string.
	 * <p>
	 * Performs validation of email format including checks for whitespace, valid local part, and
	 * valid domain structure. Returns an empty Optional if the email is invalid or null.
	 *
	 * @param line The email address string to parse.
	 * @return An Optional containing the normalized (lowercased) domain, or empty if invalid.
	 */
	public Optional<String> extractDomain(String line) {
		if (line == null) {
			return Optional.empty();
		}
		String trimmed = stripTrailingJunk(line);
		if (trimmed.isEmpty() || hasWhitespace(trimmed)) {
			return Optional.empty();
		}
		int atIndex = trimmed.indexOf('@');
		if (atIndex < 1 || atIndex != trimmed.lastIndexOf('@')) {
			return Optional.empty();
		}
		String local = trimmed.substring(0, atIndex);
		String domain = trimmed.substring(atIndex + 1).toLowerCase(Locale.ROOT);
		if (!isValidLocal(local) || !isValidDomain(domain)) {
			return Optional.empty();
		}
		return Optional.of(domain);
	}

	/**
	 * Removes trailing whitespace and common junk characters from the input string.
	 * <p>
	 * Junk characters removed: whitespace, semicolon (;), colon (:).
	 *
	 * @param value The input string to sanitize. May be null.
	 * @return The sanitized string with trailing junk removed, or empty string if null.
	 */
	private String stripTrailingJunk(String value) {
		if (value == null) {
			return "";
		}
		String trimmed = value.trim();
		int end = trimmed.length();
		while (end > 0) {
			char ch = trimmed.charAt(end - 1);
			if (Character.isWhitespace(ch) || ch == ';' || ch == ':') {
				end--;
				continue;
			}
			break;
		}
		return trimmed.substring(0, end);
	}

	/**
	 * Checks if the given string contains any whitespace characters.
	 *
	 * @param value The string to check.
	 * @return true if the string contains any whitespace, false otherwise.
	 */
	private boolean hasWhitespace(String value) {
		for (int i = 0; i < value.length(); i++) {
			if (Character.isWhitespace(value.charAt(i))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Validates the local part of an email address (before the @ symbol).
	 * <p>
	 * Allowed characters: letters, digits, '.', '_', '-', '+'. Rejects if empty, starts/ends with
	 * '.', or contains consecutive dots.
	 *
	 * @param local The local part of the email address.
	 * @return true if the local part is valid, false otherwise.
	 */
	private boolean isValidLocal(String local) {
		if (local.isEmpty()) {
			return false;
		}
		if (local.startsWith(".") || local.endsWith(".")) {
			return false;
		}
		if (local.contains("..")) {
			return false;
		}
		for (int i = 0; i < local.length(); i++) {
			char ch = local.charAt(i);
			if (!(Character.isLetterOrDigit(ch) || ch == '.' || ch == '_' || ch == '-'
				|| ch == '+')) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Validates the domain part of an email address (after the @ symbol).
	 * <p>
	 * Requirements: - At least two labels separated by '.' (e.g., 'gmail.com'). - Each label
	 * contains only letters, digits, and hyphens. - No label starts or ends with a hyphen. - No
	 * leading/trailing dots or consecutive dots.
	 *
	 * @param domain The domain part of the email address.
	 * @return true if the domain is valid, false otherwise.
	 */
	private boolean isValidDomain(String domain) {
		if (domain.isEmpty() || domain.startsWith(".") || domain.endsWith(".")) {
			return false;
		}
		if (domain.contains("..")) {
			return false;
		}
		String[] labels = domain.split("\\.");
		if (labels.length < 2) {
			return false;
		}
		for (String label : labels) {
			if (label.isEmpty()) {
				return false;
			}
			if (label.startsWith("-") || label.endsWith("-")) {
				return false;
			}
			for (int i = 0; i < label.length(); i++) {
				char ch = label.charAt(i);
				if (!(Character.isLetterOrDigit(ch) || ch == '-')) {
					return false;
				}
			}
		}
		return true;
	}

	/**
	 * Retrieves the top N domain entries sorted by count (descending) and domain name (ascending).
	 * <p>
	 * Sorting order: 1. Count in descending order (most frequent first). 2. Domain name in
	 * ascending order (alphabetically for ties).
	 *
	 * @param counts A map of domains to their occurrence counts.
	 * @param n      The number of top entries to return. Must be non-negative.
	 * @return A list of the top N entries. Returns full list if size is less than or equal to n.
	 * @throws IllegalArgumentException if n is negative.
	 */
	public List<Map.Entry<String, Integer>> topN(Map<String, Integer> counts, int n) {
		if (n < 0) {
			throw new IllegalArgumentException("n must be non-negative");
		}
		List<Map.Entry<String, Integer>> entries = new ArrayList<>(counts.entrySet());
		entries.sort(Comparator
			.<Map.Entry<String, Integer>>comparingInt(Map.Entry::getValue)
			.reversed()
			.thenComparing(Map.Entry::getKey));
		if (entries.size() <= n) {
			return entries;
		}
		return new ArrayList<>(entries.subList(0, n));
	}


}
