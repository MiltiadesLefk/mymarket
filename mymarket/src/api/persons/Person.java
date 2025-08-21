package api.persons;

import api.Inventory;

import java.io.Serializable;
import java.util.Objects;

/**
 * Class to implement a Person that logs into the eshop
 * Stores the username, password, name, surname of the person, and whether he is an admin or a customer
 * Gives him the inventory
 * Implements Serializable in order to save data in file
 * @author Miltiades Lefkopoulos
 */
public abstract class Person implements Serializable {
    protected String username, password, name, surname;
    protected boolean administrativeRights;
    Inventory inventory;

    /**
     * Constructor of class Person
     * @param inventory the inventory associated with the person
     * @param name the first name of the person
     * @param surname the last name of the person
     * @param username the username for the person's login
     * @param password the password for the person's login
     * Initializes a person's information based on the parameters
     * @author Miltiades Lefkopoulos
     */
    public Person(Inventory inventory, String name, String surname, String username, String password){
        this.inventory=inventory;
        this.name=name;
        this.surname=surname;
        this.username=username;
        this.password=password;
    }


    /**
     * Gets the username of the person.
     * @return the username of the person
     */
    public String getUsername() {
        return username;
    }

    /**
     * Gets the password of the person.
     * @return the password of the person
     */
    public String getPassword() {
        return password;
    }

    /**
     * Checks if the person has administrative rights.
     * @return true if the person has administrative rights, false otherwise
     */
    public boolean isAdmin() {
        return administrativeRights;
    }

    /**
     * Gets the inventory associated with the person.
     * @return the inventory of the person
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Sets the inventory for the person.
     * @param inventory the inventory to be assigned to the person
     */
    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    /**
     * Override equals in order to compare the username when a comparison between Persons happens
     * @param o the object to be compared with the current Person
     * @return true if the usernames of the two Persons are equal, false otherwise
     * @author Miltiades Lefkopoulos
     */
    @Override
    public boolean equals(Object o) {
        if (this==o){return true;}  //same person

        if (o==null || getClass()!=o.getClass()){return false;} //person is null or comparison of different objects

        Person otherPerson = (Person) o;    //typecast object o to a person

        return Objects.equals(username, otherPerson.username);  //return comparison based on username
    }

    /**
     * Override hash code in order to hash a set of persons based on their username
     * Each person's username must be unique
     * @return the hash code for the current Person based on their username
     * @author Miltiades Lefkopoulos
     */
    @Override
    public int hashCode() {
        return Objects.hash(username);
    }

    /**
     * Method to log out
     * @author Miltiades Lefkopoulos
     */
    public void logout()
    {
        inventory.write();  //save inventory
        inventory.clear();  //clear memory
    }
}
