package api;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

/**
 * Class to implement the Inventory of the eshop
 * Contains the products and the stock of them, and all the categories
 * Implements Serializable in order to save data in file
 * @author Miltiades Lefkopoulos
 * @author George Lefkopoulos
 */
public class Inventory implements Serializable {
    protected HashMap<Integer, Product> products;
    protected HashMap<Integer, Integer> stock;
    protected HashSet<Category> categories;
    private int counter;   //counter so each product has unique id, increasing on each product
    public static final int MAX_PRICE = 999999; // in cents
    public static final int MAX_ITEMS = 9999;
    public static final int MAX_GRAMS = 999999; // almost 1 tonne

    /**
     * Constructor for the Inventory
     * Creates the products, the stock, and the categories
     * Initializes the products, the stock, and the categories
     * @author Miltiades Lefkopoulos
     */
    public Inventory() {
        products = new HashMap<Integer, Product>();
        stock = new HashMap<Integer, Integer>();
        categories = new HashSet<Category>();
        counter = 1;  //start counter

        File resources_folder = new File("resources");
        if (!resources_folder.exists())  //resources folder does not exist
            resources_folder.mkdir();   //make the folder
    }

    /**
     * Clears the inventory
     * @author George Lefkopoulos
     */
    public void clear() {
        products = new HashMap<Integer, Product>();
        stock = new HashMap<Integer, Integer>();
        categories = new HashSet<Category>();
        counter = 0;  //start counter
    }

    /**
     * Initializes the inventory by reading files
     * Initializes the products, the stock, and the categories
     * @author George Lefkopoulos
     */
    public void ini() {
        readCategoriesSubcategories();  //read categories
        readProductsAndStock();         //read products and their stock
    }

    /**
     * Writes inventory to files
     * Writes products, stock, categories
     * @author George Lefkopoulos
     */
    public void write() {
        writeProductsAndStock();
        writeCategories();
    }

    /**
     * Getters for the products, the stock, the categories, the id counter, the stock of a particular product id
     * @return A map of products and their id
     * @author Miltiades Lefkopoulos
     */
    public HashMap<Integer, Product> getProducts() {
        return products;
    }

    /**
     * Get the stock data of products
     * @return A map of stock
     * @author Miltiades Lefkopoulos
     */
    public HashMap<Integer, Integer> getStock() {
        return stock;
    }

    /**
     * Get the categories of products
     * @return A set of categories
     * @author Miltiades Lefkopoulos
     */
    public HashSet<Category> getCategories() {
        return categories;
    }

    /**
     * Get the current counter, which is used for generating unique product IDs
     * @return The current counter value
     * @author Miltiades Lefkopoulos
     */
    public int getCounter() {
        return counter;
    }

    /**
     * Get the stock quantity of a specific product by its ID.
     * @param id The product ID
     * @return The stock quantity of the product
     * @author Miltiades Lefkopoulos
     */
    public int getStockOfProduct(int id) {
        return (int)stock.values().toArray()[0];
    }

    /**
     * Find a subcategory from a given subcategory name
     * @param subcategoryName The name of the subcategory to search for
     * @return The Subcategory if found, otherwise null
     * @author George Lefkopoulos
     */
    public Subcategory getSubcategoryByName(String subcategoryName) {
        for (Category c : categories) {  //for every category
            for (Subcategory s : c.getSubcategories()) {  //for every subcategory
                if (s.getSubcategoryName().equals(subcategoryName)) {   //names match
                    return s;
                }
            }
        }
        return null;
    }

    /**
     * Increases the counter for generating unique product IDs
     * @author George Lefkopoulos
     */
    public void increaseCounter() {
        counter++;
    }   //increase id counter

    /**
     * Method to read products and stock
     * @author Miltiades Lefkopoulos
     */
    private void readProductsAndStock() {
        //object file exists
        try (ObjectInputStream products_file = new ObjectInputStream(new FileInputStream("resources/products.dat"));
             ObjectInputStream stock_file = new ObjectInputStream(new FileInputStream("resources/stock.dat"))) //object file
        {
            products = (HashMap<Integer, Product>) products_file.readObject();    //read products
            stock = (HashMap<Integer, Integer>) stock_file.readObject();           //read stock

            counter = (int) products_file.readObject();                        //read the counter to start where it was left
        } catch (Exception e)   //object file does not exist, use initial txt file
        {
            //try (BufferedReader products_file = new BufferedReader(new FileReader("resources/products.txt"))) //does not work with jar
            //open file
            try (InputStream products_file = getClass().getResourceAsStream("/resources/products.txt");    //input works with jar
                 BufferedReader reader = new BufferedReader(new InputStreamReader(products_file))) {
                String title, description, category, subcategory, p, q;
                Boolean isKg = null;
                double price, quantity;
                int intPrice, intQuantity;
                //read all the info and parse it to create product
                while ((title = reader.readLine()) != null) {
                    title = title.substring(title.indexOf(" ") + 1);    //remove Τίτλος:

                    description = reader.readLine();
                    description = description.substring(description.indexOf(" ") + 1);  //remove Περιγραφή:

                    category = reader.readLine();
                    category = category.substring(category.indexOf(" ") + 1);   //remove Κατηγορία:

                    subcategory = reader.readLine();
                    subcategory = subcategory.substring(subcategory.indexOf(" ") + 1);      //remove Υποκατηγορία:

                    p = reader.readLine();
                    p = p.substring(p.indexOf(" ") + 1);        //remove Τιμή:
                    p = p.substring(0, p.length() - 1);             //remove €
                    p = p.replace(",", ".");      //replace , with .
                    price = Double.parseDouble(p);                 //typecast to double
                    price *= 100;
                    intPrice = (int) price;

                    q = reader.readLine();
                    q = q.substring(q.indexOf(" ") + 1);    //remove Ποσότητα:
                    q = q.replace(",", ".");        //replace , with .
                    if (q.contains("kg")) {                 //if metric is kg
                        q = q.substring(0, q.length() - 2);     //remove kg
                        isKg = true;      //set metric
                    } else {        //if metric is in pieces
                        q = q.substring(0, q.indexOf(" ")); //remove τεμάχια
                        isKg = false;     //set metric
                    }

                    quantity = Double.parseDouble(q);   //typecast to double
                    quantity *= 100;
                    intQuantity = (int) quantity;

                    reader.readLine();  //read new line

                    //set the subcategory of the product to metric since now it is known
                    //possible changes
                    for (Category cat : categories) {
                        if (cat.getCategoryName().equals(category)) {  //found category
                            for (Subcategory sub : cat.getSubcategories()) {
                                if (sub.getSubcategoryName().equals(subcategory)) { //found subcategory
                                    if (sub.getIsKg() == null)
                                        sub.setIsKg(isKg);  //set metric
                                    Product newProduct = new Product(title, description, sub, intPrice, counter); //create product
                                    counter++;  //increase id counter
                                    products.put(newProduct.getId(), newProduct);   //put it in products
                                    stock.put(newProduct.getId(), intQuantity);        //put it in stock
                                    break;
                                }
                            }
                            break;
                        }
                    }
                }
            } catch (FileNotFoundException e2) {
            } catch (IOException e2) {
            }
        }
    }

    /**
     * Method to write the products and stock to a file
     * @author Miltiades Lefkopoulos
     */
    public void writeProductsAndStock() {
        //open new object file in resources
        try (ObjectOutputStream products_file = new ObjectOutputStream(new FileOutputStream("resources/products.dat"));
             ObjectOutputStream stock_file = new ObjectOutputStream(new FileOutputStream("resources/stock.dat"))) {
            products_file.writeObject(products); //write products
            stock_file.writeObject(stock);       //write stock

            products_file.writeObject(counter);   //write the counter to the file
        } catch (Exception e) {
        }
    }

    /**
     * Method to read the categories and subcategories
     * @author George Lefkopoulos
     */
    private void readCategoriesSubcategories() {
        //open new object file in resources
        try (ObjectInputStream categories_file = new ObjectInputStream(new FileInputStream("resources/categories.dat"))) //object file exists
        {
            categories = (HashSet<Category>) categories_file.readObject();  //read categories
        } catch (Exception e)   //object file does not exist, open initial txt file
        {
            //open file
            //try (BufferedReader categories_subcatrgories_file = new BufferedReader(new FileReader("resources/categories_subcategories.txt")))
            try (InputStream categories_subcatrgories_file = getClass().getResourceAsStream("/resources/categories_subcategories.txt");    //input works with jar
                 BufferedReader reader = new BufferedReader(new InputStreamReader(categories_subcatrgories_file))) {
                String category, line;

                while ((line = reader.readLine()) != null) {
                    category = line.substring(0, line.indexOf("(") - 1);    //get category

                    Category cat=new Category(category);    //create the category

                    line = line.substring(line.indexOf("(") + 1);   //remove (
                    line = line.substring(0, line.indexOf(")"));              //remove )

                    String[] splitArray = line.split("@");  //split line to @

                    ArrayList<Subcategory> subcategories=new ArrayList<>();
                    //add all subcategories to list subcategories
                    for (String sub : splitArray) { //for every subcategory
                        subcategories.add(new Subcategory(category, sub));
                    }

                    for(Subcategory sub:subcategories) {    //for every subcategory
                        ArrayList<Subcategory> other_subcategories=new ArrayList<>();   //create list and add all subcategories except the one editting
                        for(Subcategory subcat:subcategories) {
                            if(!subcat.getSubcategoryName().equals(sub.getSubcategoryName())) {
                                other_subcategories.add(subcat);
                            }
                        }

                        for(Subcategory other:other_subcategories) {    //add the other subcategories, to the hash set with the other subcategories of the subcategory
                            sub.addSubcategory(other);
                        }

                        cat.addSubcategory(sub); //add the subcategory to the category

                        //this way each subcategory has the same memory reference wherever it is
                        //so changes to one subcategory affects all other occurrences too
                    }

                    categories.add(cat);  //add final category to set
                }
            } catch (FileNotFoundException e2) {} catch (IOException e2) {}
        }
    }

    /**
     * Method to write the categories to a file
     * @author George Lefkopoulos
     */
    public void writeCategories()
    {
        //open new object file in resources
        try (ObjectOutputStream categories_file = new ObjectOutputStream(new FileOutputStream("resources/categories.dat")))
        {
            categories_file.writeObject(categories);    //write categories
        } catch (Exception e) {}
    }
}