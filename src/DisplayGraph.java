import javafx.geometry.Point2D;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.*;

public class DisplayGraph 
{
	// Size of Node
    static final int NODE_SIZE = 5;
    
    // Components of GUI
    private Canvas newCanvas;
    private Button uploadBtn;
    private Label instructionLbl;
    private GridPane mainGridPane;
    private TextArea resultTA;
    private ImageView newImageView;
    private GridPane graphGridPane;
    private Label graphText;
    private Label graphText2;
    private Label graphText3;
    private Label graphText4;
    private Label graphText5;
    private Label graphText6;
    
    // Used for the graph on the GUI
    private Map<Node, Point2D> nodePosMap;
    private Node uploadImgNode;
    private KnnClassification objClassify;
    private GraphImplementation objGraphImplementation;

    /**
     * Constructor
     * @param objClassify object for classifying image
     * @param objGraphImplementation Used for the graph 
     */
    public DisplayGraph(KnnClassification objClassify, GraphImplementation objGraphImplementation) 
    {
    	
        this.objClassify = objClassify;
        this.objGraphImplementation = objGraphImplementation;
        this.nodePosMap = new HashMap<>();
        setupGUI();
    }

    /**
     * Used to initialise and setup the GUI components
     */
    private void setupGUI() 
    {
    	
    	newCanvas = new Canvas(1000, 1000);
    	instructionLbl = new Label("   Upload an image to test:");
        uploadBtn = new Button("Upload Image");
        resultTA = new TextArea();
        newImageView = new ImageView();
        graphText = new Label("                                   Red Node - AI-generated images");
        graphText2 = new Label("                                   Green Node - Real images");
        graphText3 = new Label("                                   Black/Center Node - Empty Node");
        graphText4 = new Label("                                   Yellow Nodes - K Closest Nodes");
        graphText5 = new Label("                                   Green edges - Nearest Real Image Nodes");
        graphText6 = new Label("                                   Red edges - Nearest Real Image Nodes");
        
        uploadBtn.setPrefWidth(150);
        uploadBtn.setPrefHeight(100);
        resultTA.setPrefHeight(100);
        newImageView.setFitWidth(300);
        newImageView.setFitHeight(300);
        
        mainGridPane = new GridPane();
        mainGridPane.setPadding(new Insets(20));
        
        graphGridPane = new GridPane();
    }

    /**
     * Used to create the scene
     * @param newStage The main stage
     * @return The scene to be created
     */
    public Scene mainSceneHelper(Stage newStage) 
    {
    	Scene newScene = new Scene(mainGridPane, 1050, 750);
    	
    	uploadBtn.setOnAction(e -> uploadImage(newStage));
        
    	mainGridPane.add(instructionLbl, 0, 0, 2, 1);     
    	mainGridPane.add(uploadBtn, 0, 1);       
    	mainGridPane.add(newImageView, 0, 3);        
    	mainGridPane.add(newCanvas, 1, 2, 2, 2);          
    	mainGridPane.add(resultTA, 0, 4, 2, 1); 
    	mainGridPane.add(graphGridPane, 2, 0, 2, 1);
        
    	graphGridPane.add(graphText, 0, 0, 2, 1);
    	graphGridPane.add(graphText2, 0, 1);
    	graphGridPane.add(graphText3, 0, 2);
    	graphGridPane.add(graphText4, 0, 3);
    	graphGridPane.add(graphText5, 0, 4);
    	graphGridPane.add(graphText6, 0, 5);
        
        return newScene;
    }
    
    /**
     * Prepares the graph to be drawn
     * @param listNodes List of image nodes
     */
    public void graphSetup(List<Node> listNodes) 
    {
    	
    	
    	double dblWidthMidpoint = newCanvas.getWidth() / 2;
        double dblHeightMidpoint = newCanvas.getHeight() / 2;

        uploadImgNode = listNodes.get(0);

        for(Node node : listNodes) 
        {
            if("Unknown".equalsIgnoreCase(node.getLabel())) 
            {
                uploadImgNode = node;
                break;
            }
        }

        nodePosMap.put(uploadImgNode, new Point2D(dblWidthMidpoint, dblHeightMidpoint));

        double[] dblArrFeatures = TwoDimToOneDim(uploadImgNode.getGreyMatrix());
        
        List<NeighbourDistance> distancesList = new ArrayList<>();

        for(Node node : listNodes) 
        {
            if(node != uploadImgNode) 
            {
                double dblDistance = objClassify.EuclideanDistance(dblArrFeatures, TwoDimToOneDim(node.getGreyMatrix())) * 100;
                distancesList.add(new NeighbourDistance(node, dblDistance));
            }
        }

        Collections.sort(distancesList);
        
        double dblRadius = Math.min(newCanvas.getWidth(), newCanvas.getHeight()) / 3;

        int intNumCircles = 3;
        int intNodesPerCircle = (int)Math.ceil((double)distancesList.size() / intNumCircles);

        for(int i = 0; i < distancesList.size(); i++) 
        {
        	NeighbourDistance objNeighborDistance = distancesList.get(i);
            
            int intIndex = i / intNodesPerCircle;
            
            double dblCircleRadius = (intIndex + 1) * (dblRadius / intNumCircles);
            double dblAngle = 2 * Math.PI * i * 0.618;

            double dblHorizontal = Math.max(NODE_SIZE, Math.min(dblWidthMidpoint + dblCircleRadius * Math.cos(dblAngle), newCanvas.getWidth() - NODE_SIZE));
            double dblVertical = Math.max(NODE_SIZE, Math.min(dblHeightMidpoint + dblCircleRadius * Math.sin(dblAngle), newCanvas.getHeight() - NODE_SIZE));

            nodePosMap.put(objNeighborDistance.node, new Point2D(dblHorizontal, dblVertical));
        }

        sortNodes(listNodes, dblWidthMidpoint, dblHeightMidpoint, dblRadius);
    }
    
    /**
     * Sort the nodes into two groups (real and ai)
     * @param listNodes List of Nodes
     * @param dblHorizontalCenter X position of center
     * @param dblVerticalCenter Y position of center
     * @param dblRadius Radius
     */
    private void sortNodes(List<Node> listNodes, double dblHorizontalCenter, double dblVerticalCenter, double dblRadius) 
    {
        List<Node> realNodes = new ArrayList<>();
        List<Node> aiNodes = new ArrayList<>();
        
        for (Node node : listNodes) 
        {
            if (node != uploadImgNode) 
            {
                if ("real".equalsIgnoreCase(node.getLabel())) 
                {
                    realNodes.add(node);
                } 
                else 
                {
                    aiNodes.add(node);
                }
            }
        }
        
        positionNodes(realNodes, dblHorizontalCenter, dblVerticalCenter, dblRadius*0.7, Math.PI*0.25, Math.PI*0.75);
        positionNodes(aiNodes, dblHorizontalCenter, dblVerticalCenter, dblRadius*0.7, Math.PI*1.25, Math.PI*1.75);
    }


    /**
     * Used to position the nodes in the graph
     * @param listNodes List of Nodes
     * @param dblHorizontalCenter X position of center
     * @param dblVerticalCenter Y position of center
     * @param dblRadius Radius
     * @param dblInitialAngle Initial angle
     * @param dblFinalAngle Final angle
     */
    private void positionNodes(List<Node> listNodes, double dblHorizontalCenter, double dblVerticalCenter, double dblRadius, double dblInitialAngle, double dblFinalAngle) 
    {
        if(listNodes.isEmpty()) 
        {
        	return;
        }
        
        double dblAngleRange = dblFinalAngle - dblInitialAngle;
        double dblAngleStep = dblAngleRange / (listNodes.size() + 1);
        double dblInnerRadius = dblRadius * 0.4;
        double dblOuterRadius = dblRadius;
        
        for(int i = 0; i < listNodes.size(); i++) 
        {
        	double currentRadius;
            double dblAngle = dblInitialAngle + (i + 1) * dblAngleStep;
            
            if(i % 2 == 0)
            {
            	currentRadius = dblInnerRadius;
            }
            else
            {
            	currentRadius = dblOuterRadius;
            }
            
            double dblAsymmetry = 0.15 * dblRadius * (i % 3 - 1);
            
            double dblX = Math.max(NODE_SIZE, Math.min(dblHorizontalCenter + currentRadius * Math.cos(dblAngle) + dblAsymmetry, newCanvas.getWidth() - NODE_SIZE));
            double dblY = Math.max(NODE_SIZE, Math.min(dblVerticalCenter + currentRadius * Math.sin(dblAngle) + dblAsymmetry, newCanvas.getHeight() - NODE_SIZE));
            
            nodePosMap.put(listNodes.get(i), new Point2D(dblX, dblY));
        }
    }
    
    /**
     * Used to draw the graph
     */
    public void drawGraph() 
    {
    	//for drawing the graph
        GraphicsContext objGraphicsContext = newCanvas.getGraphicsContext2D();
        //clears the canvas
        objGraphicsContext.clearRect(0, 0, newCanvas.getWidth(), newCanvas.getHeight());
        //
        objGraphicsContext.setStroke(Color.color(0, 0, 0, 0.3));
        objGraphicsContext.setLineWidth(1);
        
        for(Node node : objGraphImplementation.getAllNodes()) 
        {
            Point2D initialPosition = nodePosMap.get(node);
            for(Edge edge : objGraphImplementation.getGraph(node)) 
            {
                Point2D finalPosition = nodePosMap.get(edge.node);
                objGraphicsContext.strokeLine(initialPosition.getX(), initialPosition.getY(), finalPosition.getX(), finalPosition.getY());
            }
        }
        
        for(Node node : objGraphImplementation.getAllNodes()) 
        {
            Point2D position = nodePosMap.get(node);
            double dblDistance = position.distance(newCanvas.getWidth()/2, newCanvas.getHeight()/2);
            
            if(node == uploadImgNode) 
            {
            	objGraphicsContext.setFill(Color.BLACK);
            } 
            else if("real".equalsIgnoreCase(node.getLabel())) 
            {
            	objGraphicsContext.setFill(Color.GREEN);
            } 
            else 
            {
            	objGraphicsContext.setFill(Color.RED);
            }

            objGraphicsContext.fillOval(position.getX()-NODE_SIZE, position.getY()-NODE_SIZE, NODE_SIZE*2, NODE_SIZE*2);
            
            if (node != uploadImgNode) 
            {
            	
            	objGraphicsContext.setFill(Color.BLACK);
            	
            	// Distance from center
            	objGraphicsContext.fillText(String.format("%.1f", dblDistance), position.getX()-10, position.getY()-NODE_SIZE-5);
            }
        }
    }

    /**
     * Functionality to upload the image
     * @param newStage The main stage
     */
    private void uploadImage(Stage newStage) 
    {
    	FileChooser objfileChooser = new FileChooser();
        File file = objfileChooser.showOpenDialog(newStage);

        if(file != null) 
        {
            try 
            {
                Image newImage = new Image(file.toURI().toString());
                Node newNode = new Node(newImage, "Unknown");
     
                double[][] dblMatrixGrey = newNode.getGreyMatrix();
                double[][] dblSobelMatrix = SimilarityDetection.edgeDetection(dblMatrixGrey);
                double[] dblArrFlattened = TwoDimToOneDim(dblSobelMatrix);
             
                ClassificationResult objClassificationResult = objClassify.classifyImage(dblArrFlattened);
                
                newImageView.setImage(newImage);

                resultTA.setText("Image '" + file.getName() + "' was uploaded." + "\n");
                resultTA.appendText("The image is " + String.format("%.2f", objClassificationResult.getPercentage()) + "% likely to be " + objClassificationResult.getLabel() + ".");
               
                highlightClosestNeighbours(dblArrFlattened, objClassificationResult.getLabel());
            } 
            catch(Exception e) 
            {
                System.err.println("Uploading image error");
                e.printStackTrace();
            }
        }
    }

    /**
     * Highlights the most similar nodes to the uploaded image
     * @param dblArrFeatures Array of features
     * @param strLabel Label of the node/image
     */
    private void highlightClosestNeighbours(double[] dblArrFeatures, String strLabel) 
    {
        GraphicsContext objGraphicsContext = newCanvas.getGraphicsContext2D();
        drawGraph();
        
        List<Node> listNeighbourNodes = objClassify.kNearestNeighbors(dblArrFeatures);
        Point2D positionCenter = nodePosMap.get(uploadImgNode);
        
        objGraphicsContext.setLineWidth(3);
        
        for(int i = 0; i < listNeighbourNodes.size(); i++) 
        {
        	Node newNode = listNeighbourNodes.get(i);
            Point2D newNodePosition = nodePosMap.get(newNode);

            if("real".equalsIgnoreCase(newNode.getLabel())) 
            {
            	objGraphicsContext.setStroke(Color.color(0, 1, 0));
            } 
            else 
            {
            	objGraphicsContext.setStroke(Color.color(1, 0, 0));
            }
            
            objGraphicsContext.strokeLine(positionCenter.getX(), positionCenter.getY(), newNodePosition.getX(), newNodePosition.getY());
            
            double circleSize = NODE_SIZE * 1.3;
            
            objGraphicsContext.setFill(Color.YELLOW);
            objGraphicsContext.fillOval(newNodePosition.getX()-circleSize, newNodePosition.getY()-circleSize, circleSize*2, circleSize*2);
        }
    }

   


    /**
     * Converts matrix into an array
     * @param matrixFeatures Matrix of features
     * @return An array
     */
    private double[] TwoDimToOneDim(double[][] matrixFeatures) 
    {   
        double[] dblArray = new double[matrixFeatures.length * matrixFeatures[0].length];
        int intIndex = 0;
        
        for(double[] dblRow : matrixFeatures) 
        {
            for(double dblValue : dblRow) 
            {
            	dblArray[intIndex++] = dblValue;
            }
        }
        
        return dblArray;
    }
}