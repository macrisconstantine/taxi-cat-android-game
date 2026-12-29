package edu.acg.taxidodger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.android.gms.ads.AgeRestrictedTreatment;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Guards the promises the Play listing makes under the Families policy. */
@RunWith(AndroidJUnit4.class)
public class AdsChildSafetyTest {

    private final Context app =
            InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void everyAdRequestIsTreatedAsAChilds() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> Ads.init(app));

        RequestConfiguration config = MobileAds.getRequestConfiguration();
        assertEquals(AgeRestrictedTreatment.CHILD, config.getAgeRestrictedTreatment());
        assertEquals(RequestConfiguration.MAX_AD_CONTENT_RATING_G, config.getMaxAdContentRating());
    }

    @Test
    public void appCannotReadTheAdvertisingId() throws Exception {
        PackageInfo info = app.getPackageManager()
                .getPackageInfo(app.getPackageName(), PackageManager.GET_PERMISSIONS);
        List<String> permissions = info.requestedPermissions == null
                ? Collections.emptyList() : Arrays.asList(info.requestedPermissions);

        assertFalse(permissions.contains("com.google.android.gms.permission.AD_ID"));
        assertFalse(permissions.contains("android.permission.ACCESS_ADSERVICES_AD_ID"));
        assertFalse(permissions.contains("android.permission.ACCESS_ADSERVICES_TOPICS"));
    }
}
