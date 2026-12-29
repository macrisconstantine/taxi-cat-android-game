package edu.acg.taxidodger;

import static org.junit.Assert.assertEquals;

import com.google.gson.Gson;

import org.junit.Test;

/** Players' scores have to survive updates, so the saved format is pinned here. */
public class HighScoresTest {

    private final Gson gson = new Gson();

    @Test
    public void readsScoresSavedByVersion12() {
        String saved = "{\"a\":[{\"a\":\"Miso\",\"b\":130,\"c\":\"2026-12-29T00:17:45\"}]}";

        HighScores scores = gson.fromJson(saved, HighScores.class);

        assertEquals(1, scores.getScores().size());
        HighScores.Score score = scores.getScores().get(0);
        assertEquals("Miso", score.getName());
        assertEquals(130, score.getScore());
        assertEquals("2026-12-29T00:17:45", score.getDate());
    }

    @Test
    public void savesUnderFixedNames() {
        HighScores scores = new HighScores();
        scores.addScore("Miso", 130, "today");

        assertEquals("{\"scores\":[{\"name\":\"Miso\",\"score\":130,\"date\":\"today\"}]}",
                gson.toJson(scores));
    }

    @Test
    public void keepsOldScoresWhenANewOneIsAdded() {
        HighScores scores = gson.fromJson(
                "{\"a\":[{\"a\":\"Miso\",\"b\":130,\"c\":\"then\"}]}", HighScores.class);
        scores.addScore("Tom", 200, "now");

        HighScores reloaded = gson.fromJson(gson.toJson(scores), HighScores.class);

        assertEquals("Tom", reloaded.getScores().get(0).getName());
        assertEquals("Miso", reloaded.getScores().get(1).getName());
    }
}
