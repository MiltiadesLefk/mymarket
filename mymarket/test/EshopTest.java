import api.Eshop;
import api.Inventory;
import api.persons.Person;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

/**
 * @author George Lefkopoulos
 */
public class EshopTest {
    Eshop eshop;
    Inventory inventory;

    @Before
    public void setEshop() {
        eshop=new Eshop();
        inventory=new Inventory();
        inventory.ini();
    }

    @Test
    public void getInventory() {
        assertEquals(0, eshop.getInventory().getProducts().size());
    }

    @Test
    public void terminate() {
        eshop.terminate();
        Path filePath = Path.of("resources/persons.dat");
        assertEquals(true, Files.exists(filePath));
    }

    @Test
    public void authenticatePerson() {
        Person person=eshop.authenticatePerson("admin1", "password1");
        assertEquals("admin1", person.getUsername());
    }

    @Test
    public void findPerson() {
        boolean found=eshop.findPerson("admin1");
        assertEquals(true, found);
    }

    @Test
    public void createUser() {
        boolean created=eshop.createUser("test", "test", "test", "test");
        assertEquals(true, created);
    }

    @Test
    public void readPersons() {
        eshop.readPersons();
        assertEquals(4, eshop.getPersons().size());
    }

    @Test
    public void writePersons() {
        eshop.writePersons();
        Path filePath = Path.of("resources/persons.dat");
        assertEquals(true, Files.exists(filePath));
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