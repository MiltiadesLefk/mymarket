import api.Product;
import api.Subcategory;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * @author George Lefkopoulos
 */
public class ProductTest {
    private Product product;

    @Before
    public void setProduct() {
        product=new Product("testTitle", "testDescription", new Subcategory("testCategory", "testSubcategory"), 1500, 1);
    }

    @Test
    public void setTitle() {
        product.setTitle("title");
        assertEquals("title",product.getTitle());
    }

    @Test
    public void setDescription() {
        product.setDescription("description");
        assertEquals("description",product.getDescription());
    }

    @Test
    public void setSubcategory() {
        product.setSubcategory(new Subcategory("category", "subcategory"));
        assertEquals("subcategory",product.getSubcategory().getSubcategoryName());
    }

    @Test
    public void setPrice() {
        product.setPrice(6400);
        assertEquals(6400,product.getPrice());
    }

    @Test
    public void revertDeleted() {
        product.revertDeleted();
        assertEquals(product.isDeleted(),true);
    }

    @Test
    public void increaseTimesSold() {
        product.increaseTimesSold();
        assertEquals(product.getTimesSold(),1);
    }
}