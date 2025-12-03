/**
 * This class holds classification result and percentage.
 */
public class ClassificationResult 
{
    private String strLabel;
    private double dblPercentage;

    /**
     * Constructor
     * @param strLabel Label for image 
     * @param dblPercentage Value for how likely an image is real/ai-generated
     */
    public ClassificationResult(String strLabel, double dblPercentage) 
    {
        this.strLabel = strLabel;
        this.dblPercentage = dblPercentage;
    }

    /**
     * Getter for Label
     * @return Label
     */
    public String getLabel() 
    {
        return strLabel;
    }

    /**
     * Getter for the percentage
     * @return Percentage
     */
    public double getPercentage() 
    {
        return dblPercentage;
    }
}