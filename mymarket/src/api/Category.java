package api;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Objects;

/**
 * Class to implement a Category of products
 * Contains the name of the category and a set of the subcategories of it
 * Implements Serializable in order to save data in file
 * @author Miltiades Lefkopoulos
 * @author George Lefkopoulos
 */
public class Category implements Serializable {
    protected String categoryName;  //name of category
    protected HashSet<Subcategory> subcategories;   //all subcategories of the category

    /**
     * Constructor of class Category
     * Initializes the name of the category and subcategories
     * @param categoryName the name of the category
     * @author Miltiades Lefkopoulos
     */
    public Category(String categoryName){
        this.categoryName = categoryName;
        subcategories=new HashSet<Subcategory>();
    }

    /**
     * Copy constructor of class Category
     * @param cat the Category to copy
     * @author Miltiades Lefkopoulos
     */
    public Category(Category cat){
        this.categoryName=cat.getCategoryName();
        this.subcategories=cat.getSubcategories();
    }

    /**
     * Adds a subcategory to the set of subcategories of the category
     * @param newSubcategory the Subcategory to add
     * @author Miltiades Lefkopoulos
     */
    public void addSubcategory(Subcategory newSubcategory){
        subcategories.add(newSubcategory);
    }

    /**
     * Getter for the name of the category.
     * @return the name of the category
     * @author George Lefkopoulos
     */
    public String getCategoryName() {
        return categoryName;   // Getter for the name of the category
    }

    /**
     * Getter for the set of subcategories under this category.
     * @return a HashSet containing all subcategories of the category
     * @author George Lefkopoulos
     */
    public HashSet<Subcategory> getSubcategories() {
        return subcategories;   // Getter for subcategories
    }

    /**
     * Getter for the Category object itself.
     *
     * @return the current Category object
     * @author George Lefkopoulos
     */
    public Category getCategory() {
        return this;  // Getter for the current category
    }

    /**
     * Setter for the name of the category.
     *
     * @param categoryName the new name for the category
     */
    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;   // Setter for the category name
    }


    /**
     * Override equals in order to compare the name of the category when a comparison between Categories happens
     * @param o the object to compare this Category to
     * @return true if the categories have the same name, false otherwise
     * @author Miltiades Lefkopoulos
     */
    @Override
    public boolean equals(Object o) {
        if (this==o){return true;}  //same category

        if (o==null || getClass()!=o.getClass()){return false;} //category is null or comparison of different objects

        Category otherCategory = (Category) o;  //typecast object o to a Category

        return Objects.equals(categoryName, otherCategory.categoryName);    //return comparison based on name
    }

    /**
     * Override hash code in order to hash a set of categories based on their name
     * Each category's name must be unique
     * @return the hash code for this Category
     * @author Miltiades Lefkopoulos
     */
    @Override
    public int hashCode() {
        return Objects.hash(categoryName);
    }

}
