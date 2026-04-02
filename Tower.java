import java.util.ArrayList;
import javax.swing.JOptionPane;
import shapes.*;

/**
 * Represents the stacking tower simulator.
 * The tower has a fixed width and maximum height (in cm).
 * It can hold cups and lids stacked vertically.
 * When a cup is directly covered by its matching lid, they move together.
 *
 * Visual representation uses the shapes package (Rectangle, Canvas).
 * The tower walls and cm ruler are drawn with Rectangle shapes.
 *
 * @author stackingItems Team
 * @version 2.0
 */
public class Tower {

    // --- Visual constants ---
    private static final int scale = 10;  // pixels per cm
    private static final int towerX = 50;  // tower left wall x position

    // --- Fields ---
    private int width;
    private int maxHeight;
    private ArrayList<Piece> pieces;  // bottom-to-top: Cup or Lid objects
    private boolean visible;
    private boolean ok;

    // Tower wall rectangles
    private Rectangle leftWall;
    private Rectangle rightWall;
    private Rectangle floor;
    private Rectangle[] rulerTicks;

    /**
     * Creates a tower with the given width and maximum height.
     * The simulator opens visible.
     *
     * @param width     width of the tower in cm
     * @param maxHeight maximum height of the tower in cm
     */
    public Tower(int width, int maxHeight) {
        this.width = width;
        this.maxHeight = maxHeight;
        this.pieces = new ArrayList<>();
        this.visible = true;
        this.ok = true;
        drawTowerFrame();
    }

    /**
     * Requisito 10: Creates a tower with the given number of cups.
     * Cups are numbered from 1 to cups, with heights 1, 3, 5, ... (2i-1).
     * No lids are included. Tower dimensions adapt to fit all cups.
     *
     * @param cups number of cups to create (>= 1)
     */
    public Tower(int cups) {
        this.width = 2*cups + 3;
        // Height must fit all cups: sum of (2i-1) for i=1..cups = cups^2
        this.maxHeight = cups * cups;
        this.pieces = new ArrayList<>();
        this.visible = true;
        this.ok = true;
        drawTowerFrame();
        
        for (int i = cups; i >= 1; i--) {
            pieces.add(new Cup(i));
        }
        redraw();
    }

    // =========================================================================
    // CUP MANAGEMENT
    // =========================================================================

    /**
     * Pushes a normal cup on top of the tower stack.
     * Fails if a cup with that number already exists,
     * or if the cup would exceed the tower's max height.
     *
     * @param number unique number of the cup
     */
    public void pushCup(int number) {
        pushCup("normal", number);
    }

    /**
     * Pushes a cup of the given type on top of the tower stack.
     * Types: "normal", "opener", "hierarchical".
     *
     * - normal: standard behavior.
     * - opener: removes all lids above it that would block its entry before entering.
     * - hierarchical: pushes all pieces of smaller size below it to the bottom,
     *                 and if it ends up at position 0 (the base), it cannot be removed.
     *
     * @param type   type of cup: "normal", "opener", or "hierarchical"
     * @param number unique number of the cup
     */
    public void pushCup(String type, int number) {
        if (findCup(number) != null) {
            reportError("Ya existe una taza con el número " + number);
            return;
        }

        Cup newCup = createCup(type, number);

        if (type.equals("opener")) {
            // Remove all lids that are currently in the tower (they block the cup entry)
            ArrayList<Lid> lidsToRemove = new ArrayList<>();
            for (Piece p : pieces) {
                if (p instanceof Lid) {
                    lidsToRemove.add((Lid) p);
                }
            }
            for (Lid lid : lidsToRemove) {
                pieces.remove(lid);
            }
        }

        if (type.equals("hierarchical")) {
            // Push all pieces smaller than this cup to the bottom (before them in the list)
            // We insert the cup at the position just before the first piece that is >= in size
            int insertAt = 0;
            for (int i = 0; i < pieces.size(); i++) {
                Piece p = pieces.get(i);
                if (p instanceof Cup) {
                    Cup existingCup = (Cup) p;
                    if (existingCup.getHeight() >= newCup.getHeight()) {
                        insertAt = i + 1;
                    }
                }
            }
            pieces.add(insertAt, newCup);

            // If it landed at the bottom (index 0), mark it as permanent
            if (insertAt == 0 || allSmallerThan(newCup, insertAt)) {
                ((HierarchicalCup) newCup).markReachedBottom();
            }
        } else {
            pieces.add(newCup);
        }

        if (effectiveHeight() > maxHeight) {
            pieces.remove(newCup);
            reportError("La taza no cabe (altura máxima: " + maxHeight + " cm)");
            return;
        }

        ok = true;
        redraw();
    }

    /**
     * Removes the topmost cup from the tower.
     * If the cup is covered by its matching lid, the lid is removed too.
     * A HierarchicalCup that reached the bottom cannot be removed.
     */
    public void popCup() {
        Cup top = findTopCup();
        if (top == null) {
            reportError("No hay taza en la cima de la torre");
            return;
        }
        if (top instanceof HierarchicalCup && ((HierarchicalCup) top).hasReachedBottom()) {
            reportError("La taza jerarquica llego al fondo y no puede salir");
            return;
        }
        removeWithLidIfCovered(top);
        ok = true;
        redraw();
    }

    /**
     * Removes the cup with the given number from the tower.
     * If the cup is covered by its matching lid, the lid is removed too.
     * A HierarchicalCup that reached the bottom cannot be removed.
     *
     * @param number number of the cup to remove
     */
    public void removeCup(int number) {
        Cup cup = findCup(number);
        if (cup == null) {
            reportError("No existe una taza con numero " + number);
            return;
        }
        if (cup instanceof HierarchicalCup && ((HierarchicalCup) cup).hasReachedBottom()) {
            reportError("La taza jerarquica llego al fondo y no puede salir");
            return;
        }
        removeWithLidIfCovered(cup);
        ok = true;
        redraw();
    }

    // =========================================================================
    // LID MANAGEMENT
    // =========================================================================

    /**
     * Pushes a normal lid on top of the tower stack.
     * Fails if a lid with that number already exists,
     * or if the lid would exceed the tower's max height.
     *
     * @param number unique number of the lid
     */
    public void pushLid(int number) {
        pushLid("normal", number);
    }

    /**
     * Pushes a lid of the given type on top of the tower stack.
     * Types: "normal", "fearful", "crazy".
     *
     * - normal: standard behavior.
     * - fearful: only enters if its matching cup is already in the tower.
     *            It also cannot be removed if it is directly covering its cup.
     * - crazy: instead of going on top, it is placed at the BASE of the tower (position 0).
     *
     * @param type   type of lid: "normal", "fearful", or "crazy"
     * @param number unique number of the lid
     */
    public void pushLid(String type, int number) {
        if (findLid(number) != null) {
            reportError("Ya existe una tapa con el número " + number);
            return;
        }

        if (type.equals("fearful")) {
            // Fearful lid refuses to enter if its cup is not in the tower
            if (findCup(number) == null) {
                reportError("La tapa miedosa " + number + " no entra: su taza no está en la torre");
                return;
            }
        }

        Cup cup = findCup(number);
        String color = (cup != null) ? cup.getColor() : "black";

        Lid lid = createLid(type, number);
        lid.setColor(color);

        if (type.equals("crazy")) {
            // Crazy lid goes to the base of the tower
            pieces.add(0, lid);
        } else {
            pieces.add(lid);
        }

        if (effectiveHeight() > maxHeight) {
            pieces.remove(lid);
            reportError("La tapa no cabe (altura máxima: " + maxHeight + " cm)");
            return;
        }

        ok = true;
        redraw();
    }

    /**
     * Removes the topmost lid from the tower.
     * A FearfulLid cannot be removed if it is directly covering its cup.
     */
    public void popLid() {
        Lid top = findTopLid();
        if (top == null) {
            reportError("No hay tapa en la cima de la torre");
            return;
        }
        if (isFearfulCovering(top)) {
            reportError("La tapa miedosa no sale: esta cubriendo a su taza");
            return;
        }
        pieces.remove(top);
        ok = true;
        redraw();
    }

    /**
     * Removes the lid with the given number from the tower.
     * A FearfulLid cannot be removed if it is directly covering its cup.
     *
     * @param number number of the lid to remove
     */
    public void removeLid(int number) {
        Lid lid = findLid(number);
        if (lid == null) {
            reportError("No existe una tapa con numero " + number);
            return;
        }
        if (isFearfulCovering(lid)) {
            reportError("La tapa miedosa no sale: esta cubriendo a su taza");
            return;
        }
        pieces.remove(lid);
        ok = true;
        redraw();
    }

    // =========================================================================
    // REORGANIZE
    // =========================================================================

    /**
     * Orders the tower from tallest (bottom) to shortest (top).
     * Cup+lid pairs are treated as one unit.
     * Only elements that fit within maxHeight are kept.
     */
    public void orderTower() {
        ArrayList<Piece[]> pieces = buildUnits();
        
        sortUnitsDescending(pieces);
        
        rebuildFromUnits(pieces);
        ok = true;
        redraw();
    }

    
    private void sortUnitsDescending(ArrayList<Piece[]> units) {
        for (int i = 0; i < units.size() - 1; i++) {
            for (int j = 0; j < units.size() - 1 - i; j++) {
                if (unitHeight(units.get(j)) < unitHeight(units.get(j + 1))) {
                    Piece[] temp = units.get(j);
                    units.set(j, units.get(j + 1));
                    units.set(j + 1, temp);
                }
            }
        }
    }
    
    /**
     * Places the tower elements in reverse order: shortest at bottom, tallest on top.
     * Only elements that fit within maxHeight are kept.
     */
    public void reverseTower() {
        ArrayList<Piece[]> pieces = buildUnits();
        
        sortUnitsAscending(pieces);
        
        rebuildFromUnits(pieces);
        ok = true;
        redraw();
    }
    
        private void sortUnitsAscending(ArrayList<Piece[]> units) {
        for (int i = 0; i < units.size() - 1; i++) {
            for (int j = 0; j < units.size() - 1 - i; j++) {
                if (unitHeight(units.get(j)) > unitHeight(units.get(j + 1))) {
                    Piece[] temp = units.get(j);
                    units.set(j, units.get(j + 1));
                    units.set(j + 1, temp);
                }
            }
        }
    }

    /**
     * Requisito 11: Swaps the positions of two objects in the tower.
     * Objects are identified by type and number: {"cup","4"} or {"lid","4"}.
     * If either object is not found, ok is set to false.
     * When a cup and its lid are paired, they move together as a unit.
     *
     * @param o1 first object as {type, number}
     * @param o2 second object as {type, number}
     */
    public void swap(String[] o1, String[] o2) {
        if (o1 == null || o2 == null || o1.length < 2 || o2.length < 2) {
            reportError("Objetos inválidos para intercambio");
            return;
        }
        
        int idx1 = findIndex(o1[0], Integer.parseInt(o1[1]));
        int idx2 = findIndex(o2[0], Integer.parseInt(o2[1]));
        
        if (idx1 == -1 || idx2 == -1) {
            reportError("Objeto no encontrado en la torre");
            return;
        }
        
        Piece temp = pieces.get(idx1);
        pieces.set(idx1, pieces.get(idx2));
        pieces.set(idx2, temp);
        ok = true;
        redraw();
    }

    /**
     * Requisito 12: Covers all cups that have their matching lid in the tower.
     * For each cup whose lid is present anywhere in the tower, the lid is moved
     * to be directly on top of the cup. If already covered, no change is made.
     */
    public void cover() {
        for (int i = 0; i < pieces.size(); i++) {
            if (!(pieces.get(i) instanceof Cup)){
                continue;
            }
            
            Cup cup = (Cup) pieces.get(i);
            int lidIdx = findIndex("lid", cup.getNumber());
            
            if (lidIdx == -1){
                continue;       // no lid for this cup
            }
            if (lidIdx == i + 1){
                continue;    // already directly on top
            }

            Lid lid = (Lid) pieces.remove(lidIdx);
            
            // If lid was before cup, removing it shifts cup one position back
            int insertAt = (lidIdx < i) ? i : i + 1;
            
            pieces.add(insertAt, lid);
            
            i = insertAt; // skip the lid we just placed
        }
        ok = true;
        redraw();
    }

    // =========================================================================
    // CONSULT INFORMATION
    // =========================================================================

    /**
     * Returns the total stacked height of all items in the tower (in cm).
     * @return total height in cm
     */
    public int height() {
        return currentHeight();
    }

    /**
     * Returns the numbers of cups currently covered by their matching lid,
     * sorted ascending.
     *
     * @return int array of lidded cup numbers
     */
    public int[] lidedCups() {
        ArrayList<Integer> result = new ArrayList<>();
        for (int i = 0; i < pieces.size() - 1; i++) {
            if (pieces.get(i) instanceof Cup && pieces.get(i + 1) instanceof Lid) {
                Cup cup = (Cup) pieces.get(i);
                Lid lid = (Lid) pieces.get(i + 1);
                if (cup.getNumber() == lid.getNumber()){
                    result.add(cup.getNumber());
                }
            }
        }
        sortIntegersAscending(result);
        int[] arr = new int[result.size()];
        for (int i = 0; i < result.size(); i++) {
            arr[i] = result.get(i);
        }
        return arr;
    }

    /**
     * Returns all stacked items from base to top.
     * Each entry is {type, number}, e.g. {{"cup","4"},{"lid","4"}}.
     *
     * @return 2D String array of stacking items
     */
    public String[][] stackingItems() {
        String[][] result = new String[pieces.size()][2];
        for (int i = 0; i < pieces.size(); i++) {
            if (pieces.get(i) instanceof Cup) {
                result[i][0] = "cup";
                result[i][1] = String.valueOf(pieces.get(i).getNumber());
            } 
            
            else{
                result[i][0] = "lid";
                result[i][1] = String.valueOf(pieces.get(i).getNumber());
            }
        }
        return result;
    }

    /**
     * Requisito 13: Returns a pair of objects whose swap would create a
     * cup-lid pair (same number consecutive), reducing the effective tower height.
     * This method does NOT modify the tower.
     * Returns null if no such swap exists.
     *
     * Example return: {{"cup","4"},{"lid","4"}}
     *
     * @return pair of objects to swap, or null if none found
     */
    public String[][] swapToReduce() {
        
        for (int i = 0; i < pieces.size(); i++) {
            
            for (int j = i + 1; j < pieces.size(); j++) {
                // Simulate swap
                int before = createsNewPair();
                
                Piece temp = pieces.get(i);
                pieces.set(i, pieces.get(j));
                pieces.set(j, temp);

                int after = createsNewPair();

                // Undo swap
                temp = pieces.get(i);
                pieces.set(i, pieces.get(j));
                pieces.set(j, temp);

                if (after > before){
                    return buildPairResult(i, j);
                }
            }
        }
        return null;
    }

    // =========================================================================
    // VISIBILITY
    // =========================================================================

    /**
     * Makes the simulator (canvas window) visible.
     */
    public void makeVisible() {
        visible = true;
        Canvas.getCanvas().setVisible(true);
        redraw();
    }

    /**
     * Makes the simulator (canvas window) invisible.
     * The simulator continues to work normally in the background.
     */
    public void makeInvisible() {
        visible = false;
        eraseAll();
        Canvas.getCanvas().setVisible(false);
    }

    // =========================================================================
    // EXIT
    // =========================================================================

    /**
     * Terminates the simulator by closing the canvas window.
     */
    public void exit() {
        eraseAll();
        Canvas.getCanvas().setVisible(false);
        System.exit(0);
    }

    // =========================================================================
    // STATUS
    // =========================================================================

    /**
     * Indicates whether the last operation was performed successfully.
     * @return true if last operation succeeded
     */
    public boolean ok() {
        return ok;
    }

    // =========================================================================
    // PRIVATE: DRAW / ERASE
    // =========================================================================

    /**
     * Draws the tower frame: left wall, right wall, floor, and cm ruler ticks.
     */
    private void drawTowerFrame() {
        int towerPixelH = maxHeight * scale;
        int towerPixelW = width * scale;
        int towerTopY   = 20;

        leftWall = new Rectangle();
        leftWall.changeSize(towerPixelH, 4);
        leftWall.moveHorizontal(towerX - 70);
        leftWall.moveVertical(towerTopY - 15);
        leftWall.changeColor("black");
        leftWall.makeVisible();

        rightWall = new Rectangle();
        rightWall.changeSize(towerPixelH, 4);
        rightWall.moveHorizontal(towerX + towerPixelW - 70);
        rightWall.moveVertical(towerTopY - 15);
        rightWall.changeColor("black");
        rightWall.makeVisible();

        floor = new Rectangle();
        floor.changeSize(4, towerPixelW + 4);
        floor.moveHorizontal(towerX - 70);
        floor.moveVertical(towerTopY + towerPixelH - 15);
        floor.changeColor("black");
        floor.makeVisible();

        rulerTicks = new Rectangle[maxHeight + 1];
        
        for (int cm = 0; cm <= maxHeight; cm++) {
            int tickY = towerTopY + towerPixelH - cm * scale;
            int tickW = (cm % 5 == 0) ? 10 : 5;
            rulerTicks[cm] = new Rectangle();
            rulerTicks[cm].changeSize(2, tickW);
            rulerTicks[cm].moveHorizontal(towerX - tickW - 70);
            rulerTicks[cm].moveVertical(tickY - 15);
            rulerTicks[cm].changeColor("black");
            rulerTicks[cm].makeVisible();
        }
        
    }

    /**
     * Redraws all items from bottom to top at their correct pixel positions.
     */
    private void redraw() {
        if (!visible) return;
        eraseItems();
        
        int baseY = 20 + maxHeight * scale;
        int innerWidth = width * scale;
        int margin = 4;
        
        Cup previousCup = null;
        int currentBaseCm = 0;
        int currentTopCm = 0;
        
        for (Piece piece : pieces) {
            int xPiece = towerX + margin + (innerWidth - 2 * margin - piece.getWidth()) / 2;
            
            if (piece instanceof Cup) {
                Cup cup = (Cup) piece;
                int heightCup = cup.getHeight();
                
                if (previousCup == null) {
                    currentBaseCm = 0;
                } 
                else if (cup.getNumber() < previousCup.getNumber()) {
                    currentBaseCm = currentBaseCm + 1;
                } 
                else {
                    currentBaseCm = currentTopCm;
                }
                currentTopCm = currentBaseCm + heightCup;
                int yCup = baseY - currentTopCm * scale;
                
                cup.makeVisible(xPiece, yCup);
                previousCup = cup;
            }
            
            else if (piece instanceof Lid) {
                Lid lid = (Lid) piece;
                
                int lidTopCm = currentTopCm + lid.getHeight();
                int yLid = baseY - lidTopCm * scale;
                
                lid.makeVisible(xPiece, yLid);
                currentTopCm = lidTopCm;
            }
        }
    }

    /** Erases only the cup/lid shapes (not the tower frame) */
    private void eraseItems() {
        for (Piece piece : pieces) {
            piece.makeInvisible();
        }
    }

    /** Erases all shapes including the tower frame */
    private void eraseAll() {
        eraseItems();
        if (leftWall != null){
            leftWall.makeInvisible();
        }
        
        if (rightWall != null){
            rightWall.makeInvisible();
        }
        
        if (floor != null){
            floor.makeInvisible();
        }
        
        if (rulerTicks != null){
            for (Rectangle t : rulerTicks){
                if (t != null){
                    t.makeInvisible();
                }
            }
        }
    }

    // =========================================================================
    // PRIVATE: HELPERS
    // =========================================================================

        private void sortIntegersAscending(ArrayList<Integer> list){
        for (int i = 0; i < list.size() - 1; i++){
            for (int j = 0; j < list.size() - 1 - i; j++){
                if (list.get(j) > list.get(j + 1)){
                    int temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }
    
    private int effectiveHeight() {
    if (pieces.isEmpty()) {
        return 0;
    }

    int previousCup = -1;
    int currentBase = 0;
    int currentTop = 0;
    int maxTowerHeight = 0;

    for (Piece piece : pieces) {
        if (piece instanceof Cup) {
            Cup cup = (Cup) piece;
            int currentCup = cup.getNumber();
            int heightCup = cup.getHeight();

            if (previousCup == -1) {
                currentBase = 0;
                currentTop = heightCup;
            }
            else if (currentCup < previousCup) {
                currentBase = currentBase + 1;
                currentTop = currentBase + heightCup;
            }
            else {
                currentBase = currentTop;
                currentTop = currentBase + heightCup;
            }

            if (currentTop > maxTowerHeight) {
                maxTowerHeight = currentTop;
            }

            previousCup = currentCup;
        }
        else if (piece instanceof Lid) {
            currentTop = currentTop + piece.getHeight();

            if (currentTop > maxTowerHeight) {
                maxTowerHeight = currentTop;
            }
        }
    }

    return maxTowerHeight;
    }
    
    private int currentHeight() {
        int total = 0;
        for (Piece piece : pieces) {
                total += piece.getHeight();
        }
        return total;
    }

    private Cup findCup(int number) {
        for (Piece piece : pieces){
            if (piece instanceof Cup && ((Cup) piece).getNumber() == number){
                return (Cup) piece;
            }
        }
        return null;
    }

    private Lid findLid(int number) {
        for (Piece piece : pieces){
            if (piece instanceof Lid && ((Lid) piece).getNumber() == number){
                return (Lid) piece;
            }
        }   
        return null;
    }

    private Cup findTopCup() {
        for (int i = pieces.size() - 1; i >= 0; i--){
            if (pieces.get(i) instanceof Cup){
                return (Cup) pieces.get(i);
            }
        }
        
        return null;
    }

    private Lid findTopLid() {
        for (int i = pieces.size() - 1; i >= 0; i--){
            if (pieces.get(i) instanceof Lid){
                return (Lid) pieces.get(i);
            }
        }
        
        return null;
    }

    /**
     * Finds the index of an object in items by type and number.
     * @param type "cup" or "lid"
     * @param number object number
     * @return index in items, or -1 if not found
     */
    public int findIndex(String type, int number) {
        for (int i = 0; i < pieces.size(); i++) {
            Piece piece = pieces.get(i);
            
            if (type.equals("cup") && piece instanceof Cup && piece.getNumber() == number){
                return i;
            }
            
            if (type.equals("lid") && piece instanceof Lid && piece.getNumber() == number){
                return i;
            }
        }
        
        return -1;
    }

    /** Removes a cup; also removes its lid if it is directly on top */
    private void removeWithLidIfCovered(Cup cup) {
        int idx = pieces.indexOf(cup);
        
        if (idx + 1 < pieces.size() && pieces.get(idx + 1) instanceof Lid) {
            Lid lid = (Lid) pieces.get(idx + 1);
            
            if (lid.getNumber() == cup.getNumber()){
                pieces.remove(lid);
            }
        }
        
        pieces.remove(cup);
    }

    /** Groups items into units: a Cup immediately followed by its Lid = one unit */
        private ArrayList<Piece[]> buildUnits() {
            ArrayList<Piece[]> units = new ArrayList<>();
            for (int i = 0; i < pieces.size(); i++) {
                Piece item = pieces.get(i);
                if (item instanceof Cup) {
                    Cup cup = (Cup) item;
                    if (i + 1 < pieces.size() && pieces.get(i + 1) instanceof Lid) {
                        Lid lid = (Lid) pieces.get(i + 1);
                        if (lid.getNumber() == cup.getNumber()) {
                            units.add(new Piece[]{cup, lid});
                            i++;
                            continue;
                        }
                    }
                    units.add(new Piece[]{cup});
                } else {
                    units.add(new Piece[]{item});
                }
            }
            return units;
    }

    private int unitHeight(Piece[] pieces) {
        int h = 0;
        for (Piece piece : pieces) {
            h += piece.getHeight();
        }
        return h;
    }

    private void rebuildFromUnits(ArrayList<Piece[]> units) {
        ArrayList<Piece> newPieces = new ArrayList<>();
        int accumulatedHeight = 0;
        
        for (Piece[] unit : units) {
            int unitHeight = unitHeight(unit);
            
            if (accumulatedHeight + unitHeight <= maxHeight) {
                for (Piece p : unit) {
                    newPieces.add(p);
                }
                accumulatedHeight += unitHeight;
            }
        }
        
        pieces.clear();
        pieces.addAll(newPieces);
    }

    /**
     * Checks if the current state of items contains at least one new cup-lid pair
     * (same number, consecutive). Used by swapToReduce simulation.
     */
    private int createsNewPair() {
        int count = 0;
        for (int i = 0; i < pieces.size() - 1; i++){
            if (pieces.get(i) instanceof Cup && pieces.get(i + 1) instanceof Lid) {
                Cup cup = (Cup) pieces.get(i);
                Lid lid = (Lid) pieces.get(i + 1);
                if (cup.getNumber() == lid.getNumber()){
                    count++;
                }
            }
        }
        
        return count;
    }

    /**
     * Builds the String[][] result for swapToReduce from two positions.
     * @param i index of first object
     * @param j index of second object
     * @return {{"type","number"},{"type","number"}}
     */
    private String[][] buildPairResult(int i, int j) {
        String[][] result = new String[2][2];
        
        Piece p1 = pieces.get(i);
        Piece p2 = pieces.get(j);
        
        result[0][0] = (p1 instanceof Cup) ? "cup" : "lid";
        result[0][1] = String.valueOf(p1.getNumber());
        
        result[1][0] = (p2 instanceof Cup) ? "cup" : "lid";
        result[1][1] = String.valueOf(p2.getNumber());
        
        return result;
    }
    
    private boolean isPairAt(int index){
        if (index < 0 || index >= pieces.size() - 1){
            return false;
        }
        if (pieces.get(index) instanceof Cup && pieces.get(index + 1) instanceof Lid){
            Cup cup = (Cup) pieces.get(index);
            Lid lid = (Lid) pieces.get(index + 1);
            return cup.getNumber() == lid.getNumber();
        }
        return false;
    }
    
    private int localPairCount(int i, int j) {
        int count = 0;
        
        if (isPairAt(i - 1)){
            count++;
        }
        
        if (isPairAt(i)){
             count++;
        }

        if (Math.abs(i - j) > 1){
            if (isPairAt(j - 1)) {
                count++;
            }
            if (isPairAt(j)){
                count++;
            }
        }
        else{
            if (isPairAt(j)){
                count++;
            }
        }

        return count;
    }

    
    private void reportError(String message) {
        ok = false;
        if (visible)JOptionPane.showMessageDialog(null, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // =========================================================================
    // PRIVATE: FACTORY METHODS FOR TYPED PIECES
    // =========================================================================

    /**
     * Creates a cup of the given type and number.
     * Valid types: "normal", "opener", "hierarchical".
     * Unknown types default to "normal".
     *
     * @param type   cup type
     * @param number cup number
     * @return the new Cup instance
     */
    private Cup createCup(String type, int number) {
        if (type.equals("opener")) {
            return new OpenerCup(number);
        } else if (type.equals("hierarchical")) {
            return new HierarchicalCup(number);
        } else {
            return new Cup(number);
        }
    }

    /**
     * Creates a lid of the given type and number.
     * Valid types: "normal", "fearful", "crazy".
     * Unknown types default to "normal".
     *
     * @param type   lid type
     * @param number lid number
     * @return the new Lid instance
     */
    private Lid createLid(String type, int number) {
        if (type.equals("fearful")) {
            return new FearfulLid(number);
        } else if (type.equals("crazy")) {
            return new CrazyLid(number);
        } else {
            return new Lid(number);
        }
    }

    /**
     * Returns true if the given lid is a FearfulLid and is currently
     * directly on top of its matching cup.
     *
     * @param lid the lid to check
     * @return true if it is fearful and covering its cup
     */
    private boolean isFearfulCovering(Lid lid) {
        if (!(lid instanceof FearfulLid)) {
            return false;
        }
        int lidIdx = pieces.indexOf(lid);
        if (lidIdx <= 0) {
            return false;
        }
        Piece below = pieces.get(lidIdx - 1);
        if (below instanceof Cup) {
            return below.getNumber() == lid.getNumber();
        }
        return false;
    }

    /**
     * Returns true if all pieces below the given index are smaller than the cup.
     * Used to decide if a HierarchicalCup has effectively reached the bottom.
     *
     * @param cup      the cup to compare against
     * @param insertAt the position where the cup was inserted
     * @return true if the cup is at or near the very bottom
     */
    private boolean allSmallerThan(Cup cup, int insertAt) {
        for (int i = 0; i < insertAt; i++) {
            Piece p = pieces.get(i);
            if (p instanceof Cup && ((Cup) p).getHeight() >= cup.getHeight()) {
                return false;
            }
        }
        return true;
    }
}
