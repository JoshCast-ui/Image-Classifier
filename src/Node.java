import javafx.scene.image.Image;

/**
 * Node class to store the image and the image label
 */
public class Node 
{
	// Variable for the image itself
    private Image image;
    // Label for whether an image is real or ai-genereated
    private String strImgLabel;
    // Variable for the matrix features
    private double[][] dblGreyMatrix;

    /**
     * Constructor
     * @param image An image
     * @param strImgLabel Label for whether the image is real or ai-generated
     */
    public Node(Image image, String strImgLabel) 
    {
    	
    	this.image = image;
    	this.strImgLabel = strImgLabel;
        
    	// Applies the greyscale converter to prepares images for the similarity detection algorithms
    	dblGreyMatrix = GreyscaleConverter.convert(image);
    }
    
    /**
     * Getter for the image
     * @return The current image
     */
    public Image getImage() 
    {
    	return image; 
    }
    
    /**
     * Getter for the image label
     * @return The label of the image
     */
    public String getLabel() 
    {
    	return strImgLabel; 
    }
    
    /**
     * Getter for the grey matrix
     * @return
     */
    public double[][] getGreyMatrix() 
    {
    	return dblGreyMatrix;
    }

    /**
     * Setter for the image label
     * @param label The label of the image to be set
     */
    public void setLabel(String strImgLabel) 
    {
        this.strImgLabel = strImgLabel;
    }
}