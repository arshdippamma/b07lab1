import java.io.File;

public class Driver {
    public static void main(String[] args) {
        // default zero polynomial
        Polynomial p = new Polynomial();
        System.out.println("p(3) = " + p.evaluate(3));

        // p1: 6 + 5x^3  -> coefficients {6, 5}, exponents {0, 3}
        double[] c1 = {6, 5};
        int[]    e1 = {0, 3};
        Polynomial p1 = new Polynomial(c1, e1);

        // p2: -2x - 9x^4 -> coefficients {-2, -9}, exponents {1, 4}
        double[] c2 = {-2, -9};
        int[]    e2 = {1, 4};
        Polynomial p2 = new Polynomial(c2, e2);

        // add
        Polynomial s = p1.add(p2);
        System.out.println("s(0.1) = " + s.evaluate(0.1));
        if (s.hasRoot(1)) System.out.println("1 is a root of s");
        else              System.out.println("1 is not a root of s");

        // multiply
        Polynomial m = p1.multiply(p2);
        System.out.println("m(2) = " + m.evaluate(2));

        // file I/O for p1 (save then read)
        p1.saveToFile("p1.txt");
        Polynomial p1FromFile = new Polynomial(new File("p1.txt"));
        System.out.println("p1FromFile(2) = " + p1FromFile.evaluate(2));
    }
}