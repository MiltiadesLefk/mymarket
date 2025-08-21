import api.Category;
import api.Subcategory;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;



public class SubcategoryTest {
    private Subcategory subcategory;

    @Before
    public void setSubcategory() {
        subcategory=new Subcategory("testCategory", "testSubcategory");
    }

    @Test
    public void setIsKg() {
        subcategory.setIsKg(true);
        assertEquals(true,subcategory.getIsKg());
    }

    @Test
    public void Subcategory() {
        Subcategory subcategory2=new Subcategory(subcategory);
        assertEquals(subcategory.getSubcategoryName(),subcategory2.getSubcategoryName());
    }

    @Test
    public void setCategory() {
        Category category=new Category("testCategoryChanged");
        subcategory.setCategory(category);
        assertEquals(category.getCategoryName(),subcategory.getCategoryName());
    }

    @Test
    public void testEquals() {
        Subcategory subcategory2=new Subcategory("testCategory", "testSubcategory");
        assertEquals(subcategory,subcategory2);
    }
}