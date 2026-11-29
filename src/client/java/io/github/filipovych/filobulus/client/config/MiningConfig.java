package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;

@Category("mining")
@ConfigInfo(title = "Mining", description = "Cold and pity on the mining panel.", icon = "pickaxe")
public final class MiningConfig {
	@ConfigEntry(id = "cold", translation = "filobulus.config.mining.cold")
	@Comment("Show your cold on the mining panel, with the time left until 100.")
	public static boolean cold = true;

	@ConfigEntry(id = "pity", translation = "filobulus.config.mining.pity")
	@Comment("Show the mineshaft pity on the mining panel. Needs the Pity widget in /tab.")
	public static boolean pity = true;

	private MiningConfig() {
	}
}
