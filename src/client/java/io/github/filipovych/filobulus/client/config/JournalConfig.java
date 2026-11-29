package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigButton;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import io.github.filipovych.filobulus.client.FilobulusClient;
import io.github.filipovych.filobulus.client.compat.GameCompat;
import io.github.filipovych.filobulus.client.screen.JournalScreen;
import io.github.filipovych.filobulus.client.screen.RecapScreen;
import io.github.filipovych.filobulus.client.screen.WrappedScreen;
import io.github.filipovych.filobulus.journal.MonthlyWrapped;
import java.time.ZoneId;
import net.minecraft.client.Minecraft;

@Category("journal")
@ConfigInfo(title = "Journal", description = "A log of the mineshafts you enter.", icon = "book-open")
public final class JournalConfig {
	@ConfigEntry(id = "journal", translation = "filobulus.config.journal.journal")
	@Comment("Log every mineshaft you enter: type, time and how long you stayed.")
	public static boolean journal = true;

	@ConfigEntry(id = "party", translation = "filobulus.config.journal.party")
	@Comment("Mark shafts someone else found and give them a Party tab in the journal. A shaft counts as joined when the party leader warped you in, or when you entered without finding its portal yourself.")
	public static boolean party = true;

	// a new id, the old "recap" was on by default and this one starts off
	@ConfigEntry(id = "autoRecap", translation = "filobulus.config.journal.recap")
	@Comment("Show a small recap for a few seconds when you leave a mineshaft. /filo recap opens the full one.")
	public static boolean recap = false;

	@ConfigEntry(id = "recapSeconds", translation = "filobulus.config.journal.recapSeconds")
	@Comment("How long the recap stays on screen.")
	@ConfigOption.Range(min = 3, max = 30)
	@ConfigOption.Slider
	public static int recapSeconds = 10;

	@ConfigEntry(id = "wrapped", translation = "filobulus.config.journal.wrapped")
	@Comment("Chat message at the start of a month when last month's Wrapped is ready. /filo wrapped opens it any time.")
	public static boolean wrapped = true;

	@ConfigButton(title = "Shaft recap", text = "Open")
	@Comment("Recap of your last shafts. Also /filo recap.")
	public static final Runnable openRecap = () -> {
		Minecraft minecraft = Minecraft.getInstance();
		GameCompat.setScreen(minecraft, new RecapScreen(GameCompat.screen(minecraft), 0));
	};

	@ConfigButton(title = "Shaft journal", text = "Open")
	@Comment("Every logged shaft, with totals per type. Also /filo journal.")
	public static final Runnable openJournal = () -> {
		Minecraft minecraft = Minecraft.getInstance();
		GameCompat.setScreen(minecraft, new JournalScreen(GameCompat.screen(minecraft)));
	};

	@ConfigButton(title = "Wrapped", text = "Open")
	@Comment("Summary of your last full month. Also /filo wrapped.")
	public static final Runnable openWrapped = () -> {
		Minecraft minecraft = Minecraft.getInstance();
		GameCompat.setScreen(minecraft, new WrappedScreen(GameCompat.screen(minecraft), MonthlyWrapped.defaultMonth(
				FilobulusClient.journal().journal().visits(), System.currentTimeMillis(), ZoneId.systemDefault())));
	};

	private JournalConfig() {
	}
}
