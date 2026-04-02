import shapes.*;

/**
 * CrazyLid is a special type of lid.
 * Instead of being placed on top of its matching cup, it is placed at the BASE
 * of the tower (position 0 in the stack).
 * Visually it is drawn with a different color pattern (crossed rectangle) to stand out.
 *
 * @author Leguizamon - Trivino
 * @version 4.0
 */
public class CrazyLid extends Lid {

    private Rectangle crossMark;
    private int crossX, crossY;

    /**
     * Constructor for CrazyLid.
     *
     * @param number unique number of the lid (should match a cup number)
     */
    public CrazyLid(int number) {
        super(number);

        // A horizontal bar across the lid as a visual marker
        this.crossMark = new Rectangle();
        crossMark.changeColor("black");
        crossMark.changeSize(2, this.getWidth());

        this.crossX = 70;
        this.crossY = 15;
    }

    /**
     * Returns the type name of this lid.
     * @return "crazy"
     */
    public String getType() {
        return "crazy";
    }

    @Override
    public void makeVisible(int positionX, int positionY) {
        super.makeVisible(positionX, positionY);

        // Draw the cross mark centered vertically on the lid
        int centerY = positionY + (getHeight() * scale / 2) - 1;

        crossMark.moveHorizontal(positionX - crossX);
        crossMark.moveVertical(centerY - crossY);
        crossX = positionX;
        crossY = centerY;
        crossMark.makeVisible();
    }

    @Override
    public void makeInvisible() {
        super.makeInvisible();
        crossMark.makeInvisible();
    }

    @Override
    public void makeVisible() {
        super.makeVisible();
        crossMark.makeVisible();
    }

    @Override
    public void setColor(String color) {
        super.setColor(color);
        // Keep the mark in black so it is always visible
        crossMark.changeColor("black");
    }
}
