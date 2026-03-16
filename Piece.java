
/**
 * Write a description of class Piece here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
import shapes.*;

abstract class Piece
{
    protected static final int scale = 20;
    protected int number;
    protected String color;
    protected Rectangle rectangle;

    /**
     * Constructor for objects of class Piece
     */
    public Piece(int number)
    {
        this.number = number;
        this.rectangle = null;
    }

    /**
     * Obtain the number of lids or cups.
     * @return lid number
     */
    public int getNumber()
    {
        return number;
    }
    
    /**
     * Obtain the color of a lid or cup.
     * @return color string
     */
    public String getColor(){
        return color;
    }
    
    /**
     * Set the color of this lid (should match its cup).
     * @param color new color string
     */
    public void setColor(String color){
        this.color = color;
    }
    
    public void makeInvisible() {
        if (rectangle != null) {
            rectangle.makeInvisible();
        }
    }
    
    public abstract int getHeight();
    
    public abstract void makeVisible(int positionX, int positionY); 
    
    public abstract void makeVisible();
}