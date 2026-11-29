package io.github.filipovych.filobulus.profit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.Test;

// the lines are written the way skysoft and skyhanni match them, not captured in game yet
class DropLinesTest {
	@Test
	void aPristineLineSaysTheGemAndHowMany() {
		assertEquals(Optional.of(new DropLines.Drop("Flawed Ruby Gemstone", 12)),
				DropLines.read("PRISTINE! You found ✎ Flawed Ruby Gemstone x12!"));
		assertEquals(Optional.of(new DropLines.Drop("Flawed Jasper Gemstone", 1024)),
				DropLines.read("PRISTINE! You found Flawed Jasper Gemstone x1,024!"));
	}

	@Test
	void aCompactLineIsOneItem() {
		assertEquals(Optional.of(new DropLines.Drop("Enchanted Mithril", 1)),
				DropLines.read("COMPACT! You found an Enchanted Mithril!"));
		assertEquals(Optional.of(new DropLines.Drop("Enchanted Glacite", 1)),
				DropLines.read("COMPACT! You found a Enchanted Glacite!"));
	}

	@Test
	void otherLinesAreNotDrops() {
		assertEquals(Optional.empty(), DropLines.read("PRISTINE! You found nothing"));
		assertEquals(Optional.empty(), DropLines.read("[Sacks] +12 items. (Last 30s.)"));
		assertEquals(Optional.empty(), DropLines.read(null));
	}
}
