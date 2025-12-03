
/**
 * Class for the distance between neighbours
 */
public class NeighbourDistance implements Comparable<NeighbourDistance> 
{
	Node node;
    double dblDistance;
    
    /**
     * Constructor
     * @param node Image node
     * @param dblDistance Distance
     */
    public NeighbourDistance(Node node, double dblDistance) 
    {
        this.node = node;
        this.dblDistance = dblDistance;
    }
    
    /**
     * Compares the distance between nodes
     */
    @Override
    public int compareTo(NeighbourDistance newObj) 
    {
        return Double.compare(dblDistance, newObj.dblDistance);
    }
}