package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import io.github.filipovych.filobulus.hud.HudAnchor;

@Category("mining")
@ConfigInfo(title = "Mining", description = "Breakpoints, cold and pity. Most of it reads tab list widgets, switch them on in /tab.", icon = "pickaxe")
public final class MiningConfig {
	@ConfigEntry(id = "breakpoints", translation = "filobulus.config.mining.breakpoints")
	@Comment("Ticks to break the block you look at (or the shaft's gemstone) at your mining speed, and the speed the next breakpoint needs. Needs Mining Speed on the Stats widget in /tab.")
	public static boolean breakpoints = true;

	@ConfigEntry(id = "msbBonus", translation = "filobulus.config.mining.msbBonus")
	@Comment("Your Mining Speed Boost in percent, used for the \"With MSB\" row.")
	@ConfigOption.Range(min = 100, max = 400)
	@ConfigOption.Slider
	public static int msbBonus = 200;

	@ConfigEntry(id = "cold", translation = "filobulus.config.mining.cold")
	@Comment("Show your cold on the mining panel, with the time left until 100.")
	public static boolean cold = true;

	@ConfigEntry(id = "pity", translation = "filobulus.config.mining.pity")
	@Comment("Show the mineshaft pity on the mining panel. Needs the Pity widget in /tab.")
	public static boolean pity = true;

	// where the panels of this page sit, changed in /filo hud
	@ConfigEntry(id = "breakHudAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor breakHudAnchorX = HudAnchor.END;

	@ConfigEntry(id = "breakHudX")
	@ConfigOption.Hidden
	public static int breakHudX = -4;

	@ConfigEntry(id = "breakHudAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor breakHudAnchorY = HudAnchor.CENTRE;

	@ConfigEntry(id = "breakHudY")
	@ConfigOption.Hidden
	public static int breakHudY = 30;

	@ConfigEntry(id = "breakHudScale")
	@ConfigOption.Hidden
	public static float breakHudScale = 1f;

	private MiningConfig() {
	}
}
