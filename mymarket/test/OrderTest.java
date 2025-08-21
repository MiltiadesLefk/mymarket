import api.*;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;

/**
 * @author George Lefkopoulos
 */
public class OrderTest {
    private Order order;
    private Inventory inventory;
    private Product product;

    @Before
    public void setOrder() {
        order = new Order();
        inventory = new Inventory();
        product=new Product("testTitle", "testDescription", new Subcategory("testCategory", "testSubcategory"), 1500, 1);
        inventory.getProducts().put(product.getId(), product);
        inventory.getStock().put(product.getId(), 10000);
    }

    @Test
    public void setQuantity() {
        order.addOrder(new Order.Pair(product, 5000));
        order.getOrder().get(0).setQuantity(1);
        assertEquals(order.getOrder().get(0).getQuantity(), 1);
    }

    @Test
    public void testEquals() {
        order.addOrder(new Order.Pair(product, 5000));
        order.addOrder(new Order.Pair(product, 1204));
        assertEquals(order.getOrder().size(), 1);
    }

    @Test
    public void addOrder() {
        order.addOrder(new Order.Pair(product, 5000));

        assertEquals(product, order.getOrder().get(0).getProduct());
    }

    @Test
    public void refreshCart() {
        order.addOrder(new Order.Pair(product, 5000));
        product.setPrice(8000);
        order.refreshCart(inventory);
        assertEquals(400000, order.getOrder().get(0).getProduct().getPrice());
    }

    @Test
    public void increaseId() {
        order.addOrder(new Order.Pair(product, 5000));
        order.increaseId();
        assertEquals(1, order.getId());
    }

    @Test
    public void updateStockProducts() {
        order.addOrder(new Order.Pair(product, 5000));
        order.updateStockProducts(inventory.getStock());
        int stock=inventory.getStock().get(product.getId());
        assertEquals(5000, stock);
    }

    @Test
    public void updateTimesSold() {
        order.addOrder(new Order.Pair(product, 5000));
        order.updateTimesSold(inventory);
        assertEquals(1, inventory.getProducts().get(product.getId()).getTimesSold());
    }


    @Test
    public void updateTotalCost() {
        order.addOrder(new Order.Pair(product, 5000));
        assertEquals(75000, order.getTotalCost());
    }

    @Test
    public void updateDate() {
        order.updateDate();
        assertEquals(LocalDate.now(), order.getDate());
    }
}