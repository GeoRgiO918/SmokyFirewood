package com.firewood.smoke;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SmokeFlowEngineTest {
	private static final int TRACE_LIMIT = 24;
	private static final GridPos BURNER = new GridPos(0, 64, 0);
	private static final GridPos EXHAUST = BURNER.above();

	@Test
	void openFurnaceVentsToSky() {
		MapSmokeBlockView view = openColumn(EXHAUST, 8);
		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertTrue(result.ventedToSky());
		assertTrue(result.outletCaps().isEmpty());
		assertNull(result.blockedPos());
		assertNull(result.firstPipeEntry());
	}

	@Test
	void openFurnaceBlockedByCeiling() {
		MapSmokeBlockView view = new MapSmokeBlockView(0, 256)
				.set(EXHAUST, SmokeBlockKind.AIR)
				.set(EXHAUST.above(), SmokeBlockKind.AIR)
				.set(EXHAUST.above(2), SmokeBlockKind.SOLID);

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertFalse(result.ventedToSky());
		assertTrue(result.blocked());
		assertEquals(EXHAUST.above(), result.blockedPos());
	}

	@Test
	void sideBrickPipeFindsCapWithoutOpenExhaust() {
		GridPos pipe = BURNER.east();
		GridPos cap = pipe.north(2).above();
		MapSmokeBlockView view = openColumn(EXHAUST, 6)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.north(), SmokeBlockKind.PIPE)
				.set(pipe.north(2), SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP);
		view.markOpenSky(cap.above());

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertFalse(result.ventedToSky());
		assertFalse(result.blocked());
		assertEquals(1, result.outletCaps().size());
		assertEquals(cap, result.outletCaps().get(0));
		assertEquals(pipe, result.firstPipeEntry());
	}

	@Test
	void sideMetalPipeFindsCapWithoutOpenExhaust() {
		GridPos pipe = BURNER.east();
		GridPos cap = pipe.east(2).above();
		MapSmokeBlockView view = openColumn(EXHAUST, 6)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.east(), SmokeBlockKind.PIPE)
				.set(pipe.east(2), SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP);
		view.markOpenSky(cap.above());

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertFalse(result.ventedToSky());
		assertFalse(result.blocked());
		assertEquals(cap, result.outletCaps().get(0));
		assertEquals(pipe, result.firstPipeEntry());
	}

	@Test
	void exhaustLevelSidePipeIsDetected() {
		GridPos pipe = EXHAUST.east();
		GridPos cap = pipe.east().above();
		MapSmokeBlockView view = openColumn(EXHAUST, 6)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.east(), SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP);
		view.markOpenSky(cap.above());

		assertTrue(SmokeFlowEngine.hasSmokeConnection(view, BURNER, EXHAUST));
		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertFalse(result.ventedToSky());
		assertEquals(cap, result.outletCaps().get(0));
		assertEquals(pipe, result.firstPipeEntry());
	}

	@Test
	void capBlockedAboveStillEmitsFromCapAndTrapsAbove() {
		GridPos pipe = BURNER.east();
		GridPos cap = pipe.above(2);
		GridPos obstruction = cap.above();
		MapSmokeBlockView view = openColumn(EXHAUST, 6)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.above(), SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP)
				.set(obstruction, SmokeBlockKind.SOLID);

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertEquals(cap, result.outletCaps().get(0));
		assertTrue(result.blocked());
		assertEquals(obstruction, result.blockedPos());
	}

	@Test
	void capWithPipeAboveStillEmitsAndTraps() {
		GridPos pipe = BURNER.east();
		GridPos cap = pipe.above();
		GridPos obstruction = cap.above();
		MapSmokeBlockView view = openColumn(EXHAUST, 6)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP)
				.set(obstruction, SmokeBlockKind.PIPE);

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertEquals(cap, result.outletCaps().get(0));
		assertTrue(result.blocked());
		assertEquals(obstruction, result.blockedPos());
	}

	@Test
	void pipeWithoutCapIsTrapped() {
		GridPos pipe = BURNER.east();
		MapSmokeBlockView view = openColumn(EXHAUST, 6)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.north(), SmokeBlockKind.PIPE);

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertTrue(result.outletCaps().isEmpty());
		assertTrue(result.blocked());
		assertEquals(pipe.north(), result.blockedPos());
	}

	@Test
	void oneBlockGapStillEntersPipeAbove() {
		GridPos pipe = EXHAUST.above();
		GridPos cap = pipe.above(2);
		MapSmokeBlockView view = openColumn(EXHAUST, 8)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.above(), SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP);
		view.markOpenSky(cap.above());

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertEquals(pipe, result.firstPipeEntry());
		assertEquals(cap, result.outletCaps().get(0));
	}

	@Test
	void ductedFurnaceDoesNotVentToSkyFromExhaust() {
		GridPos pipe = BURNER.east();
		GridPos cap = pipe.above(3);
		MapSmokeBlockView view = openColumn(EXHAUST, 10)
				.set(pipe, SmokeBlockKind.PIPE)
				.set(pipe.above(), SmokeBlockKind.PIPE)
				.set(pipe.above(2), SmokeBlockKind.PIPE)
				.set(cap, SmokeBlockKind.CAP);
		view.markOpenSky(cap.above());
		view.markOpenSky(EXHAUST.above(5));

		SmokeFlowEngine.SmokeFlowResult result = SmokeFlowEngine.traceBurnerSmokeFlow(view, BURNER, EXHAUST, TRACE_LIMIT);
		assertFalse(result.ventedToSky());
		assertEquals(cap, result.outletCaps().get(0));
	}

	private static MapSmokeBlockView openColumn(GridPos start, int height) {
		MapSmokeBlockView view = new MapSmokeBlockView(0, 256);
		for (int i = 0; i < height; i++) {
			GridPos cursor = start.above(i);
			view.set(cursor, SmokeBlockKind.AIR);
			view.markOpenSky(cursor);
		}
		return view;
	}
}
