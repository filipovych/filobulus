package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.Config;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;

// resourceful config builds the screen from these, entries must be public static and not final
@Config(value = "filobulus", categories = {RoutesConfig.class, HudConfig.class, AlertsConfig.class, SoundsConfig.class, JournalConfig.class, CorpsesConfig.class, TrackerConfig.class, MiningConfig.class})
@ConfigInfo(
		title = "Filobulus",
		description = "Glacite Tunnels and Mineshafts.",
		icon = "pickaxe",
		links = {@ConfigInfo.Link(value = "https://github.com/filipovych/filobulus", icon = "github", text = "GitHub")})
public final class FilobulusConfig {
	@ConfigEntry(id = "enabled", translation = "filobulus.config.enabled")
	@Comment("Turns the whole mod on or off.")
	public static boolean enabled = true;

	@ConfigEntry(id = "setupHints", translation = "filobulus.config.setupHints")
	@Comment("Say once in chat when something the mod reads is switched off: chat, the Area or Frozen Corpses tab widget, sack notifications.")
	public static boolean setupHints = true;

	private FilobulusConfig() {
	}
}
