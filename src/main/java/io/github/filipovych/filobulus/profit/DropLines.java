package io.github.filipovych.filobulus.profit;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// the chat lines that say a drop the moment it happens, long before the sack message adds it up
// "PRISTINE! You found ✎ Flawed Ruby Gemstone x12!" and "COMPACT! You found an Enchanted Mithril!"
public final class DropLines {
	public record Drop(String name, long amount) {
	}

	private static final Pattern PRISTINE = Pattern.compile("^PRISTINE! You found (.+) x(\\d[\\d,]{0,9})!$");
	private static final Pattern COMPACT = Pattern.compile("^COMPACT! You found an? (.+)!$");
	// gemstones come with a small icon in front of their name
	private static final Pattern ICON = Pattern.compile("^[^A-Za-z0-9]+");

	private DropLines() {
	}

	// one chat line with its colour codes stripped
	public static Optional<Drop> read(String line) {
		if (line == null) {
			return Optional.empty();
		}
		String text = line.strip();
		if (text.startsWith("PRISTINE!")) {
			Matcher matcher = PRISTINE.matcher(text);
			return matcher.matches() ? drop(matcher.group(1), Long.parseLong(matcher.group(2).replace(",", ""))) : Optional.empty();
		}
		if (text.startsWith("COMPACT!")) {
			Matcher matcher = COMPACT.matcher(text);
			return matcher.matches() ? drop(matcher.group(1), 1) : Optional.empty();
		}
		return Optional.empty();
	}

	private static Optional<Drop> drop(String name, long amount) {
		String plain = ICON.matcher(name).replaceFirst("").strip();
		return plain.isEmpty() || amount <= 0 ? Optional.empty() : Optional.of(new Drop(plain, amount));
	}
}
