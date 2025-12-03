import javafx.scene.image.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * This class loads the images from the dataset, these images are use 
 * to train the program for classification using the algorithms implemented.
 */
public class LoadDataset 
{
    // Separate chaining implementation (array of linked lists)
    private LinkedList<Node>[] ArrImage;
    // Capacity of 2 (One for real images and one for AI images)
    private static final int ARRAY_CAPACITY = 2;

    /**
     * Default Constructor
     */
    public LoadDataset() 
    {
    	ArrImage = new LinkedList[ARRAY_CAPACITY];
        
        for(int i = 0; i< ARRAY_CAPACITY; i++) 
        {
        	ArrImage[i] = new LinkedList<>();
        }
    }

    /**
     * Hash function to determine which bucket (0 or 1) to use
     */
    private int hash(String strLabel) 
    {
    	if("real".equalsIgnoreCase(strLabel))
    	{
    		return 0;
    	}
    	else
    	{
    		return 1;
    	}
    }

    /**
     * Loads images into separate chaining hash table
     */
    public LinkedList<Node>[] loadDataset(File datasetDir) 
    {
        File realImgDir = new File(datasetDir, "real");
        File aiImgDir = new File(datasetDir, "ai");

        // Load real images into bucket 0
        if(realImgDir.isDirectory() && realImgDir.exists()) 
        {
            for(File file : realImgDir.listFiles()) 
            {
                if(file.getName().endsWith(".jpg") || file.getName().endsWith(".png")) 
                {
                    Image newImage = new Image(file.toURI().toString());
                    Node newNode = new Node(newImage, "real");
                    
                    ArrImage[hash("real")].add(newNode);
                }
            }
        }

        // Load AI images into bucket 1
        if(aiImgDir.isDirectory() || aiImgDir.exists()) 
        {
            for(File file : aiImgDir.listFiles()) 
            {
                if(file.getName().endsWith(".jpg") || file.getName().endsWith(".png")) 
                {
                    Image newImage = new Image(file.toURI().toString());
                    Node newNode = new Node(newImage, "ai");
                    
                    ArrImage[hash("ai")].add(newNode);
                }
            }
        }

        return ArrImage;
    }

    /**
     * Get real images from bucket 0
     */
    public List<Node> getRealImages() 
    {
    	ArrayList realImgList = new ArrayList<>(ArrImage[0]);
    	
        return realImgList;
    }

    /**
     * Get ai-generated images from bucket 1
     */
    public List<Node> getAIImages() 
    {
    	ArrayList aiImgList = new ArrayList<>(ArrImage[1]);
    	
        return aiImgList;
    }

    /**
     * Get both real and ai-generated images
     */
    public List<Node> getAllImages() 
    {
        List<Node> imgList = new ArrayList<>();
        imgList.addAll(ArrImage[0]);
        imgList.addAll(ArrImage[1]);
        
        return imgList;
    }
}