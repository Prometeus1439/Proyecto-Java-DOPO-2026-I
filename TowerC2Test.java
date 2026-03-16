import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for Tower - Cycle 2.
 * Tests for cover() and swapToReduce().
 * All tests run in invisible mode.
 */
public class TowerC2Test {

    private Tower tower;

    @Before
    public void setUp() {
        tower = new Tower(300, 300);
        tower.makeInvisible();
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private boolean hasAdjacentPair(String[][] items, String type1, String num1, String type2, String num2) {
        for (int i = 0; i < items.length - 1; i++) {
            if (items[i][0].equals(type1) && items[i][1].equals(num1)
                && items[i + 1][0].equals(type2) && items[i + 1][1].equals(num2)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasAnyMatchingCupLidPair(String[][] items) {
        for (int i = 0; i < items.length - 1; i++) {
            if (items[i][0].equals("cup")
                && items[i + 1][0].equals("lid")
                && items[i][1].equals(items[i + 1][1])) {
                return true;
            }
        }
        return false;
    }

    private void assertSameStack(String[][] expected, String[][] actual) {
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i][0], actual[i][0]);
            assertEquals(expected[i][1], actual[i][1]);
        }
    }

    private void assertValidSwapPair(String[][] pair) {
        assertNotNull(pair);
        assertEquals(2, pair.length);
        assertEquals(2, pair[0].length);
        assertEquals(2, pair[1].length);

        assertTrue(pair[0][0].equals("cup") || pair[0][0].equals("lid"));
        assertTrue(pair[1][0].equals("cup") || pair[1][0].equals("lid"));

        assertNotNull(pair[0][1]);
        assertNotNull(pair[1][1]);
    }

    // =========================================================
    // TESTS FOR cover() - Requirement 12
    // =========================================================

    @Test
    public void ShouldKeepLidOnCupWhenAlreadyCovered() {
        tower.pushCup(1);
        tower.pushLid(1);
        tower.pushCup(2);

        tower.cover();

        String[][] items = tower.stackingItems();

        assertEquals("cup", items[0][0]);
        assertEquals("1", items[0][1]);
        assertEquals("lid", items[1][0]);
        assertEquals("1", items[1][1]);
    }

    @Test
    public void ShouldMoveLidAboveItsCupWhenSeparated() {
        Tower t2 = new Tower(300, 300);
        t2.makeInvisible();

        t2.pushCup(3);
        t2.pushCup(4);
        t2.pushLid(3);

        t2.cover();

        String[][] items = t2.stackingItems();

        assertTrue(hasAdjacentPair(items, "cup", "3", "lid", "3"));
    }

    @Test
    public void ShouldCoverMultiplePairsWhenPossible() {
        tower.pushCup(1);
        tower.pushCup(2);
        tower.pushLid(1);
        tower.pushLid(2);

        tower.cover();

        String[][] items = tower.stackingItems();

        assertTrue(hasAdjacentPair(items, "cup", "1", "lid", "1"));
        assertTrue(hasAdjacentPair(items, "cup", "2", "lid", "2"));
    }

    @Test
    public void ShouldNotChangeTowerWhenNoMatchingLidsExist() {
        tower.pushCup(1);
        tower.pushCup(2);

        String[][] before = tower.stackingItems();

        tower.cover();

        String[][] after = tower.stackingItems();

        assertSameStack(before, after);
    }

    @Test
    public void ShouldNotChangeTowerWhenCupIsAlreadyCovered() {
        tower.pushCup(3);
        tower.pushLid(3);

        String[][] before = tower.stackingItems();

        tower.cover();

        String[][] after = tower.stackingItems();

        assertSameStack(before, after);
    }

    @Test
    public void ShouldNotFailWhenLidExistsWithoutMatchingCup() {
        tower.pushLid(7);

        String[][] before = tower.stackingItems();

        tower.cover();

        String[][] after = tower.stackingItems();

        assertSameStack(before, after);
    }

    // =========================================================
    // TESTS FOR swapToReduce() - Requirement 13
    // =========================================================

    @Test
    public void ShouldReturnSwapPairWhenOneCanCreateANewMatch() {
        tower.pushCup(1);
        tower.pushLid(2);
        tower.pushLid(1);

        String[][] result = tower.swapToReduce();

        assertValidSwapPair(result);
    }

    @Test
    public void ShouldReturnNullWhenTowerIsEmpty() {
        assertNull(tower.swapToReduce());
    }

    @Test
    public void ShouldReturnNullWhenThereIsOnlyOneElement() {
        tower.pushCup(1);

        assertNull(tower.swapToReduce());
    }

    @Test
    public void ShouldReturnNullWhenSwapCannotCreateAnyPair() {
        tower.pushCup(1);
        tower.pushCup(2);
        tower.pushCup(3);

        assertNull(tower.swapToReduce());
    }

    @Test
    public void ShouldReturnAValidSwapThatCreatesAMatchingPair() {
        tower.pushCup(1);
        tower.pushCup(2);
        tower.pushLid(1);

        String[][] swapPair = tower.swapToReduce();

        assertValidSwapPair(swapPair);

        tower.swap(swapPair[0], swapPair[1]);

        String[][] items = tower.stackingItems();

        assertTrue(hasAnyMatchingCupLidPair(items));
    }

    @Test
    public void ShouldNotModifyTowerWhenConsultingSwapToReduce() {
        tower.pushCup(1);
        tower.pushCup(2);
        tower.pushLid(1);

        String[][] before = tower.stackingItems();

        tower.swapToReduce();

        String[][] after = tower.stackingItems();

        assertSameStack(before, after);
    }
}