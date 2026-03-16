
/**
 * Write a description of class TowerContest here.
 * 
 * @author (your name) 
 * @version (a version number or a date)
 */
public class TowerContest
{
    /**
     * This method checks if is possible to create a tower with a specified number of cups and height
     * 
     * @param cupNumber, desiredHeight
     * 
     * @return a string saying impossible if is not possible to build the tower 
     */
    
    public String solve(int cupNumber, int desiredHeight){
        int[] arrCups = new int[cupNumber];
        boolean[] usedCups = new boolean[cupNumber + 1];
        
        return searchOrder(cupNumber, desiredHeight, arrCups, usedCups, 0);
    }

    /**
     * An example of a method - replace this comment with your own
     * 
     * @param  y   a sample parameter for a method
     * @return     the sum of x and y 
     */
    public void simulate(int cupNumber, int specifiedHeight){
        
    }
    
    /**
     * Checks if exists a combination that obtains the desired height. 
     * If the result is positive it returns a string with the order of cups to reach that height, otherwise returns impossible.
     * 
     */
    private String searchOrder(int cupNumber, int desiredHeight, int[] order, boolean[] used, int position) {
        if (position == cupNumber) {
            int height = heightOfOrder(order);
            
            if (height == desiredHeight){
                return orderToString(order);
            }
            
            return "impossible";
            
        }
        
        for (int cup = 1; cup <= cupNumber; cup++) {
            if (!used[cup]) {
                order[position] = cup;
                used[cup] = true;
                String answer = searchOrder(cupNumber, desiredHeight, order, used, position + 1);
                
                if (!answer.equals("impossible")) {
                    return answer;
                }
                used[cup] = false;
            }
        }
        
        return "impossible";
    }

    
    private String orderToString(int[] order){
        String result = "";
        
        for (int i = 0; i < order.length; i++) {
            int height = 2 * order[i] - 1;
            result += height;
            
            if (i < order.length - 1) {
                result += " ";
            }
        }
        
        return result;
    }
    
    public int heightOfOrder(int[] order){
        if (order == null || order.length == 0) {
            return 0;
        }
        
        int previousCup = order[0];
        int currentBase = 0;
        int currentTop = 2 * previousCup - 1;
        int maxHeight = currentTop;
        
        for (int i = 1; i < order.length; i++) {
            int currentCup = order[i];
            int heightCup = 2 * currentCup - 1;
            
            if (currentCup < previousCup) {
                currentBase = currentBase + 1;
            } 
            else{
                currentBase = currentTop;
            }
            
            currentTop = currentBase + heightCup;
            
            if (currentTop > maxHeight) {
                maxHeight = currentTop;
            }
            previousCup = currentCup;
        }
    
        return maxHeight;
    
    }

}