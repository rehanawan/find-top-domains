package no.kahoot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class DomainCounterTest {

	private final DomainCounter counter = new DomainCounter();

	@Test
	void extractDomainHandlesWhitespaceAndCase() {
		assertEquals("gmail.com", counter.extractDomain("  User@GMAIL.com ").orElseThrow());
		assertEquals("gmail.com", counter.extractDomain("user@gmail.com;   ").orElseThrow());
		assertEquals("gmail.com", counter.extractDomain("user@gmail.com: ").orElseThrow());
	}

	@Test
	void extractDomainRejectsInvalidLines() {
		assertTrue(counter.extractDomain("").isEmpty());
		assertTrue(counter.extractDomain("no-at-sign").isEmpty());
		assertTrue(counter.extractDomain("missing@").isEmpty());
		assertTrue(counter.extractDomain("a@@gmail.com").isEmpty());
		assertTrue(counter.extractDomain("a@ gmail.com").isEmpty());
		assertTrue(counter.extractDomain("a@gmail..com").isEmpty());
		assertTrue(counter.extractDomain(".a@gmail.com").isEmpty());
		assertTrue(counter.extractDomain("a@-gmail.com").isEmpty());
		assertTrue(counter.extractDomain("user@gmail.com;bad").isEmpty());
	}

	@Test
	void countDomainsAggregatesAndSortsTopN() throws Exception {
		String input = String.join("\n",
			"a@gmail.com",
			"b@gmail.com",
			"c@yahoo.com",
			"d@gmail.com",
			"e@outlook.com",
			"f@yahoo.com");
		BufferedReader reader = new BufferedReader(new StringReader(input));
		Map<String, Integer> counts = counter.countDomains(reader);

		assertEquals(3, counts.get("gmail.com"));
		assertEquals(2, counts.get("yahoo.com"));
		assertEquals(1, counts.get("outlook.com"));

		List<Map.Entry<String, Integer>> top2 = counter.topN(counts, 2);
		assertEquals("gmail.com", top2.get(0).getKey());
		assertEquals(3, top2.get(0).getValue());
		assertEquals("yahoo.com", top2.get(1).getKey());
		assertEquals(2, top2.get(1).getValue());
	}

	@Test
	void topNSortsTiesByDomain() {
		Map<String, Integer> counts = Map.of(
			"b.com", 2,
			"a.com", 2,
			"c.com", 1);
		List<Map.Entry<String, Integer>> top = counter.topN(counts, 2);
		assertEquals("a.com", top.get(0).getKey());
		assertEquals("b.com", top.get(1).getKey());
	}

	@Test
	void extractDomainHandlesNull() {
		assertTrue(counter.extractDomain(null).isEmpty());
	}


	@Test
	void topNWithZeroReturnsEmptyList() {
		Map<String, Integer> counts = Map.of("a.com", 1);
		List<Map.Entry<String, Integer>> top = counter.topN(counts, 0);
		assertEquals(0, top.size());
	}
}
