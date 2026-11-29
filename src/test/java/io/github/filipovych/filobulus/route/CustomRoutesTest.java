package io.github.filipovych.filobulus.route;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

// the player's routes for outside the shafts
class CustomRoutesTest {
	private static final List<Waypoint> STOPS = List.of(new Waypoint(1, 2, 3, "1"), new Waypoint(4, 5, 6, "2"));

	private static CustomRoute add(CustomRoutes routes, String name, String area) {
		return routes.add(name, "", "coal", area, true, STOPS, null);
	}

	private static Optional<String> activeIn(CustomRoutes routes, String area) {
		return routes.activeIn(area).map(CustomRoute::id);
	}

	@Test
	void idsComeFromTheNameAndNeverRepeat() {
		CustomRoutes routes = new CustomRoutes();
		assertEquals("custom_coal_loop", add(routes, "Coal loop!", "Dwarven Mines").id());
		assertEquals("custom_coal_loop_2", add(routes, "Coal loop", "Dwarven Mines").id());
		assertEquals("custom_route", add(routes, "  ", "").id());
		assertEquals("Route", routes.byId("custom_route").orElseThrow().name());
		assertEquals("custom_kept", routes.add("Other", "", "", "", true, STOPS, "custom_kept").id());
	}

	@Test
	void aRouteOnlyShowsOnceItIsSwitchedOn() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute ruby = add(routes, "Ruby", "Crystal Hollows");
		assertEquals(Optional.empty(), activeIn(routes, "Crystal Hollows"));
		routes.use(ruby.id(), true);
		assertEquals(Optional.of(ruby.id()), activeIn(routes, "crystal hollows"));
		assertEquals(Optional.empty(), activeIn(routes, "Dwarven Mines"));
		assertEquals(Optional.empty(), activeIn(routes, ""));
		routes.use(ruby.id(), false);
		assertEquals(Optional.empty(), activeIn(routes, "Crystal Hollows"));
	}

	@Test
	void onlyOneRoutePerIslandIsInUse() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute ruby = add(routes, "Ruby", "Crystal Hollows");
		CustomRoute topaz = add(routes, "Topaz", "Crystal Hollows");
		CustomRoute coal = add(routes, "Coal", "Dwarven Mines");
		routes.use(ruby.id(), true);
		routes.use(coal.id(), true);
		routes.use(topaz.id(), true);
		assertEquals(Optional.of(topaz.id()), activeIn(routes, "Crystal Hollows"));
		assertFalse(routes.byId(ruby.id()).orElseThrow().on());
		assertTrue(routes.byId(coal.id()).orElseThrow().on());
	}

	@Test
	void aRouteForTheIslandWinsOverOneForEverywhere() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute any = add(routes, "Any", "");
		CustomRoute ruby = add(routes, "Ruby", "Crystal Hollows");
		routes.use(any.id(), true);
		routes.use(ruby.id(), true);
		assertEquals(Optional.of(ruby.id()), activeIn(routes, "Crystal Hollows"));
		assertEquals(Optional.of(any.id()), activeIn(routes, "Hub"));
		assertEquals(Optional.of(any.id()), activeIn(routes, ""));
	}

	@Test
	void theTunnelsAreAPlaceOfTheirOwnInsideTheDwarvenMines() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute coal = add(routes, "Coal", "Dwarven Mines");
		CustomRoute glacite = add(routes, "Glacite", CustomRoute.TUNNELS);
		routes.use(coal.id(), true);
		routes.use(glacite.id(), true);
		// both stay on, they are different places
		assertTrue(routes.byId(coal.id()).orElseThrow().on());
		assertEquals(Optional.of(glacite.id()), routes.activeIn(List.of(CustomRoute.TUNNELS, "Dwarven Mines")).map(CustomRoute::id));
		assertEquals(Optional.of(coal.id()), routes.activeIn(List.of("Dwarven Mines")).map(CustomRoute::id));
		routes.use(glacite.id(), false);
		assertEquals(Optional.of(coal.id()), routes.activeIn(List.of(CustomRoute.TUNNELS, "Dwarven Mines")).map(CustomRoute::id));
	}

	@Test
	void aBundledRouteComesFirstKeepsWhatWasSavedAndCanNotGo() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute mine = add(routes, "Mine", "");
		// what the file had for it, switched on and moved
		routes.add("Old name", "Someone", "coal", "Crystal Hollows", false, STOPS, "glacite_pickobulus");
		routes.use("glacite_pickobulus", true);
		LibraryRoute shipped = new LibraryRoute("glacite_pickobulus", "Glacite Pickobulus", CustomRoute.KEY, STOPS,
				"Glacite Pickobulus", "SoSeaL1", true);
		routes.bundle(new CustomRoute(shipped, "littlefoot", CustomRoute.TUNNELS, true, false));
		CustomRoute bundled = routes.all().get(0);
		assertEquals("glacite_pickobulus", bundled.id());
		assertEquals("Glacite Pickobulus", bundled.name());
		assertEquals("SoSeaL1", bundled.route().author());
		assertEquals("Crystal Hollows", bundled.area());
		assertFalse(bundled.loop());
		assertTrue(bundled.on());
		assertTrue(bundled.bundled());
		assertEquals(List.of("glacite_pickobulus", mine.id()), routes.all().stream().map(CustomRoute::id).toList());
		assertFalse(routes.remove("glacite_pickobulus"));
		// an edit keeps its name and author
		routes.replace(bundled.edited("Other", "Me", "coal", CustomRoute.TUNNELS, true));
		assertEquals("Glacite Pickobulus", routes.byId("glacite_pickobulus").orElseThrow().name());
		assertEquals(CustomRoute.TUNNELS, routes.byId("glacite_pickobulus").orElseThrow().area());
		// one the file did not have comes in the way it ships
		CustomRoutes fresh = new CustomRoutes();
		fresh.bundle(new CustomRoute(shipped, "littlefoot", CustomRoute.TUNNELS, true, true));
		assertTrue(fresh.all().get(0).on());
		// but not over a route of the player's own that is in use there
		CustomRoutes busy = new CustomRoutes();
		CustomRoute own = busy.add("Mine", "Me", "coal", CustomRoute.TUNNELS, true, List.of(new Waypoint(1, 2, 3, "a")), null);
		busy.use(own.id(), true);
		busy.bundle(new CustomRoute(shipped, "littlefoot", CustomRoute.TUNNELS, true, true));
		assertFalse(busy.all().get(0).on());
		assertTrue(busy.byId(own.id()).orElseThrow().on());
		// a dwarven mines route shows in the tunnels too
		CustomRoutes mines = new CustomRoutes();
		CustomRoute dwarven = mines.add("Mines", "Me", "coal", "Dwarven Mines", true, STOPS, null);
		mines.use(dwarven.id(), true);
		mines.bundle(new CustomRoute(shipped, "littlefoot", CustomRoute.TUNNELS, true, true));
		assertFalse(mines.all().get(0).on());
	}

	@Test
	void switchingARouteOnKeepsItsRouteObject() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute ruby = add(routes, "Ruby", "");
		routes.use(ruby.id(), true);
		assertSame(ruby.route(), routes.byId(ruby.id()).orElseThrow().route());
	}

	@Test
	void anEditKeepsTheIdAndASwitchedOnRouteStaysOn() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute ruby = add(routes, "Ruby", "");
		routes.use(ruby.id(), true);
		CustomRoute on = routes.byId(ruby.id()).orElseThrow();
		routes.replace(on.edited("Ruby fast", "Me", "ruby", "Crystal Hollows", false));
		CustomRoute edited = routes.byId(ruby.id()).orElseThrow();
		assertEquals("Ruby fast", edited.name());
		assertEquals("Me", edited.route().author());
		assertEquals("Crystal Hollows", edited.area());
		assertFalse(edited.loop());
		assertTrue(edited.on());
		assertTrue(routes.remove(ruby.id()));
		assertFalse(routes.remove(ruby.id()));
	}

	@Test
	void anEmptySlotShowsNothingUntilARouteIsPutIn() {
		CustomRoutes routes = new CustomRoutes();
		CustomRoute other = routes.add("Coal", "", "coal", "Dwarven Mines", true, STOPS, null);
		routes.use(other.id(), true);
		CustomRoute slot = routes.add("Spots", "", "ice", "", true, List.of(), null);
		routes.replace(slot.withPoints(true));
		routes.use(slot.id(), true);
		assertTrue(routes.byId(slot.id()).orElseThrow().empty());
		assertEquals(other.id(), routes.activeIn("Dwarven Mines").orElseThrow().id());
		assertTrue(routes.activeIn("Crystal Hollows").isEmpty());

		CustomRoute filled = routes.fill(slot.id(), STOPS).orElseThrow();
		assertEquals(STOPS.size(), filled.stops().size());
		assertTrue(filled.points());
		assertTrue(filled.on());
		assertEquals(slot.id(), routes.activeIn("Crystal Hollows").orElseThrow().id());
	}

	@Test
	void aBundledRouteSaysItselfWhetherItIsPoints() {
		CustomRoutes routes = new CustomRoutes();
		routes.add("Saved", "", "coal", CustomRoute.TUNNELS, true, STOPS, "shipped");
		LibraryRoute shipped = new LibraryRoute("shipped", "Shipped", CustomRoute.KEY, STOPS, "Shipped", "", true);
		routes.bundle(new CustomRoute(shipped, "ice", CustomRoute.TUNNELS, true, true, true));
		assertTrue(routes.byId("shipped").orElseThrow().points());
		assertTrue(routes.fill("shipped", List.of()).isEmpty());
	}
}
