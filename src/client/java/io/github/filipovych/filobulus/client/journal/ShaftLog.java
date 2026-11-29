package io.github.filipovych.filobulus.client.journal;

import io.github.filipovych.filobulus.alert.ShaftPortal;
import io.github.filipovych.filobulus.client.FilobulusClient;
import io.github.filipovych.filobulus.client.config.FilobulusConfig;
import io.github.filipovych.filobulus.client.Guard;
import io.github.filipovych.filobulus.client.config.CorpsesConfig;
import io.github.filipovych.filobulus.client.config.JournalConfig;
import io.github.filipovych.filobulus.client.detect.GameText;
import io.github.filipovych.filobulus.corpse.CorpseTabReader;
import io.github.filipovych.filobulus.corpse.CorpseType;
import io.github.filipovych.filobulus.detect.LocationParser;
import io.github.filipovych.filobulus.journal.ShaftJoin;
import io.github.filipovych.filobulus.journal.ShaftVisit;
import io.github.filipovych.filobulus.journal.VisitTracker;
import io.github.filipovych.filobulus.journal.WarpFee;
import io.github.filipovych.filobulus.route.Location;
import io.github.filipovych.filobulus.route.Location.Area;
import io.github.filipovych.filobulus.shaft.ShaftType;
import java.util.List;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;

// runs every client tick after the route tracker and writes every shaft we are in to the journal
public final class ShaftLog {
	private final JournalStore store;
	private static final int CORPSE_INTERVAL = 20;
	private static final long ANNOUNCE_MILLIS = 15_000;

	private final VisitTracker visits = new VisitTracker();
	private final ShaftJoin join = new ShaftJoin();
	private final WarpFee fee = new WarpFee();
	private int ticks;
	private long minedWrittenAt;
	private static final long MINED_WRITE_MILLIS = 60_000;

	public ShaftLog(JournalStore store) {
		this.store = store;
	}

	// only the one who found a shaft gets the portal line, so it tells our shafts from joined ones
	public void register() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> Guard.run("shaft log chat", () -> {
			if (overlay || !FilobulusConfig.enabled) {
				return;
			}
			String line = LocationParser.stripColor(message.getString());
			if (ShaftPortal.spawned(line)) {
				join.portal(System.currentTimeMillis());
			} else if (ShaftPortal.warped(line)) {
				join.warp(System.currentTimeMillis());
			} else if (ShaftPortal.entrant(line).filter(Minecraft.getInstance().getUser().getName()::equalsIgnoreCase).isPresent()) {
				cameIn(System.currentTimeMillis());
			}
		}));
	}

	// the shaft announced us coming in, so it was open before us
	// the line can come a moment before or after the tab list says mineshaft
	private void cameIn(long now) {
		ShaftVisit open = visits.open();
		if (open != null && now - open.enteredAt() <= ANNOUNCE_MILLIS) {
			write(visits.joined());
		} else {
			join.warp(now);
		}
	}

	// when the last portal line was read, 0 for never, for /filo debug
	public long portalSeenAt() {
		return join.portalSeenAt();
	}

	public void tick(Minecraft minecraft) {
		Location location = FilobulusClient.tracker().location();
		boolean inside = JournalConfig.journal && location.area() == Area.MINESHAFT;
		String code = location.shaft().map(ShaftType::code).orElse("");
		ShaftVisit before = visits.open();
		long now = System.currentTimeMillis();
		write(visits.update(inside, code, minecraft.level, now));
		if (join.entered(before, visits.open(), now)) {
			write(visits.joined());
		}
		if (before != null && visits.open() == null) {
			// we are out, the card says how it went
			RecapHud.show(before.enteredAt());
		}
		// the corpse lines of the tab list say how many the shaft has and which ones we opened
		if (inside && ticks++ % CORPSE_INTERVAL == 0) {
			write(visits.corpses(CorpseTabReader.read(GameText.tabLines(minecraft))));
		}
	}

	// a corpse was opened in the shaft we are in, coins is its loot with the key taken off
	public void looted(CorpseType type, long coins) {
		write(visits.looted(type, coins));
	}

	// what comes off the loot of a corpse just opened, a paid warp to a vanguard shaft is taken off once
	public long warpFee(CorpseType type) {
		return fee.take(visits.open(), type, CorpsesConfig.vanguardWarpCost);
	}

	// what was mined in the shaft we are in is worth this much so far
	// it changes with every sack message, the file gets it once a minute and when the shaft is left
	public void mined(long coins) {
		long now = System.currentTimeMillis();
		List<ShaftVisit> changed = visits.mined(coins, now);
		if (changed.isEmpty()) {
			return;
		}
		if (visits.open() == null || now - minedWrittenAt >= MINED_WRITE_MILLIS) {
			minedWrittenAt = now;
			write(changed);
		} else {
			changed.forEach(store::keep);
		}
	}

	// the shaft we left last, null before the first one
	public ShaftVisit last() {
		return visits.last();
	}

	// the route of this shaft was finished in that time
	public void ran(long runMillis) {
		write(visits.ran(runMillis));
	}

	// the game is closing, the shaft we are in gets its time now
	public void close() {
		write(visits.update(false, "", null, System.currentTimeMillis()));
	}

	// the shaft we are in, null outside of one
	public ShaftVisit open() {
		return visits.open();
	}

	private void write(List<ShaftVisit> changed) {
		changed.forEach(store::record);
	}
}
