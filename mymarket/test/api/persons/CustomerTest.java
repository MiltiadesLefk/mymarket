package api.persons;

import api.Inventory;
import api.Product;
import org.junit.Before;
import org.junit.Test;
import org.junit.jupiter.api.Assertions;

import static org.junit.Assert.assertEquals;

public class CustomerTest {
    private Customer customer;
    private Inventory inventory;

    @Before
    public void setPerson() {
        inventory = new Inventory();
        inventory.ini();
        customer=new Customer(inventory, "name", "surname", "username", "password");
    }

    @Test
    public void addToCart() {
        int id=6;
        Product product=inventory.getProducts().get(id);
        try {
            customer.addToCart(id, "24");
        }
        catch (Exception errorMessage) {
            Assertions.fail("Unexpected exception: " + errorMessage.getMessage());
        }
        assertEquals(product, customer.getCart().getPairOfOrder(id).getProduct());
    }

    @Test
    public void submitOrder() {
        addToCart();
        int id=6;
        try {
            customer.submitOrder();
        }
        catch (Exception errorMessage) {
            Assertions.fail("Unexpected exception: " + errorMessage.getMessage());
        }
        assertEquals(id, customer.getHistory().get(0).getPairOfOrder(id).getProduct().getId());
    }

    @Test
    public void removeFromCart() {
        addToCart();
        customer.removeFromCart(0);
        assertEquals(0, customer.getCart().getOrder().size());
    }
}