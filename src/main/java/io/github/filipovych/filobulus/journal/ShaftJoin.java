package io.github.filipovych.filobulus.journal;

// tells a shaft we found from one we joined, a party shaft or a paid warp
// only the finder gets the portal line in chat, and a party member the leader pulls in gets the warp line
// no portal line alone is not enough: until one was read this session we can not know that the line gets through to us,
// and then every shaft of a solo player would look joined
public final class ShaftJoin {
	// the portal stays 30 seconds, this leaves room for a slow walk and a lag spike
	public static final long PORTAL_MILLIS = 120_000;

	private long portalAt;
	private long warpAt;
	// when the last portal line was read, 0 for never, it is not used up by a shaft
	private long portalSeenAt;

	// the portal line was in chat
	public void portal(long now) {
		portalAt = now;
		portalSeenAt = now;
	}

	// the party leader warped us over
	public void warp(long now) {
		warpAt = now;
	}

	public long portalSeenAt() {
		return portalSeenAt;
	}

	// after a tick of the visit tracker, true when open is a new shaft that someone else found
	// a visit taken up again after a disconnect is not new, it keeps what it was
	public boolean entered(ShaftVisit before, ShaftVisit open, long now) {
		boolean fresh = open != null && open.enteredAt() == now && (before == null || before.enteredAt() != now);
		return fresh && joined(now);
	}

	// a new shaft was entered, one portal line or warp only ever counts for one shaft
	public boolean joined(long now) {
		boolean found = recent(portalAt, now);
		boolean warped = recent(warpAt, now);
		// when both are there the later one says how we got in
		boolean joined = warped && found ? warpAt > portalAt : warped || !found && portalSeenAt > 0;
		portalAt = 0;
		warpAt = 0;
		return joined;
	}

	private static boolean recent(long at, long now) {
		return at > 0 && now >= at && now - at <= PORTAL_MILLIS;
	}
}
