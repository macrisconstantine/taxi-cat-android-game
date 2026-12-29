package edu.acg.taxidodger;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The saved high score list, stored on the device as JSON.
 *
 * Each field spells out the name it is saved under, so shrinking the release
 * build cannot change it. Version 1.2 did not, and saved scores under the
 * shrunken names "a", "b" and "c". Those are still read, so scores survive the
 * update.
 */
public class HighScores {
    //List to store high scores
    @SerializedName(value = "scores", alternate = "a")
    private final List<Score> scores;

    // Constructor to initialize scores list
    public HighScores() {
        scores = new ArrayList<>();
    }

    // Method to add a new score to the list
    public void addScore(String name, int score, String date) {
        Score newScore = new Score(name, score, date);
        scores.add(newScore);
        Collections.sort(scores);
    }

    // Method to get the list of high scores
    public List<Score> getScores() {
        return scores;
    }

    // Method to trim the list to 20 scores
    public void trimScores() {
        while (scores.size() > 20 ){
            scores.remove(scores.size()-1);
        }
    }

    // Nested class to represent a score entry
    public static class Score implements Comparable<Score> {
        @SerializedName(value = "name", alternate = "a")
        private final String name;
        @SerializedName(value = "score", alternate = "b")
        private final int score;
        @SerializedName(value = "date", alternate = "c")
        private final String date;

        // Constructor to initialize a score entry
        public Score(String name, int score, String date) {
            this.name = name;
            this.score = score;
            this.date = date;
        }

        public String getName() {
            return name;
        }

        public int getScore() {
            return score;
        }

        public String getDate(){
            return date;
        }

        // Override compareTo method to compare scores in descending order
        @Override
        public int compareTo(Score other) {
            return Integer.compare(other.getScore(), this.getScore());
        }
    }
}