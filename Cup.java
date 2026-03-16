
/**
 * Write a description of class Cup here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */

import shapes.*;

public class Cup extends Piece
{
    // instance variables - replace the example below with your own
    private static final int cupWidth = 2 * scale;
    
    private int heightCup;
    
    /**
     * Constructor for objects of class Cup
     */
    public Cup(int number)
    {
        super(number);
        this.heightCup = 2*number - 1;
        this.color = "blue";
        this.rectangle = new Rectangle();
        rectangle.changeColor(color);
        rectangle.changeSize(heightCup * scale, cupWidth);
        
    }
    
    /**
     * Obtain the height of a cup
     * 
     * @return The height of a cup
     */
    @Override
    public int getHeight(){
        return heightCup;
    }
    
    public void makeVisible(){
        rectangle.makeVisible();
    }
    
    
    @Override
    public void makeVisible(int positionX, int positionY){

        rectangle.moveHorizontal(positionX);
        rectangle.moveVertical(positionY);
        makeVisible();
    }
}