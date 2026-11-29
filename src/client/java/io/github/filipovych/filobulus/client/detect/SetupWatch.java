package io.github.filipovych.filobulus.client.detect;

import io.github.filipovych.filobulus.client.FilobulusClient;
import io.github.filipovych.filobulus.client.Guard;
import io.github.filipovych.filobulus.client.alert.Alerts;
import io.github.filipovych.filobulus.client.compat.GameCompat;
import io.github.filipovych.filobulus.client.config.FilobulusConfig;
import io.github.filipovych.filobulus.corpse.CorpseTabReader;
import io.github.filipovych.filobulus.detect.LocationParser;
import io.github.filipovych.filobulus.detect.SetupCheck;
import io.github.filipovych.filobulus.detect.SetupCheck.Problem;
import io.github.filipovych.filobulus.profit.DropLines;
import io.github.filipovych.filobulus.profit.SackReader;
import io.github.filipovych.filobulus.route.Location.Area;
import java.util.List;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.ChatVisiblity;

// says once in chat when a setting the mod needs is off, it only looks at what the game shows
public final class SetupWatch {
	private static final int INTERVAL = 20;
	private static final String CORPSE_WIDGET = "Frozen Corpses";
	private static final int COLOR = 0xFF5555;

	private final SetupCheck check = new SetupCheck();
	private int ticks;

	public void register() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> Guard.run("setup chat", () -> {
			if (overlay || !FilobulusConfig.enabled) {
				return;
			}
			String line = LocationParser.stripColor(message.getString());
			if (SackReader.isSackLine(line)) {
				check.sacks();
			} else if (DropLines.read(line).isPresent()) {
				check.drop(System.currentTimeMillis());
			}
		}));
	}

	public void tick(Minecraft minecraft) {
		if (minecraft.player == null || !FilobulusConfig.enabled || !FilobulusConfig.setupHints || ticks++ % INTERVAL != 0) {
			return;
		}
		List<String> tab = GameText.tabLines(minecraft);
		boolean corpses = !CorpseTabReader.read(tab).isEmpty()
				|| tab.stream().anyMatch(line -> line.strip().startsWith(CORPSE_WIDGET));
		SetupCheck.Seen seen = new SetupCheck.Seen(
				minecraft.options.chatVisibility().get() == ChatVisiblity.HIDDEN,
				GameText.sidebarTitle(minecraft).contains("SKYBLOCK"),
				!FilobulusClient.tracker().areaName().isEmpty(),
				FilobulusClient.tracker().location().area() == Area.MINESHAFT,
				corpses);
		for (Problem problem : check.check(seen, System.currentTimeMillis())) {
			if (problem == Problem.CHAT) {
				// a chat line would not be seen
				Alerts.show("setup", "CHAT IS HIDDEN", "Filobulus needs Chat: Shown", COLOR, 5, Alerts.LONG, null);
			} else {
				GameCompat.say(minecraft, FilobulusClient.chatLine(problem.text()));
			}
		}
	}
}
