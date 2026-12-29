package edu.acg.taxidodger;

import android.content.Context;

import com.google.android.gms.ads.AgeRestrictedTreatment;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;

/**
 * Sets up the ads SDK for the game's one ad: a banner on the high score list.
 * There are no full-screen ads, during a run or between runs.
 *
 * A "watch an ad for an extra life" offer was tried and dropped. Play requires
 * ads shown to children to be closeable after 5 seconds, and AdMob cannot
 * promise that for any ad that gives a reward.
 *
 * The game is rated Everyone and follows the Play Families policy, and it never
 * asks anyone's age. So every player is treated as a child: no personalised ads,
 * and only ads rated G. The manifest also strips the advertising ID permission.
 */
public final class Ads {

    private static boolean initialised;

    private Ads() {
    }

    /** Safe to call from any activity; only the first call does anything. */
    public static void init(Context context) {
        if (initialised) {
            return;
        }
        initialised = true;
        // Must come before initialize() so that no request goes out untagged.
        MobileAds.setRequestConfiguration(
                MobileAds.getRequestConfiguration().toBuilder()
                        .setAgeRestrictedTreatment(AgeRestrictedTreatment.CHILD)
                        .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
                        .build());
        MobileAds.initialize(context.getApplicationContext(), initializationStatus -> {
        });
    }
}
