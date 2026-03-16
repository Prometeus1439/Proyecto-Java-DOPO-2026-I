import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for TowerContest - Cycle 3.
 * Tests requirement 14: solve().
 *
 * These tests validate:
 * - correct handling of possible and impossible cases
 * - output format
 * - use of all cups exactly once
 * - returned order really produces the requested height
 *
 * Assumption:
 * solve(n, h) returns a String with cup NUMBERS separated by spaces,
 * for example: "4 2 3 1"
 * or "impossible".
 */
public class TowerContestTest {

    private TowerContest contest;

    @Before
    public void setUp() {
        contest = new TowerContest();
    }

    // =========================================================
    // HELPERS
    // =========================================================

    /**
     * Parses a result string like "4 2 1 3" into an int[].
     */
    private int[] parseOrder(String text) {
        String cleaned = text.trim();
        if (cleaned.isEmpty()) {
            return new int[0];
        }

        String[] parts = cleaned.split("\\s+");
        int[] order = new int[parts.length];

        for (int i = 0; i < parts.length; i++) {
            order[i] = Integer.parseInt(parts[i]);
        }

        return order;
    }

    /**
     * Verifies the returned order uses all cups 1..n exactly once.
     */
    private void assertIsPermutation(int[] order, int n) {
        assertEquals(n, order.length);

        boolean[] seen = new boolean[n + 1];
        for (int value : order) {
            assertTrue("Cup number out of range: " + value, value >= 1 && value <= n);
            assertFalse("Repeated cup number: " + value, seen[value]);
            seen[value] = true;
        }

        for (int i = 1; i <= n; i++) {
            assertTrue("Missing cup number: " + i, seen[i]);
        }
    }

    /**
     * Computes the tower height from an order of cup numbers.
     * Cup i has height 2*i - 1.
     */
    private int computeHeight(int[] order) {
        if (order == null || order.length == 0) {
            return 0;
        }

        int previousCup = order[0];
        int baseActual = 0;
        int topeActual = 2 * previousCup - 1;
        int alturaMaxima = topeActual;

        for (int i = 1; i < order.length; i++) {
            int currentCup = order[i];
            int alturaCopa = 2 * currentCup - 1;

            if (currentCup < previousCup) {
                baseActual = baseActual + 1;
            } else {
                baseActual = topeActual;
            }

            topeActual = baseActual + alturaCopa;

            if (topeActual > alturaMaxima) {
                alturaMaxima = topeActual;
            }

            previousCup = currentCup;
        }

        return alturaMaxima;
    }

    /**
     * Validates a non-impossible solution:
     * - not null
     * - not impossible
     * - valid permutation of 1..n
     * - really produces height h
     */
    private void assertSolvesHeight(String result, int n, int h) {
        assertNotNull(result);
        assertFalse(result.trim().isEmpty());
        assertFalse(result.equals("impossible"));

        int[] order = parseOrder(result);
        assertIsPermutation(order, n);
        assertEquals(h, computeHeight(order));
    }

    /**
     * Useful when we expect impossible.
     */
    private void assertIsImpossible(String result) {
        assertNotNull(result);
        assertEquals("impossible", result);
    }

    // =========================================================
    // TESTS FOR solve() - Requirement 14
    // =========================================================

    @Test
    public void shouldSolveSingleCupWithHeightOne() {
        String result = contest.solve(1, 1);
        assertSolvesHeight(result, 1, 1);
    }

    @Test
    public void shouldReturnImpossibleForSingleCupWithWrongHeight() {
        String result = contest.solve(1, 2);
        assertIsImpossible(result);
    }

    @Test
    public void shouldSolveTwoCupsWithMinimumPossibleHeight() {
        String result = contest.solve(2, 3);
        assertSolvesHeight(result, 2, 3);
    }

    @Test
    public void shouldSolveTwoCupsWithMaximumPossibleHeight() {
        String result = contest.solve(2, 4);
        assertSolvesHeight(result, 2, 4);
    }

    @Test
    public void shouldReturnImpossibleForTwoCupsWithTooLargeHeight() {
        String result = contest.solve(2, 5);
        assertIsImpossible(result);
    }

    @Test
    public void shouldSolveThreeCupsForAnIntermediateHeight() {
        String result = contest.solve(3, 5);
        assertSolvesHeight(result, 3, 5);
    }

    @Test
    public void shouldSolveThreeCupsForMaximumHeight() {
        String result = contest.solve(3, 9);
        assertSolvesHeight(result, 3, 9);
    }

    @Test
    public void shouldReturnImpossibleWhenRequestedHeightIsTooSmall() {
        String result = contest.solve(4, 1);
        assertIsImpossible(result);
    }

    @Test
    public void shouldSolveOfficialSampleCase() {
        String result = contest.solve(4, 9);
        assertSolvesHeight(result, 4, 9);
    }

    @Test
    public void shouldReturnImpossibleForOfficialImpossibleSample() {
        String result = contest.solve(4, 100);
        assertIsImpossible(result);
    }

    @Test
    public void shouldUseAllCupsExactlyOnceWhenSolutionExists() {
        String result = contest.solve(4, 8);

        assertNotNull(result);
        assertFalse(result.equals("impossible"));

        int[] order = parseOrder(result);
        assertIsPermutation(order, 4);
    }

    @Test
    public void shouldReturnAResultThatMatchesRequestedHeight() {
        String result = contest.solve(4, 10);
        assertSolvesHeight(result, 4, 10);
    }
}