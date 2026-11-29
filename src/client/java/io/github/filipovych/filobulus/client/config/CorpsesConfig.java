package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;

@Category("corpses")
@ConfigInfo(title = "Corpses", description = "Corpse loot value against the key price.", icon = "skull")
public final class CorpsesConfig {
	@ConfigEntry(id = "reveal", translation = "filobulus.config.corpses.reveal")
	@Comment("After looting a tungsten, umber or vanguard corpse, show what the loot was worth against the key, with a tier from dirt to jasper. Bazaar prices. /filo crack shows an example.")
	public static boolean reveal = true;

	@ConfigEntry(id = "revealSounds", translation = "filobulus.config.corpses.revealSounds")
	@Comment("Play sounds with the corpse reveal. Pick them on the Sounds page.")
	public static boolean revealSounds = true;

	@ConfigEntry(id = "muteOrganDonor", translation = "filobulus.config.corpses.muteOrganDonor")
	@Comment("Mute the Organ Donor ding in a mineshaft. \"Once all opened\" only mutes it after every corpse is looted.")
	public static Mute muteOrganDonor = Mute.IN_SHAFTS;

	@ConfigEntry(id = "vanguardWarpCost", translation = "filobulus.config.corpses.vanguardWarpCost")
	@Comment("What you pay to be warped into someone else's vanguard shaft. Taken off the corpse profit once per vanguard shaft you joined. 0 turns it off.")
	@ConfigOption.Range(min = 0, max = 50_000_000)
	public static int vanguardWarpCost = 0;

	public enum Mute {
		NEVER("Never"),
		IN_SHAFTS("In shafts"),
		ONCE_ALL_OPENED("Once all opened");

		private final String title;

		Mute(String title) {
			this.title = title;
		}

		@Override
		public String toString() {
			return title;
		}
	}

	private CorpsesConfig() {
	}
}
