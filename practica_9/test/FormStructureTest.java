import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.Map;
import javax.swing.JFrame;
import javax.swing.JComboBox;

public class FormStructureTest {

    @Test
    public void testWindowExtendsJFrame() {
        assertTrue(JFrame.class.isAssignableFrom(Window.class), "Window must extend JFrame");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testFormFieldsMap() {
        try {
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            
            // Create instance to check fields initialization
            Window window = new Window("Test Title", 500, 500);
            Map<String, ?> fields = (Map<String, ?>) fieldsField.get(window);
            
            assertNotNull(fields, "Window should declare fields map");
            assertTrue(fields.containsKey("nombre"), "Fields should contain key 'nombre'");
            assertTrue(fields.containsKey("apellido"), "Fields should contain key 'apellido'");
            assertTrue(fields.containsKey("edad"), "Fields should contain key 'edad'");
            assertTrue(fields.containsKey("email"), "Fields should contain key 'email' (Desafio 1)");
            assertTrue(fields.containsKey("carrera"), "Fields should contain key 'carrera' (Desafio 4)");
            
            window.dispose();
        } catch (Exception e) {
            fail("Window fields map verification failed: " + e.getMessage());
        }
    }

    @Test
    public void testCareerComboBox() {
        try {
            Field cbField = Window.class.getDeclaredField("carreraComboBox");
            cbField.setAccessible(true);
            assertEquals(JComboBox.class, cbField.getType(), "carreraComboBox must be of JComboBox type (Desafio 4)");
        } catch (NoSuchFieldException e) {
            fail("Window should declare JComboBox carreraComboBox for Desafio 4");
        }
    }
}
