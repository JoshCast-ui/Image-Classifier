import javafx.application.Application;
import javafx.stage.Stage;
import java.io.File;
import java.util.LinkedList;

/**
 * Main method to run the program (Initializes the classifier, graph, and GUI, and loads the dataset)
 */
public class Main extends Application 
{
    /**
     * Starts the JavaFX application, sets up the classifier, graph, 
     * GUI, loads the dataset and displays the initial graph
     * @param primary_Stage the main stage for the JavaFX application
     */
    @Override
    public void start(Stage primaryStage) 
    {
    	KnnClassification objClassify = new KnnClassification();
    	
    	SimilarityDetection objSimilarity = new SimilarityDetection();
        
    	GraphImplementation objGraphImplementation = new GraphImplementation(objClassify, objSimilarity);
        
        LoadDataset objLoadDataset = new LoadDataset();
        
        LinkedList<Node>[] arrImage  = objLoadDataset.loadDataset(new File("data"));
        
        objClassify.trainDataset(objLoadDataset.getAllImages());
        
        // Add each image node to the graph
        for(Node imgNode : objLoadDataset.getAllImages()) 
        {
        	objGraphImplementation.insertImage(imgNode);
        }
        
        DisplayGraph objGUI = new DisplayGraph(objClassify, objGraphImplementation);
        
        objGUI.graphSetup(objLoadDataset.getAllImages());
        
        primaryStage.setScene(objGUI.mainSceneHelper(primaryStage));
        primaryStage.setTitle("AI Image Detection");
        primaryStage.show();

        objGUI.drawGraph();
    }

    /**
     * Main method that launches the GUI
     * @param args Command line arguments
     */
    public static void main(String[] args) 
    {
        Application.launch(args);
    }
}