# Top-N Email Domains

Reads one email address per line and prints the top N most frequent domains with counts.

## Quick Summary

- Input: one email address per line (from a file or stdin).
- Output: `domain count` sorted by count desc, then domain asc.
- Default N: 10 when not provided.

## Email Validation Rules (Intentional Scope)

This project uses a simple, predictable validator tuned for domain counting, not full RFC 5322 compliance.

Accepted format:
- Exactly one `@` character.
- No whitespace anywhere.
- Local part: letters, digits, `.`, `_`, `-`, `+`; no leading/trailing `.` and no `..`.
- Domain: at least two labels separated by `.`; letters, digits, `-`; no leading/trailing `.` or `-`; no `..`.
- Trailing whitespace and `;` or `:` are stripped before validation.

Examples:
- Valid: `User@GMAIL.com`, `user+tag@gmail.com`, `user@gmail.com;`
- Invalid: `a@ gmail.com`, `a@@gmail.com`, `user@gmail..com`, `.a@gmail.com`

## Build

```bash
mvn -q -DskipTests package
```

## Run

Shaded jar (includes dependencies):

```bash
java -jar target/find-top-domains-1.0-SNAPSHOT-shaded.jar emails.txt
```

Read from stdin (default top 10):

```bash
cat emails.txt | java -jar target/find-top-domains-1.0-SNAPSHOT-shaded.jar
```

Read from a file path with custom N:

```bash
java -jar target/find-top-domains-1.0-SNAPSHOT-shaded.jar emails.txt 5
```

Provide only N to read from stdin:

```bash
cat emails.txt | java -jar target/find-top-domains-1.0-SNAPSHOT-shaded.jar 5
```

## Tests

```bash
mvn test
```

## Algorithm

1. Read each line.
2. Extract and validate the domain.
3. Count occurrences in a map.
4. Sort entries by count desc, then domain asc.
5. Print the top N entries.

Time complexity: `O(L + D log D)` where `L` is total input length and `D` is number of unique domains.
Space complexity: `O(D)`.

## Output

Each line contains a domain and its count, ordered by frequency descending, then domain ascending for ties:

```
gmail.com 3
yahoo.com 2
outlook.com 1
```

## Debug In IntelliJ IDEA

1. Open `src/main/java/no/kahoot/Main.java`.
2. Add breakpoints in `main` or `printTopDomains`.
3. Right-click the file and choose **Debug 'Main.main()'**.

To pass arguments, set a run configuration:

1. **Run | Edit Configurations...**
2. Click **+** and choose **Application**.
3. **Main class**: `no.kahoot.Main`
4. **Program arguments**: `emails.txt` or `emails.txt 5`

For stdin input during debug, paste emails into the Run/Debug console and finish input with EOF:
- Windows: `Ctrl+Z` then Enter
- macOS/Linux: `Ctrl+D`
