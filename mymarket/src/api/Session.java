package api;

import api.persons.Customer;
import api.persons.Person;

/**
 * Class to implement a Session in the eshop
 * Contains a person
 * @author Miltiades Lefkopoulos
 */
public class Session {
    private Person person;

    /**
     * Constructor of session
     * @param inventory the inventory to initialize
     * @param person the person associated with the session
     * @author Miltiades Lefkopoulos
     */
    public Session(Inventory inventory, Person person) {
        this.person=person;
        inventory.ini();
        person.setInventory(inventory);

        if(!person.isAdmin()) {
            ((Customer) person).getCart().refreshCart(inventory);
        }
    }

    /**
     * Getter for the person of the session
     * @return the person of the session
     * @author Miltiades Lefkopoulos
     */
    public Person getPerson() {
        return person;
    }
}
