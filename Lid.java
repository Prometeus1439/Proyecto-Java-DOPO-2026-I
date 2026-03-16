import shapes.*;

public class Lid extends Piece
{
    private static final int lidWidth = 2 * scale;
    private int heightLid;
    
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
        this.heightLid = 1;
        this.color = "black"; // default, se puede cambiar con setColor
        this.rectangle = new Rectangle();
        
        rectangle.changeColor(color);
        rectangle.changeSize(heightLid * scale, lidWidth);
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
        
        rectangle.moveHorizontal(positionX);
        rectangle.moveVertical(positionY);
        makeVisible();
    }
}