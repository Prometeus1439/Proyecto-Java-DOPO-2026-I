import java.util.*;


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
        StackingCupsSolver solve = new StackingCupsSolver(cupNumber, desiredHeight);
        
        if(!solve.isPossible()){
            return "impossible";
        }
        
        ArrayList<Integer> result = new ArrayList<>(solve.getResult());

        
        return listToString(result);
    }

    public void simulate(int cupNumber, int specifiedHeight){
    // 1. Resolver el problema
    StackingCupsSolver solver = new StackingCupsSolver(cupNumber, specifiedHeight);

    // 2. Si no hay solución → salir
    if (!solver.isPossible()) {
        System.out.println("impossible");
        return;
    }

    // 3. Crear la torre
    Tower tower = new Tower(2 * cupNumber + 1, specifiedHeight);

    // 4. Obtener alturas
    ArrayList<Integer> heights = new ArrayList<>(solver.getResult());

    // 5. Convertir alturas a copas y agregarlas
    for (int i = 0; i < heights.size(); i++) {
        int cup = (heights.get(i) + 1) / 2; // ← clave
        tower.pushCup(cup);
    }
    }   
    
    private String listToString(ArrayList<Integer> list){
        String result = "";
        
        for (int i = 0; i < list.size(); i++) {
            result += list.get(i);
            
            if (i < list.size() - 1) {
                result += " ";
            }
        }
        
        return result;
    }
    
    private int heightOfOrder(int[] order){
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