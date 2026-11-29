package io.github.filipovych.filobulus.alert;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// the portal of a shaft we spawned stays for 30 seconds, this counts them down
// the chat line is the one skyhanni matches on, colour codes stripped
// matched loosely: other mods add to the line, skyhanni puts the pity behind it, and a missed line makes our own shaft look joined
// a colon before it means a player typed it
public final class ShaftPortal {
	private static final Pattern SPAWNED = Pattern.compile("[^:]*You found a [^:]*shaft[^:]*portal", Pattern.CASE_INSENSITIVE);
	// what hypixel says to a party member the leader pulled over
	private static final Pattern WARPED = Pattern.compile("[^:]*summoned you to their server", Pattern.CASE_INSENSITIVE);
	public static final long OPEN_MILLIS = 30_000;

	public enum Event {
		NONE,
		CLOSING,
		CLOSED
	}

	private long spawnedAt;
	private boolean warned;

	public static boolean spawned(String line) {
		return line != null && SPAWNED.matcher(line).lookingAt();
	}

	// " ⛏ Name entered the mineshaft!", said in a shaft that is already open when someone comes in
	// the finder gets no such line for themselves, so our own name in it means the shaft is someone else's
	// the sign in front is not counted on, it may differ or be missing, a rank may stand before the name
	private static final Pattern ENTRANT = Pattern.compile("[^\\w:\\[]*(?:\\[[^\\]:]+\\] )?(\\w{1,16}) entered the mineshaft!\\s*");

	public static Optional<String> entrant(String line) {
		if (line == null) {
			return Optional.empty();
		}
		Matcher matcher = ENTRANT.matcher(line);
		return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
	}

	// the party leader warped us to where they are
	public static boolean warped(String line) {
		return line != null && WARPED.matcher(line).lookingAt();
	}

	public void spawn(long now) {
		spawnedAt = now;
		warned = false;
	}

	// we went in, or the world changed
	public void clear() {
		spawnedAt = 0;
	}

	public boolean open() {
		return spawnedAt > 0;
	}

	public long left(long now) {
		return spawnedAt == 0 ? 0 : Math.max(0, spawnedAt + OPEN_MILLIS - now);
	}

	// lead is how long before the end the warning comes, each event is given once
	public Event poll(long now, long lead) {
		if (spawnedAt == 0) {
			return Event.NONE;
		}
		long left = left(now);
		if (left == 0) {
			spawnedAt = 0;
			return Event.CLOSED;
		}
		if (!warned && left <= lead) {
			warned = true;
			return Event.CLOSING;
		}
		return Event.NONE;
	}
}
