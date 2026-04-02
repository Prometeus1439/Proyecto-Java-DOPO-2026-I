import shapes.*;

public class Lid extends Piece
{
    private static final int heightLid = 1;
    private Rectangle rectangle;
    
    /**
     * Constructor for objects of class Lid.
     * The lid's color matches its corresponding cup.
     *
     * @param number   number matching the cup
     * @param heightCup height of the corresponding cup (not used, lid is always 1)
     */
    public Lid(int number)
    {
        super(number);
        this.width = number * scale;
        this.color = "black"; // default, se puede cambiar con setColor
        this.rectangle = new Rectangle();
        
        rectangle.changeColor(color);
        rectangle.changeSize(heightLid * scale, width);
        makeVisible();
        
    }
    
    /**
     * Obtain the height of the Lid (always 1).
     * @return 1
     */
    public int getHeight(){
        return heightLid;
    }
    
    public void makeVisible(){
        rectangle.makeVisible();
    }
    
    @Override
    public void makeVisible(int positionX, int positionY){
        moveTo(positionX, positionY);
        makeVisible();
    }
    
    private void moveTo(int newX, int newY){
        rectangle.moveHorizontal(newX - currentX);
        rectangle.moveVertical(newY - currentY);
        currentX = newX;
        currentY = newY;
    }
    
    @Override
    public void setColor(String color){
        this.color = color;
        rectangle.changeColor(color);
    }
    
    @Override
    public void makeInvisible()
    {
        rectangle.makeInvisible();
    }
}