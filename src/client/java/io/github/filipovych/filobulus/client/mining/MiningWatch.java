package io.github.filipovych.filobulus.client.mining;

import io.github.filipovych.filobulus.client.FilobulusClient;
import io.github.filipovych.filobulus.client.Guard;
import io.github.filipovych.filobulus.client.config.FilobulusConfig;
import io.github.filipovych.filobulus.client.detect.GameText;
import io.github.filipovych.filobulus.detect.LocationParser;
import io.github.filipovych.filobulus.mining.ColdRate;
import io.github.filipovych.filobulus.mining.MiningText;
import io.github.filipovych.filobulus.route.Location.Area;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

// what the game shows about mining as text: pity, cold and the profile id
// the tab list and sidebar are read once a second and only in the tunnels and shafts
// it only reads, nothing is sent
public final class MiningWatch {
	private static final int INTERVAL = 20;

	private final ColdRate cold = new ColdRate();
	private int ticks;
	private Optional<MiningText.Pity> pity = Optional.empty();
	private ClientLevel level;

	public void register() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay && FilobulusConfig.enabled) {
				Guard.run("mining chat", () -> {
					for (String line : LocationParser.stripColor(message.getString()).split("\n")) {
						chat(line.strip());
					}
				});
			}
		});
	}

	private void chat(String line) {
		MiningText.profileId(line).ifPresent(id -> FilobulusClient.profit().profile(id));
	}

	public void tick(Minecraft minecraft) {
		if (minecraft.level != level) {
			level = minecraft.level;
			cold.clear();
		}
		boolean here = FilobulusConfig.enabled && minecraft.player != null
				&& FilobulusClient.tracker().location().area() != Area.ELSEWHERE;
		if (!here || ticks++ % INTERVAL != 0) {
			return;
		}
		List<String> tab = GameText.tabLines(minecraft);
		pity = MiningText.pity(tab).or(() -> pity);
		long now = System.currentTimeMillis();
		MiningText.cold(GameText.sidebarLines(minecraft)).ifPresent(value -> cold.read(value, now));
	}

	public Optional<MiningText.Pity> pity() {
		return pity;
	}

	public ColdRate cold() {
		return cold;
	}
}
