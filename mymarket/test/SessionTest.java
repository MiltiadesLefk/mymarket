import api.Inventory;
import api.Session;
import api.persons.Admin;
import api.persons.Person;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SessionTest {
    private Session session;
    Person person;
    Inventory inventory;

    @Test
    public void testSession() {
        inventory = new Inventory();
        inventory.ini();
        person=new Admin(inventory, "name1", "surname1", "username", "password1");
        session=new Session(inventory, person);
        assertEquals(person.getUsername(),session.getPerson().getUsername());
    }
}