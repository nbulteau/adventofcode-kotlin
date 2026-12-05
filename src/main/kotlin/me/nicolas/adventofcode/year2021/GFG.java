package me.nicolas.adventofcode.year2021;// Java program for implementation
// of Lagrange's Interpolation

class GFG {

    // To represent a data point
// corresponding to x and y = f(x)
    static class Data {
        final int x;
        final int y;

        public Data(int x, int y) {
            super();
            this.x = x;
            this.y = y;
        }

    }

    ;

    // function to interpolate the given
// data points using Lagrange's formula
// xi corresponds to the new data point
// whose value is to be obtained n 
// represents the number of known data points
    static double interpolate(Data f[], int xi, int n) {
        double result = 0; // Initialize result

        for (int i = 0; i < n; i++) {
            // Compute individual terms of above formula
            double term = f[i].y;
            for (int j = 0; j < n; j++) {
                if (j != i)
                    term = term * (xi - f[j].x) / (f[i].x - f[j].x);
            }

            // Add current term to result
            result += term;
        }

        return result;
    }

    // Driver code
    public static void main(String[] args) {
        // creating an array of 4 known data points
        Data f[] = {
                new Data(6, 16),
                new Data(10, 50),
                new Data(50, 1594),
                new Data(100, 6536),
                new Data(500, 167004),
                new Data(1000, 668697)

        };

        // Using the interpolate function to obtain
        // a data point corresponding to x=3
        System.out.print("Value of f(3) is : " +
                (int) interpolate(f, 5000, 4));
    }
}

// This code is contributed by 29AjayKumar
