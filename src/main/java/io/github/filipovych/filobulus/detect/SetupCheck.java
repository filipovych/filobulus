package io.github.filipovych.filobulus.detect;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// spots a game or hypixel setting that leaves the mod blind, each one is told once per game start
// the mod can not read those settings, so it looks for what should be on screen and is not
public final class SetupCheck {
	public enum Problem {
		CHAT("Chat is hidden in the Minecraft chat settings. Set it to Shown, the profit tracker, the journal and the alerts read chat."),
		AREA("The tab list has no Area line. Switch the Area widget on in /widgets, the mod can not tell where you are without it."),
		CORPSES("The tab list shows no corpses. Switch the Frozen Corpses widget on in /widgets while you are in a mineshaft, the journal reads it."),
		SACKS("No [Sacks] message has come in. Switch Sack Notifications on in the Skyblock settings (Personal, Chat Feedback), the profit tracker counts from it.");

		private final String text;

		Problem(String text) {
			this.text = text;
		}

		public String text() {
			return text;
		}
	}

	// a warp leaves the tab list empty for a few seconds, that is not a missing widget
	public static final long WAIT_MILLIS = 15_000;
	// the sack message comes every 30 seconds while something goes in
	public static final long SACKS_WAIT_MILLIS = 120_000;

	// what the screen shows right now, corpses only means something inside a shaft
	public record Seen(boolean chatHidden, boolean skyblock, boolean area, boolean shaft, boolean corpses) {
	}

	private final Map<Problem, Long> since = new EnumMap<>(Problem.class);
	private final Set<Problem> told = EnumSet.noneOf(Problem.class);
	private long firstDropAt;
	private boolean sacksSeen;

	// a PRISTINE or COMPACT line, so something went into the sacks
	public void drop(long now) {
		if (firstDropAt == 0) {
			firstDropAt = now;
		}
	}

	public void sacks() {
		sacksSeen = true;
	}

	// the problems to tell now, a problem has to hold for a while without a break first
	public List<Problem> check(Seen seen, long now) {
		List<Problem> found = new ArrayList<>();
		hold(Problem.CHAT, seen.skyblock() && seen.chatHidden(), now, 0, found);
		hold(Problem.AREA, seen.skyblock() && !seen.area(), now, WAIT_MILLIS, found);
		hold(Problem.CORPSES, seen.shaft() && !seen.corpses(), now, WAIT_MILLIS, found);
		if (firstDropAt > 0 && !sacksSeen && now - firstDropAt >= SACKS_WAIT_MILLIS && told.add(Problem.SACKS)) {
			found.add(Problem.SACKS);
		}
		return found;
	}

	private void hold(Problem problem, boolean there, long now, long wait, List<Problem> found) {
		if (!there) {
			since.remove(problem);
			return;
		}
		long from = since.computeIfAbsent(problem, each -> now);
		if (now - from >= wait && told.add(problem)) {
			found.add(problem);
		}
	}
}
