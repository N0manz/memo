package com.memo.service;

import com.memo.dto.DiffChunk;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Word-level inline diff using a simple LCS approach.
 * Produces a list of DiffChunks (EQUAL / ADDED / REMOVED).
 */
@Service
public class DiffService {

    public List<DiffChunk> diff(String textA, String textB) {
        String[] wordsA = tokenize(textA);
        String[] wordsB = tokenize(textB);

        int[][] lcs = lcsTable(wordsA, wordsB);
        List<DiffChunk> chunks = new ArrayList<>();
        backtrack(chunks, lcs, wordsA, wordsB, wordsA.length, wordsB.length);
        return merge(chunks);
    }

    // ── Tokenise on whitespace, keeping delimiters ────────────
    private String[] tokenize(String text) {
        // split but keep spaces/newlines as tokens so diffs stay readable
        return text.split("(?<=\\s)|(?=\\s)");
    }

    // ── LCS table ─────────────────────────────────────────────
    private int[][] lcsTable(String[] a, String[] b) {
        int m = a.length, n = b.length;
        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++)
            for (int j = 1; j <= n; j++)
                dp[i][j] = a[i-1].equals(b[j-1])
                        ? dp[i-1][j-1] + 1
                        : Math.max(dp[i-1][j], dp[i][j-1]);
        return dp;
    }

    // ── Backtrack to produce raw chunks ───────────────────────
    private void backtrack(List<DiffChunk> out, int[][] dp,
                           String[] a, String[] b, int i, int j) {
        if (i == 0 && j == 0) return;
        if (i > 0 && j > 0 && a[i-1].equals(b[j-1])) {
            backtrack(out, dp, a, b, i-1, j-1);
            out.add(new DiffChunk(DiffChunk.Type.EQUAL, a[i-1]));
        } else if (j > 0 && (i == 0 || dp[i][j-1] >= dp[i-1][j])) {
            backtrack(out, dp, a, b, i, j-1);
            out.add(new DiffChunk(DiffChunk.Type.ADDED, b[j-1]));
        } else {
            backtrack(out, dp, a, b, i-1, j);
            out.add(new DiffChunk(DiffChunk.Type.REMOVED, a[i-1]));
        }
    }

    // ── Merge consecutive chunks of the same type ─────────────
    private List<DiffChunk> merge(List<DiffChunk> raw) {
        List<DiffChunk> result = new ArrayList<>();
        for (DiffChunk chunk : raw) {
            if (!result.isEmpty() &&
                result.getLast().type() == chunk.type()) {
                DiffChunk prev = result.removeLast();
                result.add(new DiffChunk(prev.type(), prev.text() + chunk.text()));
            } else {
                result.add(chunk);
            }
        }
        return result;
    }
}
