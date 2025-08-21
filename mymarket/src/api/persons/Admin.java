package api.persons;

import api.*;

import java.util.*;

/**
 * Class to implement an Admin that logs into the eshop
 * Extends class Person
 * @author Miltiades Lefkopoulos
 */
public class Admin extends Person {
    /**
     * Constructor of class Admin
     * Initializes an admin's information based on the parameters
     * Sets admin rights to true
     * @param inventory the inventory associated with the admin
     * @param name the first name of the admin
     * @param surname the last name of the admin
     * @param username the username for the admin's login
     * @param password the password for the admin's login
     * @author Miltiades Lefkopoulos
     */
    public Admin(Inventory inventory, String name, String surname, String username, String password) {
        super(inventory, name, surname, username, password);   //constructor of Person
        administrativeRights = true;   //is admin
    }

    /**
     * Method to add a product in the eshop
     * @param s_id the ID of the product as a string
     * @param title the title of the product
     * @param description the description of the product
     * @param s_price the price of the product as a string
     * @param s_quantity the quantity of the product as a string
     * @param s_subcategory the name of the subcategory to which this product belongs
     * @param isKg indicates whether the product is measured in kilograms or in pieces
     * @param isDeleted flag indicating whether the product is marked as deleted
     * @throws Exception if any error occurs during product validation or adding to inventory
     * @author Miltiades Lefkopoulos
     */
    public void addProduct(String s_id, String title, String description, String s_price, String s_quantity, String s_subcategory, boolean isKg, boolean isDeleted) throws Exception {
        int quantity;
        Subcategory subcategory = inventory.getSubcategoryByName(s_subcategory);
        Order.Pair pair;
        Product product;

        try {
            pair = validateProduct(s_id, title, description, s_price, s_quantity, s_subcategory, isKg, isDeleted);
            product = pair.getProduct();
            quantity = pair.getQuantity();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }

        inventory.getProducts().put(product.getId(), product);   //add the product to products

        if (isDeleted)   //if is deleted, set as deleted
            inventory.getProducts().get(product.getId()).revertDeleted();

        inventory.getStock().put(product.getId(), quantity);        //add the stock
        inventory.increaseCounter();        //increase id counter
    }

    /**
     * Method to edit a product
     * @param s_id the ID of the product as a string
     * @param title the title of the product
     * @param description the description of the product
     * @param s_price the price of the product as a string
     * @param s_quantity the quantity of the product as a string
     * @param s_subcategory the name of the subcategory to which this product belongs
     * @param isKg indicates whether the product is measured in kilograms or in pieces
     * @param isDeleted flag indicating whether the product is marked as deleted
     * @throws Exception if any error occurs during product validation or adding to inventory
     * @author Miltiades Lefkopoulos
     */
    public void editProduct(String s_id, String title, String description, String s_price, String s_quantity, String s_subcategory, boolean isKg, boolean isDeleted) throws Exception {
        int id = Integer.parseInt(s_id);  //parse id as int
        int quantity;
        Subcategory subcategory = inventory.getSubcategoryByName(s_subcategory);
        Category category = subcategory.getCategory(); //get the category's name
        Order.Pair pair;
        Product product;

        try {
            pair = validateProduct(s_id, title, description, s_price, s_quantity, s_subcategory, isKg, isDeleted);
            product = pair.getProduct();
            quantity = pair.getQuantity();
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }

        if (inventory.getProducts().get(id).isDeleted() != isDeleted)  //if given deleted is not same with product's
            inventory.getProducts().get(id).revertDeleted();    //correct deleted

        inventory.getProducts().get(id).setTitle(title);  //change title
        inventory.getProducts().get(id).setDescription(description);  //change description
        inventory.getProducts().get(id).setPrice(product.getPrice());  //change price
        inventory.getStock().put(inventory.getProducts().get(id).getId(), quantity);    //change quantity, putting hash map the same product, overrides the old one, updating the quantity
        inventory.getProducts().get(id).setSubcategory(subcategory);    //change subcategory
        inventory.getProducts().get(id).getSubcategory().setCategory(category); //change category
    }

    /**
     * Method to remove a product from the eshop
     * @param id the product's id
     * @author Miltiades Lefkopoulos
     */
    public void removeProduct(int id) {
        inventory.getProducts().get(id).revertDeleted(); //mark as deleted
        if (inventory.getProducts().get(id).isDeleted()) //if deleted, set stock -1
            inventory.getStock().put(inventory.getProducts().get(id).getId(), -1);  //set stock -1, means product is deleted
        else
            inventory.getStock().put(inventory.getProducts().get(id).getId(), 0);  //set stock 0, means product is reverted from deleted
    }

    /**
     * Method to check which products are not available
     * @return products with no stock
     * @throws Exception error if all products are in stock
     * @author Miltiades Lefkopoulos
     */
    public ArrayList<Integer> outOfStock() throws Exception {
        ArrayList<Integer> zeroStock = new ArrayList<>(); //initialize array list
        for (Product product : inventory.getProducts().values()) {    //for every product
            if (inventory.getStock().get(product.getId()) == 0) { //if it has 0 stock
                zeroStock.add(product.getId());
            }
        }
        if (zeroStock.isEmpty()) {   //if all products have stock available
            String errorMessage = "Όλα τα προϊόντα είναι διαθέσιμα";
            throw new Exception(errorMessage);
        }
        return zeroStock;   //return array list
    }


    /**
     * Method get best-selling products
     * @throws Exception error if no product is sold yet
     * @return sublist of best-selling products
     * @author Miltiades Lefkopoulos
     */
    public ArrayList<Integer> bestSelling() throws Exception {
        String errorMessage = null;
        ArrayList<Product> bestselling = new ArrayList<>(inventory.getProducts().values());    //make an array list that contains all the products

        bestselling.sort(new Comparator<Product>() {   //sort the list
            @Override   //override to sort based on times sold
            public int compare(Product p1, Product p2) {    //override compare to check the times the product was sold
                return Integer.compare(p2.getTimesSold(), p1.getTimesSold());
            }
        });

        int end, bsSize = 0;
        if (bestselling.size() >= 3)   //if we have more than 3 total products
            end = 3;  //give only 3 best-selling
        else    //less than 3 products
            end = inventory.getProducts().size();    //give all

        for (int i = 0; i < end; i++) {
            if (bestselling.get(i).getTimesSold() == 0) //cant be best-selling with 0 times sold
                break;
            if (end < bestselling.size() && bestselling.get(i).getTimesSold() == bestselling.get(i + 1).getTimesSold())   //two or more products have the same times sold
                end++;  //return more product, since it does not strictly return 3 products, but the 3 most sold products
            bsSize++;
        }

        if (bsSize == 0) {
            errorMessage = "Δεν υπάρχουν ακόμα best selling προϊόντα";
            throw new Exception(errorMessage);
        }
        ArrayList<Integer> bestSellingId = new ArrayList<Integer>();
        for (Product p : bestselling.subList(0, bsSize)) {     //make an array with ids' of best-selling products
            bestSellingId.add(p.getId());
        }

        return bestSellingId;            //return sublist of best-selling products
    }

    private Order.Pair validateProduct(String s_id, String title, String description, String s_price, String s_quantity, String s_subcategory, boolean isKg, boolean isDeleted) throws Exception {
        String errorMessage = null;    //initialize the error message
        int id = Integer.parseInt(s_id);  //parse id as int
        int price, quantity;
        Subcategory subcategory;
        Category category;

        //if any of the product fields is empty
        if (s_price == null || s_quantity == null || title.isBlank() || s_subcategory == null || s_subcategory.equals("Show all subcategories")) {
            errorMessage = "Παρακαλώ συμπλήρωσε όλα τα απαιτούμενα πεδία";
            throw new Exception(errorMessage);
        }

        quantity = -1 * 100;  //stock as -1 means product will be set as deleted
        if (!isDeleted) {   //if not deleted
            try {
                quantity = Integer.parseInt(s_quantity);
            } catch (NumberFormatException ex) {
                errorMessage = "Μη αποδεκτή τιμή αποθέματος";   //given stock is not acceptable
                throw new Exception(errorMessage);
            }
        }

        try {
            price = Integer.parseInt(s_price);
        } catch (NumberFormatException ex) {
            errorMessage = "Μη αποδεκτή τιμή προϊόντος";    //given price is not acceptable
            throw new Exception(errorMessage);
        }
        subcategory = inventory.getSubcategoryByName(s_subcategory);  //get the subcategory's name

        if (price < 0 || price > Inventory.MAX_PRICE) {    //price out of range
            errorMessage = "Μη αποδεκτή τιμή προϊόντος";
            throw new Exception(errorMessage);
        }

        if (!isDeleted && quantity < 0) {
            errorMessage = "Μη αποδεκτό απόθεμα";
            throw new Exception(errorMessage);
        }

        if (isKg) {
            if (quantity > Inventory.MAX_GRAMS) {
                errorMessage = "Μη αποδεκτό απόθεμα";
                throw new Exception(errorMessage);
            }
        } else {
            if (quantity / 1000 > Inventory.MAX_ITEMS) {
                errorMessage = "Μη αποδεκτό απόθεμα";
                throw new Exception(errorMessage);
            }
        }

        for (Product p : inventory.getProducts().values()) {
            if (p.getTitle().equals(title) && p.getId() != id) {  //check if product already exists with same title but different id
                throw new Exception("Το προϊόν υπάρχει ήδη");
            }
        }

        if (subcategory.getIsKg() == null)  //since subcategory's metric is now given, set it to the inventory
            subcategory.setIsKg(isKg);

        return new Order.Pair(new Product(title, description, subcategory, price, id), quantity);
    }
}