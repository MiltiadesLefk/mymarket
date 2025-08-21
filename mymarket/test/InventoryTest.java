import api.Inventory;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.Assert.assertEquals;

/**
 * @author George Lefkopoulos
 */
public class InventoryTest {
    Inventory inventory;

    @Before
    public void setInventory() {
        inventory = new Inventory();
    }

    @Test
    public void ini() {
        inventory.ini();
        assertEquals(38, inventory.getProducts().size());
    }

    @Test
    public void getCategories() {
        inventory.ini();
        assertEquals(17, inventory.getCategories().size());
    }



    @Test
    public void getStockOfProduct() {
        inventory.ini();
        assertEquals((int)inventory.getStock().values().toArray()[0], inventory.getStockOfProduct(0));
    }

    @Test
    public void write() {
        inventory.write();
        Path filePath = Path.of("resources/products.dat");
        assertEquals(true, Files.exists(filePath));
    }

    @Test
    public void increaseCounter() {
        inventory.increaseCounter();
        assertEquals(2, inventory.getCounter());
    }

    @Test
    public void clear() {
        inventory.clear();
        assertEquals(0, inventory.getProducts().size());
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