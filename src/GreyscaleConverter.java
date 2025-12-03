import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

/**
 * This class resizes the images to grayscale and resizes them to 200x200 pixels
 * Makes 200x200 greyscale arrays for k-NN.
 */
public class GreyscaleConverter 
{
    /**
     * Resize the image to 200x200 greyscale and then
     * create a matrix to convert the image to greyscale
     * @param image The image to convert to greyscale
     * @return The greyscale matrix
     */
    public static double[][] convert(Image image) 
    {
       
    	// Standard size for all images
        int intStandardWidth = 200;
        int inStandardHeight = 200;
        
        // Resize the image
        WritableImage resizedImg = new WritableImage(intStandardWidth, inStandardHeight);
        
        // Read in all the pixels from the given image
        PixelReader pixelReader = image.getPixelReader();
        
        // Writes the pixels to an image
        PixelWriter pixelWriter = resizedImg.getPixelWriter();

        // Ratios to resize the image
        double dblResizeX = image.getWidth() / intStandardWidth;
        double dblResizeY = image.getHeight() / inStandardHeight;
        
        for(int y = 0; y < inStandardHeight; y++) 
        {
            for(int x = 0; x < intStandardWidth; x++) 
            {
            	// Original x position
                int intOldX = (int)(x * dblResizeX);
                // Original y position
                int intOldY = (int)(y * dblResizeY);
                
                // Writing a new resized image from the original image
                pixelWriter.setArgb(x, y, pixelReader.getArgb(intOldX, intOldY));
            }
        }

        // The following code converts the resized image to greyscale
        pixelReader = resizedImg.getPixelReader();
        
        double[][] dblGreyscaleMatrix = new double[inStandardHeight][intStandardWidth];
        
        for(int y = 0; y< inStandardHeight; y++) 
        {
            for(int x = 0; x < intStandardWidth; x++) 
            {
            	
                int argB = pixelReader.getArgb(x, y);
                
                // Getting the RGB components of the image
                int r = (argB >> 16) & 0xFF;
                int g = (argB >> 8) & 0xFF;
                int b = argB & 0xFF;
                
                // Calculating the greyscale value
                double grey = 0.299 * r + 0.587 * g + 0.114 * b;
                
                // Store the normalized value which is between 0.0 and 1.0
                dblGreyscaleMatrix[y][x] = grey;
            }
        }

        return dblGreyscaleMatrix;
    }
}