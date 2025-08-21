package api;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

/**
 * Class to implement an Order
 * Contains a list of Pairs, the total cost of the order, and the date of the last edit of the order
 * Contains id of the order
 * Implements Serializable in order to save data in file
 * @author Miltiades Lefkopoulos
 */
public class Order implements Serializable {

    /**
     * Inner class to implement a Pair, (a product, and the quantity of product), it also stores the total cost product_price*quantity
     * Implements Serializable in order to save data in file
     * @author Miltiades Lefkopoulos
     */
    public static class Pair implements Serializable {
        private Product product;
        private int quantity;
        private int cost;

        /**
         * Constructor of class Pair
         * Initializes the product, quantity, and calculates cost
         * @param product the product in the pair
         * @param quantity the quantity of the product
         * @author Miltiades Lefkopoulos
         */
        public Pair(Product product, int quantity){
            this.product=product;
            this.quantity=quantity;
            this.cost=(product.getPrice()*quantity)/100;
        }

        /**
         * Getter for product.
         * @return the product in the pair
         * @author Miltiades Lefkopoulos
         */
        public Product getProduct() {
            return product;
        }

        /**
         * Getter for quantity.
         * @return the quantity of the product in the pair
         * @author Miltiades Lefkopoulos
         */
        public int getQuantity() {
            return quantity;
        }

        /**
         * Getter for cost.
         * @return the cost of the pair
         * @author Miltiades Lefkopoulos
         */
        public int getCost() {
            return cost;
        }

        /**
         * Setter for cost.
         * @param cost the new cost of the pair
         * @author Miltiades Lefkopoulos
         */
        public void setCost(int cost) {
            this.cost = cost;
        }

        /**
         * Setter for product.
         * @param product the new product of the pair
         * @author Miltiades Lefkopoulos
         */
        public void setProduct(Product product) {
            this.product = product;
        }

        /**
         * Setter for quantity.
         * @param quantity the new quantity of the pair
         * @author Miltiades Lefkopoulos
         */
        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }


        /**
         * Override equals in order to compare the title of the product when a comparison between Pairs happens
         * @param o the object to compare with
         * @return true if the products' titles are equal, false otherwise
         * @author Miltiades Lefkopoulos
         */
        @Override
        public boolean equals(Object o) {
            if (this==o){return true;}  //same Pair

            if (o==null || getClass()!=o.getClass()){return false;} //pair is null or comparison of different objects

            Pair otherPair = (Pair) o;  //typecast object o to a Pair

            return Objects.equals(product.getTitle(), otherPair.product.getTitle());    //return comparison based on titles
        }
    }

    private ArrayList<Pair> order;
    private int total_cost;
    private LocalDate date;
    int id;

    /**
     * Empty constructor of Order
     * Initialize the list, total cost, date, and id
     * @author Miltiades Lefkopoulos
     */
    public Order(){
        total_cost=0;
        this.order=new ArrayList<Pair>();
        date=null;
        id=0;
    }

    /**
     * Copy constructor of Order
     * @author Miltiades Lefkopoulos
     */
    public Order(Order old_order){
        this.total_cost=old_order.total_cost;
        this.order=new ArrayList<Pair>(old_order.order);
        this.date=old_order.date;
        this.id=old_order.id;
    }

    /**
     * Clears the cart
     * @author Miltiades Lefkopoulos
     */
    public void clearCart() {
        order.clear();
        total_cost=0;
        date=null;
    }

    /**
     * Refreshes the costs of all pairs in the order by recalculating their costs based on the inventory.
     * @param inventory the inventory to check product prices
     * @author Miltiades Lefkopoulos
     */
    public void refreshCart(Inventory inventory) {
        for(Pair pair:order) {
            pair.setProduct(inventory.getProducts().get(pair.getProduct().getId()));    //product's details could have been changed from admin, so refresh it

            if ( (inventory.getProducts().get(pair.getProduct().getId()).getPrice()*pair.getQuantity() / 100) != pair.getCost()) {  //cost is now different
                total_cost-= pair.getCost();
                pair.setCost((inventory.getProducts().get(pair.getProduct().getId()).getPrice()*pair.getQuantity() / 100));
                pair.getProduct().setPrice((inventory.getProducts().get(pair.getProduct().getId()).getPrice()*pair.getQuantity() / 100));
                total_cost+=pair.getCost();    //update total cost
            }
        }

    }

    /**
     * Find the pair in the order than contains the product with given id
     * @param id the product id to search for
     * @return the pair containing the product, or null if not found
     * @author Miltiades Lefkopoulos
     */
    public Pair getPairOfOrder(int id) {
        for(Pair pair:order) {
            if(pair.getProduct().getId()==id) { //ids' match
                return pair;
            }
        }
        return null;
    }

    /**
     * Getter for the order ID
     * @return the order ID
     * @author Miltiades Lefkopoulos
     */
    public int getId() {
        return id;
    }

    /**
     * Increases the order ID by 1
     * @author Miltiades Lefkopoulos
     */
    public void increaseId() {
        id++;
    }

    /**
     * Update the stock of each product in order when an order is bought
     * @param stock the stock map to update
     * @author Miltiades Lefkopoulos
     */
    public void updateStockProducts(HashMap<Integer, Integer> stock) {
        for(Pair p:order) {
            stock.put(p.getProduct().getId(), stock.get(p.getProduct().getId())-p.getQuantity());   //putting a product in the stock again, overrides the old one with the new stock
        }
    }

    /**
     * Update the times sold of each product in order when an order is bought
     * @param inventory the inventory to update
     * @author Miltiades Lefkopoulos
     */
    public void updateTimesSold(Inventory inventory) {
        for(Pair p:order) {
            p.getProduct().increaseTimesSold(); //increase times sold
        }
    }

    /**
     * Add a pair-product to the order
     * @param pair the pair to add to the order
     * @author Miltiades Lefkopoulos
     */
    public void addOrder(Pair pair){
        for (Pair p : order) {  //check if product already exists
            if (p.equals(pair)) {   //found
                total_cost-=p.getCost();    //remove old total cost
                p.setQuantity(pair.getQuantity());   //update the quantity
                p.setCost(pair.getQuantity()*pair.getProduct().getPrice() / 100); //update cost
                total_cost+=p.getCost();    //update total cost
                return;
            }                                           //instead of throwing error, adding a product to the order more than once
        }                                               //it updates its quantity
        order.add(pair);    //pair was added as new
        total_cost+=pair.getCost(); //update total cost
    }

    /**
     * Update the total cost of the order
     * @param add the amount to add to the total cost
     * @author Miltiades Lefkopoulos
     */
    public void updateTotalCost(int add){
        total_cost+=add;
    }

    /**
     * Update the date the order was last editted
     * @author Miltiades Lefkopoulos
     */
    public void updateDate(){
        this.date=LocalDate.now();  //get the local date on run
    }

    /**
     * Getter for the list of pairs in the order.
     * @return the list of pairs in the order
     * @author Miltiades Lefkopoulos
     */
    public ArrayList<Pair> getOrder() {
        return order;
    }

    /**
     * Getter for the total cost of the order.
     * @return the total cost of the order
     * @author Miltiades Lefkopoulos
     */
    public int getTotalCost() {
        return total_cost;
    }

    /**
     * Getter for the date of the last edit of the order.
     * @return the date of the last edit
     * @author Miltiades Lefkopoulos

     */
    public LocalDate getDate() {
        return date;
    }
}
