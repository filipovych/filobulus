package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;

@Category("alerts")
@ConfigInfo(title = "Alerts", description = "Big text alerts. Sounds are on the Sounds page.", icon = "bell")
public final class AlertsConfig {
	@ConfigEntry(id = "alerts", translation = "filobulus.config.alerts.alerts")
	@Comment("Turns every alert below on or off.")
	public static boolean alerts = true;

	@ConfigEntry(id = "shaftType", translation = "filobulus.config.alerts.shaftType")
	@Comment("Show the shaft type when you enter a mineshaft. Jasper stays longer and plays a sound.")
	public static boolean shaftType = true;

	@ConfigEntry(id = "jasperMoment", translation = "filobulus.config.alerts.jasperMoment")
	@Comment("A snow effect around the screen edges when you enter a jasper shaft. Bigger after 30 or more shafts without jasper. Needs the shaft type alert.")
	public static boolean jasperMoment = true;

	@ConfigEntry(id = "wisp", translation = "filobulus.config.alerts.wisp")
	@Comment("Warn when your Will-o'-wisp has 10 seconds left and when it is gone. /filo wisp starts the timer by hand.")
	public static boolean wisp = true;

	@ConfigEntry(id = "newBest", translation = "filobulus.config.alerts.newBest")
	@Comment("Alert on a new best time for a shaft route.")
	public static boolean newBest = true;

	@ConfigEntry(id = "coldPotion", translation = "filobulus.config.alerts.coldPotion")
	@Comment("In a jasper shaft, warn when Cold Resistance is missing or has 30 seconds left. Needs the Active Effects widget in /tab, or open /effects once.")
	public static boolean coldPotion = true;

	@ConfigEntry(id = "portal", translation = "filobulus.config.alerts.portal")
	@Comment("Warn 5 seconds before the portal of a shaft you spawned closes.")
	public static boolean portal = true;

	private AlertsConfig() {
	}
}
