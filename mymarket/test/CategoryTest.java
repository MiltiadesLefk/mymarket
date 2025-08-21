import api.Category;
import api.Subcategory;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CategoryTest {
    private Category category;

    @Before
    public void setCategory() {
        category=new Category("testCategory");
    }

    @Test
    public void Category() {
        Category category2=new Category(category);
        assertEquals(true, category.getCategoryName().equals(category2.getCategoryName()));
    }

    @Test
    public void addSubcategory() {
        Subcategory subcategory=new Subcategory("testCategory", "testSubcategory");
        category.addSubcategory(subcategory);
        assertEquals(true, category.getSubcategories().contains(subcategory));
    }

    @Test
    public void setCategoryName() {
        category.setCategoryName("testCategoryChanged");
        assertEquals(category.getCategoryName(), "testCategoryChanged");
    }

    @Test
    public void testEquals() {
        Category category2=new Category("testCategory");
        assertEquals(category2, category);
    }
}