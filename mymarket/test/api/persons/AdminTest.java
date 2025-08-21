package api.persons;

import api.Inventory;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class AdminTest {
    private Admin admin;
    private Inventory inventory;

    @Before
    public void setPerson() {
        inventory = new Inventory();
        inventory.ini();
        admin=new Admin(inventory, "name", "surname", "username", "password");
    }

    @Test
    public void addProduct() {
        int id=inventory.getCounter();
        String title="testTitle";
        try {
            admin.addProduct(Integer.toString(id), title, "description", "1025", "12", "Φρούτα", true, false);
        } catch (Exception errorMessage) {
            Assertions.fail("Unexpected exception: " + errorMessage.getMessage());
        }
        assertEquals(title, inventory.getProducts().get(id).getTitle());
    }

    @Test
    public void editProduct() {
        int id=1;
        String new_title="testTitle";
        String new_description="testDescription";
        int new_price=2450;
        int new_stock=2500;
        try {
            admin.editProduct(Integer.toString(id), new_title, new_description, Integer.toString(new_price), Integer.toString(new_stock), admin.getInventory().getProducts().get(id).getSubcategory().getSubcategoryName(), admin.getInventory().getProducts().get(id).getSubcategory().getIsKg(), admin.getInventory().getProducts().get(id).isDeleted());
        } catch (Exception errorMessage) {
            Assertions.fail("Unexpected exception: " + errorMessage.getMessage());
        }
        assertEquals(new_title, inventory.getProducts().get(id).getTitle());
        assertEquals(new_description, inventory.getProducts().get(id).getDescription());
        assertEquals(new_price, inventory.getProducts().get(id).getPrice(), 0.0001);
        assertEquals(new_stock, inventory.getStock().get(id), 0.0001);
    }

    @Test
    public void removeProduct() {
        int id=1;
        admin.removeProduct(id);
        assertEquals(true, inventory.getProducts().get(id).isDeleted());
    }

    @Test
    public void outOfStock() {
        ArrayList<Integer> zeroStock=null;
        try {
            zeroStock=admin.outOfStock();

            Assertions.fail("Failed to check out of stock");
        } catch (Exception errorMessage) {
            assertEquals("Όλα τα προϊόντα είναι διαθέσιμα", errorMessage.getMessage());
        }
    }

    @Test
    public void bestSelling() {
        List<Integer> bestSelling=null;

        try {
            bestSelling=admin.bestSelling();
        }
        catch (Exception errorMessage) {
            assertEquals("Δεν υπάρχουν ακόμα best selling προϊόντα", errorMessage.getMessage());
        }
    }
}
