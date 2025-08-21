package api.persons;

import api.Inventory;
import api.Order;

import java.util.ArrayList;


/**
 * Class to implement a Customer that logs into the eshop
 * Extends class Person
 * Stores the cart of the customer, and his history of orders
 * @author Miltiades Lefkopoulos
 */
public class Customer extends Person {
    private Order cart; //cart of customer is an object of Order class
    private ArrayList<Order> history;   //history of customer is a list of Orders

    /**
     * Constructor of class Customer
     * Initializes a customer's information based on the parameters
     * Sets admin rights to false
     * @param inventory the inventory associated with the customer
     * @param name the first name of the customer
     * @param surname the last name of the customer
     * @param username the username for the customer's login
     * @param password the password for the customer's login
     * @author Miltiades Lefkopoulos
     */
    public Customer(Inventory inventory, String name, String surname, String username, String password) {
        super(inventory, name, surname, username, password);   //call Person constructor
        cart=new Order();   //initialize the cart
        history=new ArrayList<Order>(); //initialize the history
        administrativeRights=false;  //set isAdmin false (customer)
    }

    /**
     * Gets the customer's shopping cart.
     *
     * @return the customer's cart as an Order object
     */
    public Order getCart() {return cart;}

    /**
     * Gets the customer's order history
     * @return the list of past orders as an ArrayList of Order objects
     */
    public ArrayList<Order> getHistory() {return history;}

    /**
     * Method to submit an order for the items in the cart
     * @throws Exception if the cart is empty or if there is insufficient stock for any product in the cart
     * @author Miltiades Lefkopoulos
     */
    public void submitOrder() throws Exception{
        String errorMessage=null;
        if(cart.getOrder().isEmpty()) { //if cart is empty
            errorMessage = "Άδειο καλάθι";
            throw new Exception(errorMessage);
        }

        for(Order.Pair p:cart.getOrder()) { //for every product in cart
            if(p.getQuantity()>inventory.getStock().get(p.getProduct().getId())) {  //check if it has available stock
                errorMessage = "Μη αποδεκτό απόθεμα, το απόθεμα δεν επαρκεί\nΑπόθεμα: "+inventory.getStock().get(p.getProduct().getId())/100.0;
                throw new Exception(errorMessage);
            }
        }
        cart.increaseId();  //increase id counter
        Order cart_copy=new Order(cart);
        history.add(cart_copy);  //add the cart (order) to the history list
        cart.updateStockProducts(inventory.getStock()); //update each product's stock
        cart.updateTimesSold(inventory); //update times that item has been sold, used for best selling products, method in Order

        cart.clearCart();
    }

    /**
     * Method to add a product to the cart
     * @param id the ID of the product to be added to the cart
     * @param s_quantity the desired quantity of the product as a string (will be parsed to an integer)
     * @throws Exception if the quantity is invalid, empty, or exceeds the available stock
     * @author Miltiades Lefkopoulos
     */
    public void addToCart(int id, String s_quantity) throws Exception
    {
        String errorMessage=null; //initialize the error message
        int quantity;

        if(s_quantity.isEmpty()) {     //given quantity is empty
            errorMessage = "Παρακαλώ συμπλήρωσε την ποσότητα";
            throw new Exception(errorMessage);
        }
        quantity=Integer.parseInt(s_quantity);    //parse quantity as int

        if (quantity <= 0 || quantity > inventory.getStock().get(id)) {     //if wanted quantity exceeds the stock or is out of range
            errorMessage = "Μη αποδεκτό απόθεμα, το απόθεμα δεν επαρκεί\nΑπόθεμα: " + inventory.getStock().get(id) / 100.0;
            throw new Exception(errorMessage);
        }

        cart.addOrder(new Order.Pair(inventory.getProducts().get(id), quantity)); //add the oder to the cart, with a pair (product, quantity)
        cart.updateDate();  //update last edit date of the cart, method in Order
    }

    /**
     * Method to remove a product from the cart
     * @param id the ID of the product to be removed from the cart
     * @author Miltiades Lefkopoulos
     */
    public void removeFromCart(int id)
    {
        cart.updateTotalCost(-(cart.getOrder().get(id).getCost()));    //remove the cost of the old product order from total cost of cart
        cart.getOrder().remove(id);  //remove the product from the cart
        cart.updateDate();  //update date
    }
}
