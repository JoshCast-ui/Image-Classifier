/**
 * Edge class for k-NN neighbors
 * These are going to show the lines connecting the 7 closest neighbors to the uploaded node
 */
public class Edge implements Comparable<Edge> 
{
    public Node node;
    
    public double dblWeight;

    /**
     * Constructor
     * @param node Node for image
     * @param dblWeight Weight of edge
     */
    Edge(Node node, double dblWeight) 
    {
    	this.node = node;
    	this.dblWeight = dblWeight;
    }

    /**
     * Compare the weight of edges
     */
    @Override
    public int compareTo(Edge newEdge)
    {
        return Double.compare(dblWeight, newEdge.dblWeight);
    }
}