package com.cs526.watchsync.util;

import java.util.Locale;

import com.cs526.watchsync.R;

/**
 * Episodes are counted as ONE running number across all seasons (1, 2, 3 ... total).
 * seasonCounts keeps how many episodes each season has, e.g. "24,23" = S1 has 24, S2 has 23.
 * That makes spoiler math simple: "behind" = one number minus another.
 */
public final class EpisodeMath {
    private EpisodeMath() {}

    public static int[] counts(String seasonCounts) {
        if (seasonCounts == null || seasonCounts.trim().isEmpty()) return new int[0];
        String[] parts = seasonCounts.split(",");
        int[] result = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try { result[i] = Integer.parseInt(parts[i].trim()); } catch (Exception e) { result[i] = 0; }
        }
        return result;
    }

    /** 14 with "12,12" -> "S2 E2". */
    public static String label(int episode, String seasonCounts, boolean movie) {
        if (movie) return Lang.s(R.string.type_movie);
        if (episode <= 0) return Lang.s(R.string.not_started);
        int[] c = counts(seasonCounts);
        int left = episode;
        for (int i = 0; i < c.length; i++) {
            // Always Western digits ("S1 E14"), also in Arabic, so the label doesn't mix "S" with "١٤"
            if (left <= c[i]) return String.format(Locale.US, Lang.s(R.string.ep_label), i + 1, left);
            left -= c[i];
        }
        return Lang.s(R.string.episode_n, episode);
    }

    /** Season 2 episode 3 with "12,12" -> 15. season is 1-based. */
    public static int toNumber(int season, int episodeInSeason, String seasonCounts) {
        int[] c = counts(seasonCounts);
        int sum = 0;
        for (int i = 0; i < season - 1 && i < c.length; i++) sum += c[i];
        return sum + episodeInSeason;
    }

    /** Which season (1-based) an episode number falls in. */
    public static int seasonOf(int episode, String seasonCounts) {
        int[] c = counts(seasonCounts);
        int left = episode;
        for (int i = 0; i < c.length; i++) {
            if (left <= c[i]) return i + 1;
            left -= c[i];
        }
        return Math.max(1, c.length);
    }

    /** "2 episodes" / "1 episode". */
    public static String count(int n) {
        return Lang.plural(R.plurals.episodes_count, n);
    }
}
