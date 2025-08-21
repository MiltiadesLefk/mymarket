package api;

import java.util.Objects;

/**
 * Class to implement a Subcategory of products
 * Contains the name of the subcategory and the metric it, kg or pieces
 * Extends Category
 * @author Miltiades Lefkopoulos
 * @author George Lefkopoulos
 */
public class Subcategory extends Category{
    private String subcategoryName; //name of subcategory
    protected Boolean isKg; //kg or pieces

    /**
     * Constructor of class Subcategory
     * Calls the constructor of Category with the category name only, initializes the name of the subcategory and sets metric to null
     * @param categoryName the name of the category to which this subcategory belongs
     * @param subcategoryName the name of the subcategory
     * @author Miltiades Lefkopoulos
     */
    public Subcategory(String categoryName, String subcategoryName)
    {
        super(categoryName);
        this.subcategoryName = subcategoryName;
        isKg=null;
    }

    /**
     * Copy constructor of class Subcategory
     * Copies a subcategory to another
     * @param sub the Subcategory
     * @author Miltiades Lefkopoulos
     */
    public Subcategory(Subcategory sub)
    {
        super(sub.getCategory());
        this.subcategoryName = sub.getSubcategoryName();
        this.isKg=sub.getIsKg();
    }

    /**
     * Gets the metric for the subcategory (kg or pieces)
     * @return true if the metric is kg, false if it is pieces, null if not set
     * @author Miltiades Lefkopoulos
     */
    public Boolean getIsKg() {
        return isKg; // Returns the metric (kg or pieces)
    }

    /**
     * Gets the name of the subcategory
     * @return the name of the subcategory
     * @author Miltiades Lefkopoulos
     */
    public String getSubcategoryName() {
        return subcategoryName; // Returns the name of the subcategory
    }

    /**
     * Sets the metric for the subcategory (kg or pieces)
     * @param isKg the metric to set; true for kg, false for pieces
     * @author Miltiades Lefkopoulos
     */
    public void setIsKg(Boolean isKg) {
        this.isKg = isKg; // Sets the metric for this subcategory
    }

    /**
     * Sets the category for this subcategory
     * @param category the Category to set
     * @author Miltiades Lefkopoulos
     */
    public void setCategory(Category category) {
        this.categoryName = category.getCategoryName(); // Sets the category name
    }

    /**
     * Override equals in order to compare the name of the subcategory when a comparison between Subcategories happens
     * @param o the object to compare with
     * @return true if the subcategories are equal, false otherwise
     * @author George Lefkopoulos
     */
    @Override
    public boolean equals(Object o) {
        if (this==o){return true;}  //same subcategory

        if (o==null || getClass()!=o.getClass()){return false;} //subcategory is null or comparison of different objects

        Subcategory otherSubcategory=(Subcategory) o;   //typecast object o to a subcategory

        return Objects.equals(subcategoryName, otherSubcategory.subcategoryName);   //return comparison based on name
    }


    /**
     * Override hash code in order to hash a set of subcategories based on their name
     * Each subcategory's name must be unique
     * @return the hash code for this subcategory
     * @author George Lefkopoulos
     */
    @Override
    public int hashCode() {
        return Objects.hash(subcategoryName);
    }
}
