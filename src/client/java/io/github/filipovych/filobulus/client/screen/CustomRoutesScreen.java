package io.github.filipovych.filobulus.client.screen;

import io.github.filipovych.filobulus.client.FilobulusClient;
import io.github.filipovych.filobulus.client.hud.RouteIcons;
import io.github.filipovych.filobulus.route.CustomRoute;
import io.github.filipovych.filobulus.route.CustomRoutes;
import io.github.filipovych.filobulus.route.Location.Area;
import io.github.filipovych.filobulus.route.RouteCodec;
import io.github.filipovych.filobulus.route.RouteFormatException;
import io.github.filipovych.filobulus.route.RouteImport;
import io.github.filipovych.filobulus.route.SharedRoute;
import io.github.filipovych.filobulus.route.Waypoint;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

// the second tab of /filo routes: a slot for everything that is not a shaft, each with a name and an icon
// a slot holds a route or a set of points, or nothing yet, then a route is imported into it
// the ones that ship with the mod first, then the player's own, one per place can be in use
public final class CustomRoutesScreen extends RoutesFrame {
	private static final String MINESHAFT = "Mineshaft";

	public CustomRoutesScreen(Screen parent) {
		super(parent);
	}

	@Override
	protected boolean shafts() {
		return false;
	}

	@Override
	protected void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		List<CustomRoute> routes = store.custom().all();
		begin(graphics, routes.size());
		int editLeft = left + panelWidth - 8 - buttonWidth("Edit");
		int copyLeft = editLeft - GAP - buttonWidth("Copy");
		int pillLeft = copyLeft - 8 - PILL_WIDTH;
		int stopsRight = pillLeft - 10;
		int areaLeft = left + Math.max(120, panelWidth * 38 / 100);
		graphics.text(font, "Route", left + 8, top + COLUMNS_TOP, FAINT, true);
		graphics.text(font, "Shows in", areaLeft, top + COLUMNS_TOP, FAINT, true);
		graphics.text(font, "Stops", stopsRight - font.width("Stops"), top + COLUMNS_TOP, FAINT, true);
		graphics.text(font, "In use", pillLeft, top + COLUMNS_TOP, FAINT, true);

		if (routes.isEmpty()) {
			int middle = (listTop + listBottom) / 2;
			graphics.centeredText(font, "Nothing here yet.", width / 2, middle - 16, MUTED);
			graphics.centeredText(font, "Copy a route or waypoints in any waypoint mod,", width / 2, middle - 2, FAINT);
			graphics.centeredText(font, "then press Import and give it a name and an icon.", width / 2, middle + 9, FAINT);
		}
		graphics.enableScissor(left + 1, listTop, left + panelWidth - 1, listBottom);
		for (int i = 0; i < routes.size(); i++) {
			int y = listTop + i * ROW - scroll;
			if (y + ROW <= listTop || y >= listBottom) {
				continue;
			}
			CustomRoute route = routes.get(i);
			boolean hot = rowHovered(graphics, y, mouseX, mouseY);
			graphics.item(RouteIcons.of(route.icon()), left + 6, y + 2);
			graphics.text(font, clip(route.name(), areaLeft - left - 32), left + 26, y + 6, route.on() ? TEXT : MUTED, true);
			if (hot && mouseX < areaLeft && !route.route().author().isEmpty()) {
				tooltip(graphics, "By " + route.route().author() + ".", mouseX, mouseY);
			}
			graphics.text(font, clip(route.everywhere() ? "Everywhere" : route.area(), stopsRight - 30 - areaLeft),
					areaLeft, y + 6, route.everywhere() ? FAINT : MUTED, true);
			String stops = route.empty() ? "empty"
					: route.points() ? route.stops().size() + " points" : route.stops().size() + (route.loop() ? "" : " once");
			graphics.text(font, stops, stopsRight - font.width(stops), y + 6, route.empty() ? FAINT : MUTED, true);
			pill(graphics, pillLeft, y + 4, route.on() && !route.empty(), () -> use(route));
			int importLeft = editLeft - GAP - buttonWidth("Import");
			if (hot && route.empty() && button(graphics, importLeft, y + 3, buttonWidth("Import"), "Import", TEXT, mouseX, mouseY,
					() -> importInto(route))) {
				tooltip(graphics, "Put the route on your clipboard into " + route.name() + ".", mouseX, mouseY);
			}
			if (hot && !route.empty() && button(graphics, copyLeft, y + 3, buttonWidth("Copy"), "Copy", MUTED, mouseX, mouseY, () -> copy(route))) {
				tooltip(graphics, "Copy this route in the Coleweight format, which every waypoint mod reads.", mouseX, mouseY);
			}
			if (hot && button(graphics, editLeft, y + 3, buttonWidth("Edit"), "Edit", MUTED, mouseX, mouseY, () -> edit(route))) {
				tooltip(graphics, route.bundled()
						? "Change the icon and where it shows. Bundled routes can not be deleted."
						: "Change the name, the icon, where it shows and how it is drawn, or delete it.", mouseX, mouseY);
			}
		}
		graphics.disableScissor();

		int y = end(graphics, mouseX, mouseY, routes.size());
		if (button(graphics, left + 8, y, buttonWidth("Import"), "Import", TEXT, mouseX, mouseY, this::importRoute)) {
			tooltip(graphics, "Add the route on your clipboard. It is set up for the island you are on.", mouseX, mouseY);
		}
		int newLeft = left + 8 + buttonWidth("Import") + GAP;
		if (button(graphics, newLeft, y, buttonWidth("New"), "New", TEXT, mouseX, mouseY, this::newSlot)) {
			tooltip(graphics, "Make an empty slot and import a route into it later.", mouseX, mouseY);
		}
	}

	// where we are, the tunnels count as a place of their own, a route of our own is never for a shaft
	private static String here() {
		if (FilobulusClient.tracker().location().area() == Area.GLACITE_TUNNELS) {
			return CustomRoute.TUNNELS;
		}
		String area = FilobulusClient.tracker().areaName();
		return area.equals(MINESHAFT) ? "" : area;
	}

	private void use(CustomRoute route) {
		if (route.empty()) {
			say(route.name() + " has no route yet. Import one into it first.", MUTED);
			return;
		}
		store.custom().use(route.id(), !route.on());
		store.save();
		String where = route.everywhere() ? "everywhere outside the shafts" : "in " + route.area();
		say(route.on() ? route.name() + " is off." : route.name() + " now shows " + where + ".", route.on() ? MUTED : GOOD);
	}

	private void copy(CustomRoute route) {
		minecraft.keyboardHandler.setClipboard(RouteCodec.toColeweight(route.stops()));
		say("Copied " + route.name() + " (" + route.stops().size() + " stops) to the clipboard.", GOOD);
	}

	private void edit(CustomRoute route) {
		String author = route.route().author();
		String about = route.empty() ? "No route yet"
				: route.stops().size() + (route.points() ? " points" : " stops") + (author.isEmpty() ? "" : ", by " + author);
		open(new RouteNameScreen(this, "Edit route", about, route.name(), author,
				new RouteNameScreen.Own(route.icon(), route.area(), route.loop(), here(), route.points(), route.bundled()), answer -> {
					CustomRoutes custom = store.custom();
					String name = answer.name().isEmpty() ? route.name() : answer.name();
					custom.replace(route.edited(name, answer.author(), answer.icon(), answer.area(), answer.loop())
								.withPoints(route.bundled() ? route.points() : answer.points()));
					if (route.on()) {
						// it may have moved to an island that already had a route in use
						custom.use(route.id(), true);
					}
					store.save();
					say("Saved " + name + ".", GOOD);
				}, route.bundled() ? null : () -> {
					store.custom().remove(route.id());
					FilobulusClient.splits().bests().forget(route.id());
					FilobulusClient.splits().save();
					store.save();
					say("Deleted " + route.name() + ".", MUTED);
				}));
	}

	// an empty slot, it shows nothing until a route is imported into it
	private void newSlot() {
		String here = here();
		open(new RouteNameScreen(this, "New slot", "Empty until you import a route into it", "", "",
				new RouteNameScreen.Own("", here, true, here, false, false), answer -> {
					CustomRoute added = store.custom().add(answer.name(), answer.author(), answer.icon(), answer.area(),
							answer.loop(), List.of(), null);
					store.custom().replace(added.withPoints(answer.points()));
					store.save();
					say("Made " + added.name() + ". Copy a route and press Import on its row.", GOOD);
				}, null));
	}

	// the route on the clipboard goes into a slot that has none yet
	private void importInto(CustomRoute slot) {
		try {
			List<SharedRoute> routes = RouteImport.read(minecraft.keyboardHandler.getClipboard()).routes();
			if (routes.size() != 1) {
				say("The clipboard has " + routes.size() + " routes, a slot takes one.", BAD);
				return;
			}
			List<Waypoint> stops = routes.get(0).stops();
			if (stops.isEmpty() || store.custom().fill(slot.id(), stops).isEmpty()) {
				say("That route has no stops.", BAD);
				return;
			}
			store.custom().use(slot.id(), true);
			store.save();
			say("Imported " + stops.size() + (slot.points() ? " points" : " stops") + " into " + slot.name()
					+ " and switched it on.", GOOD);
		} catch (RouteFormatException e) {
			say(e.getMessage(), BAD);
		}
	}

	private void importRoute() {
		try {
			List<SharedRoute> routes = RouteImport.read(minecraft.keyboardHandler.getClipboard()).routes();
			if (routes.stream().allMatch(SharedRoute::hasShaft)) {
				say("Those are shaft routes. Import them on the Shafts tab.", BAD);
				return;
			}
			String here = here();
			if (routes.size() > 1) {
				for (SharedRoute route : routes) {
					store.custom().add(route.name(), route.author(), RouteIcons.guess(route.name()), here, true, route.stops(), null);
				}
				store.save();
				say("Imported " + routes.size() + " routes. Switch on the one you want to use.", GOOD);
				return;
			}
			SharedRoute route = routes.get(0);
			open(new RouteNameScreen(this, "Name this route", route.stops().size() + " stops", route.name(), route.author(),
					new RouteNameScreen.Own("", here, true, here, false, false), answer -> {
						CustomRoute added = store.custom().add(answer.name(), answer.author(), answer.icon(), answer.area(),
								answer.loop(), route.stops(), null);
						store.custom().replace(added.withPoints(answer.points()));
						store.custom().use(added.id(), true);
						store.save();
						say("Added " + added.name() + " (" + added.stops().size() + " stops) and switched it on.", GOOD);
					}, null));
		} catch (RouteFormatException e) {
			say(e.getMessage(), BAD);
		}
	}
}
