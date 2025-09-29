import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

class Polynomial {
    private double nonZeroCoefficients[];
    private int exponents[];
    
    public Polynomial() {
        this.nonZeroCoefficients = new double[1];
        this.nonZeroCoefficients[0] = 0.0;
        this.exponents = new int[1];
        this.exponents[0] = 0;
    }

    public Polynomial(double[] coefficientsArray, int[] exponentsArray) {
        if (coefficientsArray == null || coefficientsArray.length == 0 || exponentsArray == null || exponentsArray.length == 0) {
            this.nonZeroCoefficients = new double[] {0.0};
            this.exponents = new int[] {0};

            return;
        }

        if (coefficientsArray.length != exponentsArray.length) {
            System.out.println("Must have same number of coefficients and exponents");

            this.nonZeroCoefficients = new double[]{0.0};
            this.exponents = new int[]{0};

            return;
        }

        int count = 0;

        for (int i = 0; i < coefficientsArray.length; i++) {
            if (coefficientsArray[i] != 0.0)
                count++;
        }

        if (count == 0) {
            this.nonZeroCoefficients = new double[] {0.0};
            this.exponents = new int[] {0};

            return;
        }

        this.nonZeroCoefficients = new double[count];
        this.exponents = new int[count];
        count = 0;

        for (int i = 0; i < coefficientsArray.length; i++) {
            if (coefficientsArray[i] != 0.0) {
                this.nonZeroCoefficients[count] = coefficientsArray[i];
                this.exponents[count] = exponentsArray[i];
                count++;
            }
        }
    }

    public Polynomial(File file) {
        ArrayList<Double> coefficientsList = new ArrayList<>();
        ArrayList<Integer> exponentsList = new ArrayList<>();

        try (Scanner scan = new Scanner(file)) {
            if (scan.hasNextLine()) {
                String line = scan.nextLine().trim();

                line = line.replace("+", " +");
                line = line.replace("-", " -");

                String[] terms = line.split("\\s+");

                for (int i = 0; i < terms.length; i++) {
                    if (terms[i].isEmpty())
                        continue;

                    double coefficient = 0;
                    int exponent = 0;

                    if (terms[i].contains("x")) {
                        String[] splitTerm = terms[i].split("x");

                        if (splitTerm[0].equals("") || splitTerm[0].equals("+")) {
                            coefficient = 1.0;
                        } else if (splitTerm[0].equals("-")) {
                            coefficient = -1.0;
                        } else {
                            coefficient = Double.parseDouble(splitTerm[0]);
                        }

                        if (splitTerm.length == 1 || splitTerm[1].equals("")) {
                            exponent = 1;
                        } else {
                            exponent = Integer.parseInt(splitTerm[1]);
                        }
                    } else {
                        coefficient = Double.parseDouble(terms[i]);
                        exponent = 0;
                    }

                    coefficientsList.add(coefficient);
                    exponentsList.add(exponent);
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());

            this.nonZeroCoefficients = new double[]{0.0};
            this.exponents = new int[]{0};

            return;
        }

        if (coefficientsList.isEmpty()) {
            this.nonZeroCoefficients = new double[]{0.0};
            this.exponents = new int[]{0};

            return;
        }

        this.nonZeroCoefficients = new double[coefficientsList.size()];
        this.exponents = new int[exponentsList.size()];

        for (int i = 0; i < coefficientsList.size(); i++) {
            this.nonZeroCoefficients[i] = coefficientsList.get(i);
            this.exponents[i] = exponentsList.get(i);
        }
    }

    public Polynomial add(Polynomial poly) {
        int thisLength = this.nonZeroCoefficients.length;
        int polyLength = poly.nonZeroCoefficients.length;
        
        double[] tempCoefficients = new double[thisLength + polyLength];
        int[] tempExponents = new int[thisLength + polyLength];

        int count = 0, i = 0, j = 0;

        while (i < thisLength || j < polyLength) {
            if (j >= polyLength || (i < thisLength && this.exponents[i] < poly.exponents[j])) {
                tempCoefficients[count] = this.nonZeroCoefficients[i];
                tempExponents[count] = this.exponents[i];
                
                count++;
                i++;
            } else if (i >= thisLength || poly.exponents[j] < this.exponents[i]) {
                tempCoefficients[count] = poly.nonZeroCoefficients[j];
                tempExponents[count] = poly.exponents[j];

                count++;
                j++;
            } else {
                double sum = this.nonZeroCoefficients[i] + poly.nonZeroCoefficients[j];

                if (sum != 0.0) {
                    tempCoefficients[count] = sum;
                    tempExponents[count] = this.exponents[i];

                    count++;
                }
                
                i++;
                j++;
            }
        }

        if (count == 0)
            return new Polynomial();
        
        double[] sumCoefficients = new double[count];
        int[] sumExponents = new int [count];

        for (int k = 0; k < count; k++) {
            sumCoefficients[k] = tempCoefficients[k];
            sumExponents[k] = tempExponents[k];
        }

        return new Polynomial(sumCoefficients, sumExponents);
    }

    public double evaluate(double x) {
        double ans = 0.0;

        for (int i = 0; i < this.nonZeroCoefficients.length; i++) {
            ans += this.nonZeroCoefficients[i] * Math.pow(x, this.exponents[i]);
        }

        return ans;
    }

    public boolean hasRoot(double x) {
        return Math.abs(evaluate(x)) < 1e-9; // Avoid rounding errors by giving a tolerance of +/- 0.000000001
    }

    public Polynomial multiply(Polynomial poly) {
        int thisLength = this.nonZeroCoefficients.length;
        int polyLength = poly.nonZeroCoefficients.length;

        double[] tempCoefficients = new double[thisLength * polyLength];
        int[] tempExponents = new int[thisLength * polyLength];
        int count = 0;

        for (int i = 0; i < thisLength; i++) {
            for (int j = 0; j < polyLength; j++) {
                double currentCoefficient = this.nonZeroCoefficients[i] * poly.nonZeroCoefficients[j];
                int currentExponent = this.exponents[i] + poly.exponents[j];

                boolean isMerged = false;

                for (int k = 0; k < count; k++) {
                    if (tempExponents[k] == currentExponent) {
                        tempCoefficients[k] += currentCoefficient;
                        isMerged = true;

                        break;
                    }
                }

                if (!isMerged) {
                    tempCoefficients[count] = currentCoefficient;
                    tempExponents[count] = currentExponent;

                    count++;
                }
            }
        }

        int numNonZero = 0;
        
        for (int i = 0; i < count; i++) {
            if (tempCoefficients[i] != 0.0)
                numNonZero++;
        }

        if (numNonZero == 0)
            return new Polynomial();
        
        double[] productCoefficients = new double[numNonZero];
        int[] productExponents = new int[numNonZero];

        int index = 0;

        for (int i = 0; i < count; i++) {
            if (tempCoefficients[i] != 0.0) {
                productCoefficients[index] = tempCoefficients[i];
                productExponents[index] = tempExponents[i];
                index++;
            }
        }

        return new Polynomial(productCoefficients, productExponents);
    }

    private String termToString(double coefficient, int exponent) {
        if (exponent == 0) {
            return String.valueOf((int)coefficient);
        } else {
            String coefficientPart;
            
            if (coefficient == 1.0) {
                coefficientPart = "";
            } else if (coefficient == -1.0) {
                coefficientPart = "-";
            } else {
                coefficientPart = String.valueOf((int)coefficient);
            }

            if (exponent == 1)
                return coefficientPart + "x";
            else
                return coefficientPart + "x" + exponent;
        }
    }

    public void saveToFile(String fileName) {
        try (FileWriter writer = new FileWriter(fileName)) {
            String result = "";

            for (int i = 0; i < this.nonZeroCoefficients.length; i++) {
                double coefficient = this.nonZeroCoefficients[i];
                int exponent = this.exponents[i];

                if (coefficient == 0.0)
                    continue;

                if (i == 0) {
                    result += termToString(coefficient, exponent);
                } else {
                    if (coefficient > 0) {
                        result += "+" + termToString(coefficient, exponent);
                    } else {
                        result += termToString(coefficient, exponent);
                    }
                }
            }

            writer.write(result);
        } catch (IOException e) {
            System.out.println("Error occurred while saving polynomial to file: " + e.getMessage());
        }
    }
}