
/**
 * Write a description of class Piece here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
import shapes.*;

abstract class Piece
{
    protected static final int scale = 10;
    
    protected int number;
    protected String color;
    protected int width;
    protected int currentX;
    protected int currentY;

    /**
     * Constructor for objects of class Piece
     */
    public Piece(int number)
    {
        this.number = number;
        this.currentX = 70;
        this.currentY = 15;
    }
    
    /**
     * Obtain the number of lids or cups.
     * @return lid number
     */
    public int getNumber(){
        return number;
    }
    
    /**
     * Obtain the color of a lid or cup.
     * @return color string
     */
    public String getColor(){
        return color;
    }
    
    public int getWidth(){
        return width;
    }
    
    /**
     * Set the color of this lid (should match its cup).
     * @param color new color string
     */
    public abstract void setColor(String color);
    
    public abstract void makeInvisible();
        
    public abstract int getHeight();
    
    public abstract void makeVisible(int positionX, int positionY); 
    
    public abstract void makeVisible();
}