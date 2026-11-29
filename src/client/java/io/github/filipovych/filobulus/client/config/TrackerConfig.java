package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;

@Category("tracker")
@ConfigInfo(title = "Profit tracker", description = "What you mined and what it sells for.", icon = "coins")
public final class TrackerConfig {
	public enum Price {
		INSTANT_SELL("Instant sell"),
		SELL_ORDER("Sell order"),
		NPC("NPC");

		private final String title;

		Price(String title) {
			this.title = title;
		}

		@Override
		public String toString() {
			return title;
		}
	}

	@ConfigEntry(id = "profit", translation = "filobulus.config.tracker.profit")
	@Comment("Track ores, gemstones and corpse loot on the mining islands. Kept between game starts until you reset it with /filo profit reset or the Reset button under the panel while an inventory is open.")
	public static boolean profit = true;

	@ConfigEntry(id = "price", translation = "filobulus.config.tracker.price")
	@Comment("Which price items are valued at.")
	public static Price price = Price.INSTANT_SELL;

	@ConfigEntry(id = "keyedCorpses", translation = "filobulus.config.tracker.keyedCorpses")
	@Comment("Count tungsten, umber and vanguard corpses, their loot with the key cost taken off. Off, only lapis corpses count, so a bad key does not pull Per hour down. The journal and the recap have every corpse either way.")
	public static boolean keyedCorpses = false;

	@ConfigEntry(id = "lines", translation = "filobulus.config.tracker.lines")
	@Comment("How many items to list, most valuable first. 0 shows only the total.")
	@ConfigOption.Range(min = 0, max = 15)
	@ConfigOption.Slider
	public static int lines = 6;

	@ConfigEntry(id = "pause", translation = "filobulus.config.tracker.pause")
	@Comment("Seconds without activity before the timer pauses, so breaks do not lower coins per hour. 10 to 60.")
	@ConfigOption.Range(min = 10, max = 60)
	public static int pause = 30;

	@ConfigEntry(id = "hideEmpty", translation = "filobulus.config.tracker.hideEmpty")
	@Comment("Hide the panel while it is empty.")
	public static boolean hideEmpty = false;

	private TrackerConfig() {
	}
}
