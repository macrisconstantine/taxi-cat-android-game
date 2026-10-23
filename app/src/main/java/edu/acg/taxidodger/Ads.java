package edu.acg.taxidodger;

import android.app.Activity;
import android.content.Context;
import android.os.SystemClock;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

/**
 * Everything the game knows about interstitials, in one place.
 *
 * Taxi Cat is a fail-fast arcade game - a run can be over in twenty seconds -
 * so an ad on every game over would be unplayable. The pacing rules below are
 * deliberately conservative: a few free runs at the start of a session, then at
 * most one interstitial every few minutes.
 */
public final class Ads {

    /** Runs at the start of a session that are never interrupted. */
    private static final int FREE_RUNS = 2;

    /** Shortest gap between two interstitials. */
    private static final long MIN_GAP_MILLIS = 3 * 60 * 1000L;

    private static boolean initialised;
    private static boolean loading;
    private static InterstitialAd interstitial;

    private static int runsFinished;
    private static long lastShownAt;

    private Ads() {
    }

    /** Safe to call from any activity; only the first call does anything. */
    public static void init(Context context) {
        if (initialised) {
            return;
        }
        initialised = true;
        Context app = context.getApplicationContext();
        MobileAds.initialize(app, initializationStatus -> {
        });
        preload(app);
    }

    /** Fetches the next interstitial in the background, if one is not ready. */
    public static void preload(Context context) {
        if (loading || interstitial != null) {
            return;
        }
        loading = true;
        InterstitialAd.load(
                context.getApplicationContext(),
                BuildConfig.ADMOB_INTERSTITIAL_UNIT_ID,
                new AdRequest.Builder().build(),
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd ad) {
                        interstitial = ad;
                        loading = false;
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError error) {
                        // No ad this time. The game carries on regardless; the
                        // next preload will try again.
                        interstitial = null;
                        loading = false;
                    }
                });
    }

    /** Call once per completed run so the pacing rules have something to count. */
    public static void runFinished() {
        runsFinished++;
    }

    /** What to do once the ad is out of the way. */
    public interface Continuation {
        void proceed();
    }

    /**
     * Shows an interstitial if one is loaded and the pacing rules allow it, and
     * then runs {@code continuation}.
     *
     * The continuation runs exactly once either way - no ad, failed ad, or ad
     * dismissed - so callers never have to handle the no-ad path themselves.
     */
    public static void showThen(Activity activity, Continuation continuation) {
        long now = SystemClock.elapsedRealtime();
        boolean paced = runsFinished > FREE_RUNS
                && (lastShownAt == 0L || now - lastShownAt >= MIN_GAP_MILLIS);

        if (!paced || interstitial == null || activity.isFinishing()) {
            preload(activity);
            continuation.proceed();
            return;
        }

        InterstitialAd ad = interstitial;
        interstitial = null;
        lastShownAt = now;

        ad.setFullScreenContentCallback(new FullScreenContentCallback() {
            @Override
            public void onAdDismissedFullScreenContent() {
                preload(activity);
                continuation.proceed();
            }

            @Override
            public void onAdFailedToShowFullScreenContent(@NonNull AdError error) {
                preload(activity);
                continuation.proceed();
            }
        });
        ad.show(activity);
    }
}
