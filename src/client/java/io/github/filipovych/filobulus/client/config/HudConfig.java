package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import io.github.filipovych.filobulus.hud.HudAnchor;

@Category("hud")
@ConfigInfo(title = "HUD", description = "Panels on screen. Move them with /filo hud.", icon = "layout-dashboard")
public final class HudConfig {
	@ConfigEntry(id = "routeHud", translation = "filobulus.config.hud.routeHud")
	@Comment("In a mineshaft: its type, the current route stop and the time inside. In the Glacite Tunnels: shafts, pity and cold.")
	public static boolean routeHud = true;

	@ConfigEntry(id = "panel", translation = "filobulus.config.hud.panel")
	@Comment("Dark background behind HUD text.")
	public static boolean panel = false;

	@ConfigEntry(id = "splits", translation = "filobulus.config.hud.splits")
	@Comment("Time shaft routes from first to last stop and compare with your best.")
	public static boolean splits = true;

	@ConfigEntry(id = "sessionHud", translation = "filobulus.config.hud.sessionHud")
	@Comment("Show shafts entered this session and shafts since your last jasper on the mining panel.")
	public static boolean sessionHud = true;

	// where the route hud sits, changed by dragging it in /filo hud and not shown in the settings
	@ConfigEntry(id = "routeHudAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor routeHudAnchorX = HudAnchor.START;

	@ConfigEntry(id = "routeHudX")
	@ConfigOption.Hidden
	public static int routeHudX = 4;

	@ConfigEntry(id = "routeHudAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor routeHudAnchorY = HudAnchor.CENTRE;

	@ConfigEntry(id = "routeHudY")
	@ConfigOption.Hidden
	public static int routeHudY = 0;

	@ConfigEntry(id = "routeHudScale")
	@ConfigOption.Hidden
	public static float routeHudScale = 1f;

	// and for the alerts
	@ConfigEntry(id = "alertsAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor alertsAnchorX = HudAnchor.CENTRE;

	@ConfigEntry(id = "alertsX")
	@ConfigOption.Hidden
	public static int alertsX = 0;

	@ConfigEntry(id = "alertsAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor alertsAnchorY = HudAnchor.CENTRE;

	@ConfigEntry(id = "alertsY")
	@ConfigOption.Hidden
	public static int alertsY = -48;

	@ConfigEntry(id = "alertsScale")
	@ConfigOption.Hidden
	public static float alertsScale = 1f;

	// and for the corpse reveal
	@ConfigEntry(id = "crackAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor crackAnchorX = HudAnchor.CENTRE;

	@ConfigEntry(id = "crackX")
	@ConfigOption.Hidden
	public static int crackX = 0;

	@ConfigEntry(id = "crackAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor crackAnchorY = HudAnchor.START;

	@ConfigEntry(id = "crackY")
	@ConfigOption.Hidden
	public static int crackY = 4;

	@ConfigEntry(id = "crackScale")
	@ConfigOption.Hidden
	public static float crackScale = 1f;

	// and for the profit tracker
	@ConfigEntry(id = "profitAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor profitAnchorX = HudAnchor.END;

	@ConfigEntry(id = "profitX")
	@ConfigOption.Hidden
	public static int profitX = -4;

	@ConfigEntry(id = "profitAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor profitAnchorY = HudAnchor.START;

	@ConfigEntry(id = "profitY")
	@ConfigOption.Hidden
	public static int profitY = 40;

	@ConfigEntry(id = "profitScale")
	@ConfigOption.Hidden
	public static float profitScale = 1f;

	// and for the shaft recap
	@ConfigEntry(id = "recapAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor recapAnchorX = HudAnchor.CENTRE;

	@ConfigEntry(id = "recapX")
	@ConfigOption.Hidden
	public static int recapX = 0;

	@ConfigEntry(id = "recapAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor recapAnchorY = HudAnchor.START;

	@ConfigEntry(id = "recapY")
	@ConfigOption.Hidden
	public static int recapY = 4;

	@ConfigEntry(id = "recapScale")
	@ConfigOption.Hidden
	public static float recapScale = 1f;

	// and for the jasper moment
	@ConfigEntry(id = "jasperAnchorX")
	@ConfigOption.Hidden
	public static HudAnchor jasperAnchorX = HudAnchor.CENTRE;

	@ConfigEntry(id = "jasperX")
	@ConfigOption.Hidden
	public static int jasperX = 0;

	@ConfigEntry(id = "jasperAnchorY")
	@ConfigOption.Hidden
	public static HudAnchor jasperAnchorY = HudAnchor.CENTRE;

	@ConfigEntry(id = "jasperY")
	@ConfigOption.Hidden
	public static int jasperY = -56;

	@ConfigEntry(id = "jasperScale")
	@ConfigOption.Hidden
	public static float jasperScale = 1f;

	private HudConfig() {
	}
}
