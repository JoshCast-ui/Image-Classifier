/**
 * The class stores either a label or imageNode with its distance for kNN classification.
 */
public class Neighbour implements Comparable<Neighbour> 
{
    String strLabel;
    Node node;
    double dblDistance;

    /**
     * Constructor
     * @param strLabel Label for iamges
     * @param dblDistance Distance between nodes
     */
    public Neighbour(String strLabel, double dblDistance) 
    {
    	this.strLabel = strLabel;
    	this.dblDistance = dblDistance;
        this.node = null;
    }

    /**
     * Constructor
     * @param node Image nodes
     * @param dblDistance Distance between nodes
     */
    public Neighbour(Node node, double dblDistance) 
    {
    	this.node = node;
        this.strLabel = node.getLabel();
        this.dblDistance = dblDistance;
    }

    /**
     * Compare distances of nodess
     */
    @Override
    public int compareTo(Neighbour neighbor) 
    {
        return Double.compare(dblDistance, neighbor.dblDistance);
    }
}