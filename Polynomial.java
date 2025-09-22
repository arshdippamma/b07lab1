class Polynomial {
    private double coefficients[];
    
    public Polynomial() {
        this.coefficients = new double[1];
        this.coefficients[0] = 0.0;
    }

    public Polynomial(double[] arr) {
        if (arr == null || arr.length == 0) {
            this.coefficients = new double[] {0.0};
        } else {
            this.coefficients = new double[arr.length];
            for (int i = 0; i < arr.length; i++) {
                this.coefficients[i] = arr[i];
            }
        }
    }

    public Polynomial add(Polynomial poly) {
        int length = Math.max(this.coefficients.length, poly.coefficients.length);

        double[] sum = new double[length];

        double num1;
        double num2;

        for (int i = 0; i < length; i++) {
            if (i < this.coefficients.length) {
                num1 = this.coefficients[i];
            } else {
                num1 = 0.0;
            }

            if (i < poly.coefficients.length) {
                num2 = poly.coefficients[i];
            } else {
                num2 = 0.0;
            }

            sum[i] = num1 + num2;
        }

        return new Polynomial(sum);
    }

    public double evaluate(double x) {
        double ans = 0;

        for (int i = 0; i < this.coefficients.length; i++) {
            ans += this.coefficients[i] * Math.pow(x, i);
        }

        return ans;
    }

    public boolean hasRoot(double x) {
        return evaluate(x) == 0.0;
    }
}