package edu.acg.taxidodger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Near misses once had a window so thin that players hardly ever saw a combo. */
public class NearMissTest {

    // The sprites' native sizes; every device scales both by the same amount.
    private static final float CAT = 33f;
    private static final float TAXI = 56f;

    @Test
    public void nearMissWindowIsHalfACatWide() {
        float window = GameView.nearMissRange(CAT, TAXI) - GameView.touchingGap(CAT, TAXI);
        assertEquals(CAT / 2f, window, 0.01f);
    }

    @Test
    public void aTaxiAWholeLaneAwayIsNotANearMiss() {
        // Taxi and cat side by side with a full cat's width of road between them.
        float clearGap = (CAT + TAXI) / 2f + CAT;
        assertTrue(clearGap > GameView.nearMissRange(CAT, TAXI));
    }
}
