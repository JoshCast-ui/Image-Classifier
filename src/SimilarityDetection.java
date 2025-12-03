/**
 * Applies the Sobel edge detection algorithm to find edges
 */
public class SimilarityDetection
{
    /**
     * Detects edges using Sobel Edge Detection for both horizontal and vertical
     * Reference:
     * 1. Sonka, M. , Hlavac, V., & Boyle, R. (2015). Image Processing, Analysis, and Machine Vision
     * @param dblGreyscaleMatrix Greyscale matrix
     * @return Matrix which contains edge strength
     */
    public static double[][] edgeDetection(double[][] dblGreyscaleMatrix) 
    {
    	
    	// These two sobel kernels are used to estimate derivatives
    	// This kernel detects vertical edges, which is the change in the horizontal direction
    	int[][] matrixHorizontalKernal = {{-1, 0, 1},{-2, 0, 2},{-1, 0, 1}};

        // This kernel detects horizontal edges, which is the change in the vertical direction
    	int[][] matrixVerticalKernel = {{-1, -2, -1},{0, 0, 0},{1, 2, 1}};
    	
    	// Lengths of the greyscale matrix
        int intImgWidth = dblGreyscaleMatrix.length;
        int intImgHeight = dblGreyscaleMatrix[0].length;
        
        // Used to store the components of the gradient
        double dblHorizontalGradient;
        double dblVerticalGradient;

        // This matrix stores the edges found in this process
        double[][] matrixEdges = new double[intImgWidth][intImgHeight];

        // The following code processes each pixel, except the edges and the borders of the image
        for(int x = 1; x< intImgWidth - 1; x++) 
        {
            for(int y = 1; y < intImgHeight - 1; y++) 
            {   
                // Resets value for each loop
                dblHorizontalGradient = 0.0;
                dblVerticalGradient = 0.0;

                // The following uses the Sobel kernels
                for(int i = -1; i <= 1; i++) 
                {
                	
                    for(int j = -1; j <= 1; j++) 
                    {
                        double dblPixel = dblGreyscaleMatrix[y + j][x + i];
                        
                        // Finds the x component of the gradient,
                        // the x-gradient detects vertical edges
                        dblHorizontalGradient = dblHorizontalGradient + (dblPixel *  matrixHorizontalKernal[i + 1][j + 1]);
                        
                        // finds the y component of the gradient,
                        // the y-gradient detects horizontal edges
                        dblVerticalGradient = dblVerticalGradient + (dblPixel *  matrixVerticalKernel[i + 1][j + 1]);
                    }
                }
                
                // Edge strength for the gradient
                matrixEdges[y][x] = Math.sqrt((dblVerticalGradient * dblVerticalGradient) + (dblHorizontalGradient * dblHorizontalGradient)); // basically sqrt(x^2 + y^2)
            }
        }
        
        return matrixEdges;
    }
}
