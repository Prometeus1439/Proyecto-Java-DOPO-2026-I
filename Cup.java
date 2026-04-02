
/**
 * Write a description of class Cup here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */

import shapes.*;

public class Cup extends Piece{
    // instance variables - replace the example below with your own
    private static final int THICKNESS = 3;
    private static final String[] COLORS = {"blue", "red", "green", "yellow", "magenta"};
    
    private int heightCup;
    private Rectangle leftWall;
    private Rectangle rightWall;
    private Rectangle bottom;   
    private int leftX, leftY;
    private int rightX, rightY;
    private int bottomX, bottomY;
    
    /**
     * Constructor for objects of class Cup
     */
    public Cup(int number)
    {
        super(number);
        this.heightCup = 2*number-1;
        this.width = (2 * number + 1) * scale;
        this.color = COLORS[(number - 1) % COLORS.length];
        
        this.leftWall = new Rectangle();
        this.rightWall = new Rectangle();
        this.bottom = new Rectangle();
        
        this.leftX = 70;
        this.leftY = 15;
        this.rightX = 70;
        this.rightY = 15;
        this.bottomX = 70;
        this.bottomY = 15;
        
        leftWall.changeColor(color);
        rightWall.changeColor(color);
        bottom.changeColor(color);
    
        leftWall.changeSize(heightCup * scale, THICKNESS);
        rightWall.changeSize(heightCup * scale, THICKNESS);
        bottom.changeSize(THICKNESS, width);
    }
    
    private void moveLeftWallTo(int x, int y){
        leftWall.moveHorizontal(x - leftX);
        leftWall.moveVertical(y - leftY);
        leftX = x;
        leftY = y;
    }
    
    private void moveRightWallTo(int x, int y){
        rightWall.moveHorizontal(x - rightX);
        rightWall.moveVertical(y - rightY);
        rightX = x;
        rightY = y;
    }
    
    private void moveBottomTo(int x, int y){
        bottom.moveHorizontal(x - bottomX);
        bottom.moveVertical(y - bottomY);
        bottomX = x;
        bottomY = y;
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
       
    @Override
    public void makeInvisible(){
        bottom.makeInvisible();
        leftWall.makeInvisible();
        rightWall.makeInvisible();
    }
    
    @Override
    public void makeVisible(){
        leftWall.makeVisible();
        rightWall.makeVisible();
        bottom.makeVisible();
    }
    
    @Override
    public void makeVisible(int positionX, int positionY){
        makeInvisible();
        
        leftWall.changeColor(color);
        rightWall.changeColor(color);
        bottom.changeColor(color);
        
        moveLeftWallTo(positionX, positionY);
        moveRightWallTo(positionX + width - THICKNESS, positionY);
        moveBottomTo(positionX, positionY + heightCup * scale - THICKNESS);

        makeVisible();
    }
    
    @Override
    public void setColor(String color){
        this.color = color;
        leftWall.changeColor(color);
        rightWall.changeColor(color);
        bottom.changeColor(color);
    }
}