import shapes.*;

/**
 * FearfulLid is a special type of lid.
 * - It will NOT enter the tower if its matching cup is not already in the tower.
 * - It will NOT leave the tower if it is currently covering its matching cup.
 * Visually it is drawn with a circle mark on top to distinguish it from a normal lid.
 *
 * @author Leguizamon - Trivino
 * @version 4.0
 */
public class FearfulLid extends Lid {

    private Circle marker;
    private int markerX, markerY;

    /**
     * Constructor for FearfulLid.
     *
     * @param number unique number of the lid (must match its cup number)
     */
    public FearfulLid(int number) {
        super(number);

        // Small circle mark on top to distinguish this type visually
        this.marker = new Circle();
        marker.changeColor("white");
        marker.changeSize(scale);

        this.markerX = 70;
        this.markerY = 15;
    }

    /**
     * Returns the type name of this lid.
     * @return "fearful"
     */
    public String getType() {
        return "fearful";
    }

    @Override
    public void makeVisible(int positionX, int positionY) {
        super.makeVisible(positionX, positionY);

        int centerX = positionX + (this.getWidth() / 2) - (scale / 2);
        int centerY = positionY;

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

    @Override
    public void setColor(String color) {
        super.setColor(color);
        // Marker stays white to remain visible over any background color
        marker.changeColor("white");
    }
}
