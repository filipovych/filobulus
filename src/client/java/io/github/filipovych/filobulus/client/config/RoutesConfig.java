package io.github.filipovych.filobulus.client.config;

import com.teamresourceful.resourcefulconfig.api.annotations.Category;
import com.teamresourceful.resourcefulconfig.api.annotations.Comment;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigButton;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigEntry;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigInfo;
import com.teamresourceful.resourcefulconfig.api.annotations.ConfigOption;
import io.github.filipovych.filobulus.client.compat.GameCompat;
import io.github.filipovych.filobulus.client.screen.RoutesScreen;
import net.minecraft.client.Minecraft;

@Category("routes")
@ConfigInfo(title = "Routes", description = "Waypoint routes for mineshafts and the tunnels.", icon = "route")
public final class RoutesConfig {
	@ConfigEntry(id = "showRoutes", translation = "filobulus.config.routes.showRoutes")
	@Comment("Draw the loaded route in the world.")
	public static boolean showRoutes = true;

	// which shafts auto-load and which route each one uses is set on a screen of our own, also at /filo routes
	@ConfigButton(title = "Shaft routes", text = "Open")
	@Comment("Choose which shafts load a route automatically and which route each uses. Import and export routes here.")
	public static final Runnable manageRoutes = () -> {
		Minecraft minecraft = Minecraft.getInstance();
		GameCompat.setScreen(minecraft, new RoutesScreen(GameCompat.screen(minecraft)));
	};

	@ConfigEntry(id = "reach", translation = "filobulus.config.routes.reach")
	@Comment("Distance in blocks at which a stop counts as reached.")
	@ConfigOption.Range(min = 1, max = 10)
	@ConfigOption.Slider
	public static int reach = 3;

	@ConfigEntry(id = "skipAhead", translation = "filobulus.config.routes.skipAhead")
	@Comment("How many stops ahead you can jump to. 0 keeps the route in order. Runs with skipped stops do not count as a best.")
	@ConfigOption.Range(min = 0, max = 5)
	@ConfigOption.Slider
	public static int skipAhead = 0;

	@ConfigEntry(id = "stopsShown", translation = "filobulus.config.routes.stopsShown")
	@Comment("How many upcoming stops are drawn.")
	@ConfigOption.Range(min = 1, max = 6)
	@ConfigOption.Slider
	public static int stopsShown = 2;

	@ConfigEntry(id = "announceLoad", translation = "filobulus.config.routes.announceLoad")
	@Comment("Say in chat which route was loaded.")
	public static boolean announceLoad = true;

	private RoutesConfig() {
	}
}
