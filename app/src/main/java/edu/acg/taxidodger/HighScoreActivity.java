package edu.acg.taxidodger;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.Toast;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

public class HighScoreActivity extends AppCompatActivity {

    HighScores scores;

    /** Banner lives here rather than on the game screen - see onCreate. */
    private AdView bannerAd;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_high_score);

        // Retrieve the saved high scores from SharedPreferences.
        SharedPreferences prefs = this.getSharedPreferences("high_scores", MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString("scores", "");

        // If saved high scores exist, deserialize them into HighScores object.
        if (!json.isEmpty()) {
            Type type = new TypeToken<HighScores>() {}.getType();
            scores = gson.fromJson(json, type);
        } else {
            // If saved high scores do not exist, create a new HighScores object.
            scores = new HighScores();
        }

        // Retrieve the list of high scores from the HighScores object.
        List<HighScores.Score> scoreList = scores.getScores();

        // Set up the display of high scores using a custom adapter.
        HighScoresAdapter highScoreDisplay = new HighScoresAdapter(this, scoreList);
        ListView scoresList = findViewById(R.id.high_scores_list);
        scoresList.setAdapter(highScoreDisplay);

        // Handle click events on the list items.
        scoresList.setOnItemClickListener((parent, view, position, id) -> {
            HighScores.Score highScore = scoreList.get(position);
            Intent intent = new Intent(HighScoreActivity.this, HighScoreDetailActivity.class);
            intent.putExtra("name", highScore.getName());
            intent.putExtra("score", highScore.getScore());
            if (highScore.getDate()!=null)
                intent.putExtra("date", highScore.getDate());
            startActivity(intent);
        });

        // Set up the "back" button to finish the activity and return to the previous activity.
        Button esc = findViewById(R.id.back_list_button);
        esc.setOnClickListener(v -> finish());

        findViewById(R.id.privacy_link).setOnClickListener(v -> openPrivacyPolicy());

        showBanner();
    }

    private void openPrivacyPolicy() {
        String url = getString(R.string.privacy_policy_url);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            // No browser on this device, so show the address instead.
            Toast.makeText(this, url, Toast.LENGTH_LONG).show();
        }
    }

    /**
     * The high score list is the one screen that is static and not timed, so it
     * is the only safe place for a banner. The game itself is a full-screen
     * touch-drag surface - anything overlaid on it would eat input and throw the
     * collision geometry off.
     */
    private void showBanner() {
        Ads.init(this);

        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int widthDp = (int) (metrics.widthPixels / metrics.density);

        bannerAd = new AdView(this);
        bannerAd.setAdUnitId(BuildConfig.ADMOB_BANNER_UNIT_ID);
        bannerAd.setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, widthDp));

        FrameLayout container = findViewById(R.id.banner_container);
        container.addView(bannerAd);
        bannerAd.loadAd(new AdRequest.Builder().build());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bannerAd != null) {
            bannerAd.resume();
        }
    }

    @Override
    protected void onPause() {
        if (bannerAd != null) {
            bannerAd.pause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (bannerAd != null) {
            bannerAd.destroy();
            bannerAd = null;
        }
        super.onDestroy();
    }
}