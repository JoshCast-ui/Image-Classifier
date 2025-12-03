import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Uses k-NN to classify images by comparing the uploaded image's features 
 * to the extracted features from images from the dataset. 
 * The closest images have the most similar features.
 */
public class KnnClassification 
{
    private List<Node> datasetData = new ArrayList<>();
    private int k = 7;

    /**
     * Sets the dataset
     * @param datasetData Data from the dataset of images
     */
    public void trainDataset(List<Node> datasetData) 
    {
        this.datasetData = datasetData;
    }

    /**
     * Implements k-Nearest Neighbors (k-NN) classification with a 4/7 threshold modification,
     * includes percentage calculation based on the 4/7 threshold application.
     * Returns both the classification label and the percentage.
     * References:
     * 1. Sonka, M., Hlavac, V., & Boyle, R. (2015). Image Processing, Analysis, and Machine Vision 
     *    (4th ed.). Cengage Learning. (Base k-NN algorithm)
     * 2. scikit-learn developers. (2023). Nearest Neighbors Classification. 
     *    https://scikit-learn.org/stable/modules/neighbors.html
     * 3. Modified the k-NN algorithm to use a 4/7 threshold rule (requiring ≥4 matching neighbors)
     *    instead of simple majority voting, customized for binary real/AI image discrimination.
     * @param dblArrFeatures Matrix of Features
     * @return Results of the uploaded image
     */
    public ClassificationResult classifyImage(double[] dblArrFeatures) 
    {
        if(datasetData.isEmpty()) 
        {
        	ClassificationResult result = new ClassificationResult("Invalid dataset :)", 0.0);
        	
            return result;
        }

        // Calculate distances with respect to all training images
        List<Neighbour> distance = new ArrayList<>();
        
        for(Node newNode : datasetData) 
        {
            double dblDistance = EuclideanDistance(dblArrFeatures, TwoDimToOneDim(newNode.getGreyMatrix()));
            distance.add(new Neighbour(newNode.getLabel(), dblDistance));
        }

        // Sort by distance in ascending order
        Collections.sort(distance);

        // Count real and AI-generated images in top k neighbors
        int intRealImgCount = 0;
        int intAiImgCount = 0;
        int intMinDistance = Math.min(k, distance.size());
        
        for(int i = 0; i < intMinDistance; i++) 
        {
            if("real".equalsIgnoreCase(distance.get(i).strLabel)) 
            {
            	intRealImgCount++;
            }
            else 
            {
            	intAiImgCount++;
            }
        }

        if(intRealImgCount >= 4) 
        {
            // Calculate percentage of real neighbors
            double dblPercentage = ((double) intRealImgCount / k) * 100.0;
            
            ClassificationResult result = new ClassificationResult("REAL", dblPercentage);
            
            return result;
        } 
        else 
        {
            // Calculate percentage of AI neighbors
            double dblPercentage = ((double) intAiImgCount / k) * 100.0;
            
            ClassificationResult result = new ClassificationResult("AI-GENERATED", dblPercentage);
            
            return result;
        }
    }

    /**
     * Converts a matrix (2D) into a array (1D) for k-NN algorithm
     * @param matrixNew Matrix to be converted
     * @return Array of flattened features
     */
    private double[] TwoDimToOneDim(double[][] matrixNew) 
    {
        double[] matrixConverted = new double[matrixNew.length * matrixNew[0].length];
        int intIndex = 0;
        
        for(double[] dblRow : matrixNew) 
        {
            for(double dblValue : dblRow) 
            {
            	matrixConverted[intIndex++] = dblValue;
            }
        }
        return matrixConverted;
    }

    /**
     * Calculates the euclidean distance between two arrays to identify the k closest neighbors.
     * @param dblArrOne First feature array
     * @param dblArrTwo Second feature array
     * @return Euclidean distance
     */
    double EuclideanDistance(double[] dblArrOne, double[] dblArrTwo) 
    {
    	double dblFinal;
        double dblSum = 0.0;
        double dblDifference = 0.0;
        
        for(int i = 0; i < dblArrOne.length; i++) 
        {
        	dblDifference = dblArrOne[i] - dblArrTwo[i];
        	dblSum = dblSum + Math.pow(dblDifference, 2);
        }
        
        dblFinal = Math.sqrt(dblSum);
        
        return dblFinal;
    }

    /**
     * Gets the k closest neighbors based on Euclidean distance.
     * Used for building a k-NN graph
     * @param features array of flattened features of the uploaded image
     * @return List of imageNodes representing the nearest k nearest neighbors
     */
    public List<Node> kNearestNeighbors(double[] features) 
    {
        List<Neighbour> nodeDistances = new ArrayList<>();
        for(Node node : datasetData) 
        {
            double[] dblArrNodeFeatures = TwoDimToOneDim(node.getGreyMatrix());
            double dblDistance = EuclideanDistance(features, dblArrNodeFeatures);
            
            nodeDistances.add(new Neighbour(node, dblDistance));
        }

        // Sort by distance in ascending order
        Collections.sort(nodeDistances);

        // Collect the top k imageNodes
        List<Node> nearestNodes = new ArrayList<>();
        
        for(int i = 0; i < Math.min(k, nodeDistances.size()); i++) 
        {
        	nearestNodes.add(nodeDistances.get(i).node);
        }
        return nearestNodes;
    }
}