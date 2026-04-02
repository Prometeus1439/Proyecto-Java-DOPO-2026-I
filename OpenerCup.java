import shapes.*;

/**
 * OpenerCup is a special type of cup.
 * When it is pushed into the tower, it removes all lids that are blocking its path.
 * Visually it is drawn with a darker border to distinguish it from a normal cup.
 *
 * @author Leguizamon - Trivino
 * @version 4.0
 */
public class OpenerCup extends Cup {

    private static final String BORDER_COLOR = "black";
    private Rectangle topBorder;
    private int borderX, borderY;

    /**
     * Constructor for OpenerCup.
     * Creates a cup with an extra black border on top to distinguish it visually.
     *
     * @param number unique number of the cup
     */
    public OpenerCup(int number) {
        super(number);

        // Extra rectangle on top to mark it as opener
        this.topBorder = new Rectangle();
        topBorder.changeColor(BORDER_COLOR);
        topBorder.changeSize(scale, this.width);

        this.borderX = 70;
        this.borderY = 15;
    }

    /**
     * Returns the type name of this cup.
     * @return "opener"
     */
    public String getType() {
        return "opener";
    }

    @Override
    public void makeVisible(int positionX, int positionY) {
        super.makeVisible(positionX, positionY);

        // Draw the top border mark
        topBorder.moveHorizontal(positionX - borderX);
        topBorder.moveVertical(positionY - borderY);
        borderX = positionX;
        borderY = positionY;
        topBorder.makeVisible();
    }

    @Override
    public void makeInvisible() {
        super.makeInvisible();
        topBorder.makeInvisible();
    }

    @Override
    public void makeVisible() {
        super.makeVisible();
        topBorder.makeVisible();
    }

    @Override
    public void setColor(String color) {
        super.setColor(color);
        // Keep border always black so it stands out
        topBorder.changeColor(BORDER_COLOR);
    }
}
