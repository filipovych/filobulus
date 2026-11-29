package io.github.filipovych.filobulus.route;

import java.util.List;

// a route that is not for a shaft, like a loop in the crystal hollows or the glacite spots in the tunnels
// icon is a key of the icon list, area is the island it shows on as the tab list names it, empty means everywhere
// the glacite tunnels count as a place of their own although the tab list calls them dwarven mines
// loop starts it over after the last stop, on is whether it is the one in use for its area
// points means the stops are spots with no order, all drawn at once, loop says nothing then
// a route without stops is an empty slot, waiting for an import
public record CustomRoute(LibraryRoute route, String icon, String area, boolean loop, boolean on, boolean points) {
	public static final String KEY = "CUSTOM";
	public static final String TUNNELS = "Glacite Tunnels";
	// the places a route can be made for, in the order they are offered
	public static final List<String> PLACES = List.of(TUNNELS, "Dwarven Mines", "Crystal Hollows");

	public CustomRoute {
		icon = icon == null ? "" : icon;
		area = area == null ? "" : area.strip();
	}

	public CustomRoute(LibraryRoute route, String icon, String area, boolean loop, boolean on) {
		this(route, icon, area, loop, on, false);
	}

	public static CustomRoute of(String id, String name, String author, String icon, String area, boolean loop,
			List<Waypoint> stops) {
		return new CustomRoute(new LibraryRoute(id, name, KEY, stops, name, author, false), icon, area, loop, false);
	}

	public String id() {
		return route.id();
	}

	public String name() {
		return route.name();
	}

	public List<Waypoint> stops() {
		return route.stops();
	}

	public boolean empty() {
		return route.stops().isEmpty();
	}

	public boolean everywhere() {
		return area.isEmpty();
	}

	// shipped with the mod, it can be switched and moved about but not deleted
	public boolean bundled() {
		return route.bundled();
	}

	// the same route object is kept, so switching it on does not start it over
	public CustomRoute withOn(boolean on) {
		return new CustomRoute(route, icon, area, loop, on, points);
	}

	public CustomRoute withPoints(boolean points) {
		return new CustomRoute(route, icon, area, loop, on, points);
	}

	// the stops of an import, put into this slot
	public CustomRoute withStops(List<Waypoint> stops) {
		LibraryRoute filled = new LibraryRoute(route.id(), route.name(), KEY, stops, route.name(), route.author(), false);
		return new CustomRoute(filled, icon, area, loop, on, points);
	}

	// a bundled route keeps its name and author
	public CustomRoute edited(String name, String author, String icon, String area, boolean loop) {
		boolean same = bundled() || name.equals(route.name()) && author.equals(route.author());
		LibraryRoute kept = same ? route : new LibraryRoute(route.id(), name, KEY, route.stops(), name, author, false);
		return new CustomRoute(kept, icon, area, loop, on, points);
	}
}
