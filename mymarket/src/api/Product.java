package api;

import java.io.Serializable;

/**
 * Class to implement a Product
 * Contains the ID, title, the description, the category, the subcategory, the price, times sold, the metric (kg or pieces) of a product, and whether it is set as deleted or not
 * Implements Serializable in order to save data in file
 * @author George Lefkopoulos
 */
public class Product implements Serializable
{
    int id;
    protected String title, description;
    protected Subcategory subcategory;
    protected int price;    // in cents
    protected int timesSold;
    protected boolean deleted;

    /**
     * Constructor of class Product
     * Initializes all the info of a product
     * @param title the title of the product
     * @param description the description of the product
     * @param subcategory the subcategory of the product
     * @param price the price of the product in cents
     * @param id the unique identifier of the product
     * @author George Lefkopoulos
     */
    public Product(String title, String description, Subcategory subcategory, int price, int id) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subcategory=subcategory;
        this.price = price;
        this.timesSold = 0;
        this.deleted = false;
    }

    /**
     * Getter for the title of the product.
     * @return the title of the product
     */
    public String getTitle() {
        return title;
    }

    /**
     * Getter for the price of the product.
     * @return the price of the product in cents
     * @author George Lefkopoulos
     */
    public int getPrice() {
        return price;
    }

    /**
     * Getter for the deleted status of the product.
     * @return true if the product is marked as deleted, false otherwise
     * @author George Lefkopoulos
     */
    public boolean isDeleted() {
        return deleted;
    }

    /**
     * Getter for the number of times the product has been sold.
     * @return the number of times the product has been sold
     * @author George Lefkopoulos
     */
    public int getTimesSold() {
        return timesSold;
    }

    /**
     * Getter for the unique identifier of the product.
     * @return the ID of the product
     * @author George Lefkopoulos
     */
    public int getId() {
        return id;
    }

    /**
     * Getter for the description of the product.
     * @return the description of the product
     * @author George Lefkopoulos
     */
    public String getDescription() {
        return description;
    }

    /**
     * Getter for the subcategory of the product.
     * @return the subcategory of the product
     * @author George Lefkopoulos
     */
    public Subcategory getSubcategory() {
        return subcategory;
    }

    /**
     * Setter for the title of the product.
     * @param title the new title of the product
     * @author George Lefkopoulos
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Setter for the description of the product.
     * @param description the new description of the product
     * @author George Lefkopoulos
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Setter for the subcategory of the product.
     * @param subcategory the new subcategory of the product
     * @author George Lefkopoulos
     */
    public void setSubcategory(Subcategory subcategory) {
        this.subcategory = subcategory;
    }

    /**
     * Setter for the price of the product.
     * @param price the new price of the product in cents
     * @author George Lefkopoulos
     */
    public void setPrice(int price) {
        this.price = price;
    }

    /**
     * Reverts the deleted status of the product (toggles it).
     * @author George Lefkopoulos
     */
    public void revertDeleted() {deleted = !deleted;}

    /**
     * Increases the number of times a product have been sold
     * @author George Lefkopoulos
     */
    public void increaseTimesSold() {timesSold++;} //increase times product is sold
}