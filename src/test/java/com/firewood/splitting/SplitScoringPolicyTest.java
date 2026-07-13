package com.firewood.splitting;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SplitScoringPolicyTest {
	@Test
	void clampsMarkerPositionIntoUnitInterval() {
		assertEquals(0.0f, SplitScoringPolicy.clampMarkerPosition(-1.0f));
		assertEquals(0.5f, SplitScoringPolicy.clampMarkerPosition(0.5f));
		assertEquals(1.0f, SplitScoringPolicy.clampMarkerPosition(2.0f));
	}

	@Test
	void resolvesExcellentNearCenter() {
		assertEquals(SplitTier.EXCELLENT, SplitScoringPolicy.resolveTier(0.5f));
		assertEquals(SplitTier.EXCELLENT, SplitScoringPolicy.resolveTier(0.47f));
		assertEquals(SplitTier.EXCELLENT, SplitScoringPolicy.resolveTier(0.53f));
	}

	@Test
	void resolvesPoorAndMissNearEdges() {
		assertEquals(SplitTier.POOR, SplitScoringPolicy.resolveTier(0.2f));
		assertEquals(SplitTier.POOR, SplitScoringPolicy.resolveTier(0.8f));
		assertEquals(SplitTier.MISS, SplitScoringPolicy.resolveTier(0.0f));
		assertEquals(SplitTier.MISS, SplitScoringPolicy.resolveTier(1.0f));
	}
}
