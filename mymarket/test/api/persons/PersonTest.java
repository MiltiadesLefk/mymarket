package api.persons;

import api.Inventory;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

public class PersonTest {
    private Person person;
    private Inventory inventory;

    @Before
    public void setPerson() {
        person=null;
        inventory = new Inventory();
        inventory.ini();
    }

    @Test
    public void setInventory() {
        try{
            person=new Admin(null, "name1", "surname1", "username", "password1");
            person.setInventory(inventory);
        }
        catch(Exception errorMessage){
            assertEquals(null, person);
        }
    }

    @Test
    public void logout() {
        person=new Admin(inventory, "name1", "surname1", "username", "password1");
        person.logout();
        Path filePath = Path.of("resources/products.dat");
        assertEquals(true, Files.exists(filePath));
    }

    @Test
    public void isAdmin() {
        person=new Admin(inventory, "name1", "surname1", "username", "password1");
        assertEquals(true, person.isAdmin());
    }

    @Test
    public void testEquals() {
        Person person2;

        person=new Admin(inventory, "name1", "surname1", "username", "password1");
        person2=new Admin(inventory, "name2", "surname2", "username", "password2");

        assertEquals(person, person2);
    }

    @After
    public void delete() {
        Path folder = Path.of("resources");

        try {
            Files.walk(folder)
                    .sorted((a, b) -> b.compareTo(a))
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            System.err.println("Failed to delete: " + path + " - " + e.getMessage());
                        }
                    });
        } catch (IOException e) {
            System.err.println("Error deleting folder: " + e.getMessage());
        }
    }
}