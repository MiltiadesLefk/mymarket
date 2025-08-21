package api;

import api.persons.Admin;
import api.persons.Customer;
import api.persons.Person;

import java.io.*;
import java.util.HashSet;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

/**
 * Class to implement the Eshop
 * Contains the inventory and the persons
 * @author George Lefkopoulos
 */
public class Eshop {
    private Inventory inventory;
    private HashSet<Person> persons;

    /**
     * Constructor of the Eshop
     * @author George Lefkopoulos
     */
    public Eshop() {
        inventory = new Inventory();  //create the inventory, initialize the data
        persons = new HashSet<Person>();  //create the persons

        readPersons();      //read the persons
    }

    /**
     * Termination of the Eshop, closes application
     * Saves persons
     * @author George Lefkopoulos
     */
    public void terminate() {
        writePersons();      //write persons
    }


    /**
     * Getters for persons, inventory
     * @return the set of persons
     * @author George Lefkopoulos
     */
    public HashSet<Person> getPersons() {
        return persons;
    }

    /**
     * Gets the inventory of the Eshop
     * @return the inventory of products
     * @author George Lefkopoulos
     */
    public Inventory getInventory() {
        return inventory;
    }

    /**
     * Returns a person if found and authentication succeeded
     * @param username the username to authenticate
     * @param password the password to authenticate
     * @return the authenticated person, or null if authentication fails
     * @author George Lefkopoulos
     */
    public Person authenticatePerson(String username, String password) {
        for (Person person : persons) {
            if (person.getUsername().equals(username) && person.getPassword().equals(password)) //check if both username and password match
                return person;
        }
        return null;    //user not found
    }

    /**
     * Searches if a user exists
     * @param username the username to check
     * @return true if the person exists, false otherwise
     * @author George Lefkopoulos
     */
    public boolean findPerson(String username) {
        for (Person person : persons) {
            if (person.getUsername().equals(username)) {    //usernames match
                return true;
            }
        }
        return false;   //not found
    }

    /**
     * Creates a new user (sign up)
     * @param name the name of the new user
     * @param surname the surname of the new user
     * @param username the username of the new user
     * @param password the password of the new user
     * @return true if the user was created successfully, false if the username already exists
     * @author George Lefkopoulos
     */
    public boolean createUser(String name, String surname, String username, String password) {
        Customer newUser = new Customer(inventory, name, surname, username, password);
        if (persons.contains(newUser)) {  //if person (username) already exists
            return false;
        }
        persons.add(newUser);   //user added
        return true;
    }

    /**
     * Method to read the persons
     * @author Miltiades Lefkopoulos
     */
    public void readPersons()
    {
        //object file exists
        try (ObjectInputStream persons_file = new ObjectInputStream(new FileInputStream("resources/persons.dat"))) //object file
        {
            persons=(HashSet<Person>) persons_file.readObject();    //read persons
        } catch (Exception e)   //object file does not exist, use initial txt file
        {
            //try (BufferedReader persons_file = new BufferedReader(new FileReader("resources/persons.txt"))) {
            //open file
            try(InputStream persons_file = getClass().getResourceAsStream("/resources/persons.txt");    //input works with jar
                BufferedReader reader = new BufferedReader(new InputStreamReader(persons_file))) {

                String name, surname, username, password, type;
                while ((type = reader.readLine()) != null)
                {
                    name=reader.readLine(); //read name
                    surname=reader.readLine();  //read surname
                    username = reader.readLine();   //read username
                    password = reader.readLine();   //read password
                    reader.readLine();  //read new line

                    if (type.equals("admin"))   //person is admin
                        persons.add(new Admin(inventory, name, surname, username, password));  //create admin
                    else if(type.equals("customer"))    //person is customer
                        persons.add(new Customer(inventory, name, surname, username, password));   //create customer
                }
            } catch (FileNotFoundException e2) {} catch (IOException e2) {}
        }
    }

    /**
     * Method to write the persons to a file
     * @author Miltiades Lefkopoulos
     */
    public void writePersons() {
        //open a file in sessions
        try (ObjectOutputStream persons_file = new ObjectOutputStream(new FileOutputStream("resources/persons.dat"))) {
            persons_file.writeObject(persons);  //write persons
        } catch (Exception e) {}
    }
}
