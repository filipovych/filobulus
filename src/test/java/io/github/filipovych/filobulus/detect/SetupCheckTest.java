package io.github.filipovych.filobulus.detect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.filipovych.filobulus.detect.SetupCheck.Problem;
import io.github.filipovych.filobulus.detect.SetupCheck.Seen;
import java.util.List;
import org.junit.jupiter.api.Test;

class SetupCheckTest {
	private static final Seen FINE = new Seen(false, true, true, false, false);

	@Test
	void nothingIsToldWhenAllIsThere() {
		SetupCheck check = new SetupCheck();
		assertTrue(check.check(FINE, 0).isEmpty());
		assertTrue(check.check(new Seen(false, true, true, true, true), 60_000).isEmpty());
		// outside of skyblock nothing is expected
		assertTrue(check.check(new Seen(true, false, false, false, false), 120_000).isEmpty());
	}

	@Test
	void aMissingAreaLineIsToldOnceAfterAWhile() {
		SetupCheck check = new SetupCheck();
		Seen blank = new Seen(false, true, false, false, false);
		assertTrue(check.check(blank, 0).isEmpty());
		assertTrue(check.check(blank, SetupCheck.WAIT_MILLIS - 1).isEmpty());
		assertEquals(List.of(Problem.AREA), check.check(blank, SetupCheck.WAIT_MILLIS));
		assertTrue(check.check(blank, SetupCheck.WAIT_MILLIS * 3).isEmpty());
	}

	@Test
	void aWarpThatBlanksTheTabListForAMomentIsNotAProblem() {
		SetupCheck check = new SetupCheck();
		Seen blank = new Seen(false, true, false, false, false);
		check.check(blank, 0);
		check.check(FINE, 5_000);
		assertTrue(check.check(blank, SetupCheck.WAIT_MILLIS).isEmpty());
	}

	@Test
	void hiddenChatIsToldAtOnce() {
		assertEquals(List.of(Problem.CHAT), new SetupCheck().check(new Seen(true, true, true, false, false), 0));
	}

	@Test
	void aShaftWithoutCorpseLinesIsTold() {
		SetupCheck check = new SetupCheck();
		Seen shaft = new Seen(false, true, true, true, false);
		assertTrue(check.check(shaft, 0).isEmpty());
		assertEquals(List.of(Problem.CORPSES), check.check(shaft, SetupCheck.WAIT_MILLIS));
	}

	@Test
	void dropsWithoutASackMessageAreTold() {
		SetupCheck check = new SetupCheck();
		check.drop(1_000);
		check.drop(50_000);
		assertTrue(check.check(FINE, 1_000 + SetupCheck.SACKS_WAIT_MILLIS - 1).isEmpty());
		assertEquals(List.of(Problem.SACKS), check.check(FINE, 1_000 + SetupCheck.SACKS_WAIT_MILLIS));

		SetupCheck fine = new SetupCheck();
		fine.drop(1_000);
		fine.sacks();
		assertTrue(fine.check(FINE, 1_000 + SetupCheck.SACKS_WAIT_MILLIS).isEmpty());
	}
}
