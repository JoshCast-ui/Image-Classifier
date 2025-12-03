import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/**
* This class gets graph components ready
* The graph is a representation of the KNN classification
* The nodes highlighted are the nodes closest (most similar) to the uploaded image
* 
* Reference: Tan, P. N., Steinbach, M., & Kumar, V. (2016). 
* Introduction to Data Mining (2nd ed.). Pearson. (Graph-based k-NN)
*/
public class GraphImplementation
{
    // List of all nodes in the graph
    List<Node> nodeList = new ArrayList<>();
    
    // Adjacency list representation of edges
    List<List<Edge>> edgesList = new ArrayList<>();
    
    // Number of nearest neighbors to consider
    int k = 7; 
    
    // Classifier used for distance calculations
    KnnClassification objClassifier;
     
    SimilarityDetection objSimilarity;

    /**
     * Constructor
     * @param objClassifier Used to classify images
     * @param objSimilarity Used to check similarity
     */
    public GraphImplementation(KnnClassification objClassifier, SimilarityDetection objSimilarity) 
    {
    	this.objClassifier = objClassifier;
        this.objSimilarity = objSimilarity;
    }
    
    /**
     * Getter for nodes
     * @return All nodes in the graph 
     */
    public List<Node> getAllNodes() 
    {
        return new ArrayList<>(nodeList);
    }

    /**
     * Getter for edges
     * @return List of edges
     */
    public List<Edge> getAllEdges() 
    {
    	List<Edge> listEdge = new ArrayList<>();
        
        for(List<Edge> edges : edgesList) 
        {
        	listEdge.addAll(edges);
        }
        
        return listEdge;
    }

    /**
     * Inserts an image to the graph and finds its k nearest neighbors
     * @param node Image to be inserted
     */
    public void insertImage(Node node) 
    {
        if(node == null) 
        {
            throw new NullPointerException("Invalid Node");
        }
        
        nodeList.add(node);
        edgesList.add(new ArrayList<>());
        
        updateEdgesForKNN(node);
    }

    /**
     * Updates edges for a new node using Euclidean distance with threshold optimization
     * @param node Image to be added
     */
    public void updateEdgesForKNN(Node node) 
    {
    	int newNodeIndex = nodeList.size() - 1;

        List<Edge> newEdges = new ArrayList<>();

        double[][] matrixSobel = objSimilarity.edgeDetection(node.getGreyMatrix());
        double[] arrFeatures = flatten(matrixSobel);
        double maximumDistance = Double.MAX_VALUE;

        for(int i = 0; i < nodeList.size() - 1; i++) 
        {
            Node newNode = nodeList.get(i);

            double[][] newMatrixSobel = objSimilarity.edgeDetection(newNode.getGreyMatrix());
            double[] newArrFeatures = flatten(newMatrixSobel);

            double dblDistance = objClassifier.EuclideanDistance(arrFeatures, newArrFeatures);

            if(dblDistance < maximumDistance) 
            {
                newEdges.add(new Edge(newNode, dblDistance));

                if(newEdges.size() > k) 
                {
                    newEdges.sort(Comparator.naturalOrder());
                    newEdges.remove(k);
                    maximumDistance = newEdges.get(k - 1).dblWeight;
                }
            }
        }

        edgesList.set(newNodeIndex, newEdges);
    }
    
    /**
     * Gets images by class for visualization 
     * @param intIndex 0 for real image, 1 for ai-generated image
     * @return List of nodes
     */
    public LinkedList<Node> getImages(int intIndex) 
    {
        LinkedList<Node> result = new LinkedList<>();
        
        for (Node node : nodeList) 
        {
            if (intIndex == 0 && "real".equalsIgnoreCase(node.getLabel())) 
            {
                result.add(node);
                
            } 
            else if (intIndex == 1 && !"real".equalsIgnoreCase(node.getLabel())) 
            {
            	
                result.add(node);
            }
            else
            {
            	System.err.println("Invalid node");
            }
        }
        return result;
    }

    /**
     * Gets k nearest neighbors for an image
     * @param node Node to get neighbours
     * @return The neighbours of the node
     */
    public List<Node> getKNN(Node node) 
    {
        int intTemp = nodeList.indexOf(node);
        
        if (intTemp == -1) 
        {
        	return Collections.emptyList();
        }
        
        List<Node> neighbours = new ArrayList<>();
        
        for(Edge edge : edgesList.get(intTemp)) 
        {
        	neighbours.add(edge.node);
        }
        
        return neighbours;
    }
    
    /**
     * Gets Graph to display around a node
     * @param node Node of the uploaded image
     * @return List of edges
     */
    public List<Edge> getGraph(Node node) 
    {
    	 int intIndex = 0;
    	 
    	 intIndex = nodeList.indexOf(node);
         
         if(intIndex >= 0)
         {
        	 return edgesList.get(intIndex);
         }
         else
         {
        	 return Collections.emptyList();
         }
    }
    
    /**
     * Flattens 2D features to 1D for distance calculation
     * @param matrixFeatures Matrix to convert
     * @return Flattened version of the matrix
     */
    public double[] flatten(double[][] matrixFeatures)
    {
        double[] dblArrConverted = new double[matrixFeatures.length * matrixFeatures[0].length];
        
        int intIndex = 0;
        
        for(double[] dblArrRow : matrixFeatures) 
        {
            for(double val : dblArrRow) 
            {
            	dblArrConverted[intIndex++] = val;
            }
        }
        
        return dblArrConverted;
    }
}

