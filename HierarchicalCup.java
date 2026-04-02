import shapes.*;

/**
 * HierarchicalCup is a special type of cup.
 * When it enters the tower, it pushes down all objects that are smaller than it.
 * If it reaches the bottom of the tower, it cannot be removed.
 * Visually it has a striped diagonal mark drawn with a triangle to distinguish it.
 *
 * @author Leguizamon - Trivino
 * @version 4.0
 */
public class HierarchicalCup extends Cup {

    private Triangle marker;
    private int markerX, markerY;
    private boolean reachedBottom;

    /**
     * Constructor for HierarchicalCup.
     *
     * @param number unique number of the cup
     */
    public HierarchicalCup(int number) {
        super(number);

        // Small triangle inside to mark it as hierarchical
        this.marker = new Triangle();
        marker.changeColor("white");
        marker.changeSize(scale, scale);

        this.markerX = 70;
        this.markerY = 15;
        this.reachedBottom = false;
    }

    /**
     * Returns the type name of this cup.
     * @return "hierarchical"
     */
    public String getType() {
        return "hierarchical";
    }

    /**
     * Marks that this cup has reached the bottom of the tower.
     * Once marked, it cannot be removed.
     */
    public void markReachedBottom() {
        this.reachedBottom = true;
    }

    /**
     * Returns whether this cup has reached the bottom of the tower.
     * @return true if this cup reached the bottom and cannot be removed
     */
    public boolean hasReachedBottom() {
        return reachedBottom;
    }

    @Override
    public void makeVisible(int positionX, int positionY) {
        super.makeVisible(positionX, positionY);

        // Draw the marker in the center of the cup
        int centerX = positionX + (this.getWidth() / 2) - (scale / 2);
        int centerY = positionY + (this.getHeight() * scale / 2) - (scale / 2);

        marker.moveHorizontal(centerX - markerX);
        marker.moveVertical(centerY - markerY);
        markerX = centerX;
        markerY = centerY;
        marker.makeVisible();
    }

    @Override
    public void makeInvisible() {
        super.makeInvisible();
        marker.makeInvisible();
    }

    @Override
    public void makeVisible() {
        super.makeVisible();
        marker.makeVisible();
    }
}
