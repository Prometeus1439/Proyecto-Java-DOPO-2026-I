import java.util.*;

public class StackingCupsSolver {

    private int n;
    private long h;
    private List<Integer> result;
    private boolean possible;

    public StackingCupsSolver(int n, long h) {
        this.n = n;
        this.h = h;
        solve(n, h);
    }

    private void solve(int n, long h) {
        long base = 2L * n - 1;
        long maxExtra = (long)(n - 1) * (n - 1);

        // 🔴 Caso imposible especial: h = n^2 - 2
        if (h == (long)n * n - 2) {
            possible = false;
            return;
        }

        // 🔴 Caso especial: h = 2n + 1
        if (h == 2L * n + 1) {
            Deque<Integer> dq = new ArrayDeque<>();

            dq.add(n);  // copa más grande
            dq.add(2);  // luego la 2

            for (int i = n - 1; i >= 3; i--) {
                dq.addLast(i);
            }

            dq.addLast(1);  // al final la más pequeña

            result = new ArrayList<>();
            for (int idx : dq) {
                result.add(2 * idx - 1);
            }

            possible = true;
            return;
        }

        long S = h - base;

        // Validación general
        if (S < 0 || S > maxExtra) {
            possible = false;
            return;
        }

        boolean[] x = new boolean[n + 1];

        // Greedy para subset de impares
        for (int i = n - 1; i >= 1; i--) {
            long val = 2L * i - 1;
            if (val <= S) {
                x[i] = true;
                S -= val;
            }
        }

        if (S != 0) {
            possible = false;
            return;
        }

        // Construcción de la permutación
        Deque<Integer> dq = new ArrayDeque<>();
        dq.add(n);

        for (int i = n - 1; i >= 1; i--) {
            if (x[i]) {
                dq.addFirst(i);
            } else {
                dq.addLast(i);
            }
        }

        result = new ArrayList<>();
        for (int idx : dq) {
            result.add(2 * idx - 1); // convertir a alturas reales
        }

        possible = true;
    }

    public boolean isPossible() {
        return possible;
    }

    public List<Integer> getResult() {
        return result;
    }
    
     public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        int n = sc.nextInt();
        long h = sc.nextLong();

        StackingCupsSolver solver = new StackingCupsSolver(n, h);

        if (!solver.isPossible()) {
            System.out.println("impossible");
        } else {
            List<Integer> res = solver.getResult();
            for (int i = 0; i < res.size(); i++) {
                System.out.print(res.get(i));
                if (i < res.size() - 1) System.out.print(" ");
            }
            System.out.println();
        }
    }
}
 