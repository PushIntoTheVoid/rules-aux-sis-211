import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import javax.swing.JTextField;
import javax.swing.JComboBox;

public class FormEventsTest {

    private String lastDialogTitle = null;
    private String lastDialogMessage = null;

    private void clickSubmitAndCaptureDialog(Window window) throws Exception {
        lastDialogTitle = null;
        lastDialogMessage = null;
        
        Thread closer = new Thread(() -> {
            try {
                for (int i = 0; i < 30; i++) {
                    Thread.sleep(50);
                    boolean found = false;
                    for (java.awt.Window w : java.awt.Window.getWindows()) {
                        if (w instanceof javax.swing.JDialog && w.isVisible()) {
                            javax.swing.JDialog dialog = (javax.swing.JDialog) w;
                            lastDialogTitle = dialog.getTitle();
                            javax.swing.JOptionPane pane = findJOptionPane(dialog);
                            if (pane != null && pane.getMessage() != null) {
                                lastDialogMessage = pane.getMessage().toString();
                            }
                            dialog.dispose();
                            found = true;
                            break;
                        }
                    }
                    if (found) break;
                }
            } catch (InterruptedException e) {
                // Ignore
            }
        });
        closer.start();
        
        Method submit = Window.class.getDeclaredMethod("handleSubmit");
        submit.setAccessible(true);
        try {
            submit.invoke(window);
        } catch (Exception e) {
            if (e.getCause() != null) {
                throw new RuntimeException(e.getCause());
            }
            throw e;
        }
        
        closer.join();
    }

    private javax.swing.JOptionPane findJOptionPane(java.awt.Container container) {
        for (java.awt.Component comp : container.getComponents()) {
            if (comp instanceof javax.swing.JOptionPane) {
                return (javax.swing.JOptionPane) comp;
            }
            if (comp instanceof java.awt.Container) {
                javax.swing.JOptionPane pane = findJOptionPane((java.awt.Container) comp);
                if (pane != null) return pane;
            }
        }
        return null;
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testFormClear() {
        try {
            Window window = new Window("Test", 500, 500);
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            Field cbField = Window.class.getDeclaredField("carreraComboBox");
            cbField.setAccessible(true);
            JComboBox<String> carreraComboBox = (JComboBox<String>) cbField.get(window);

            // Set some values
            fields.get("nombre").setText("Alice");
            fields.get("apellido").setText("Smith");
            fields.get("edad").setText("22");
            fields.get("email").setText("alice@uni.edu");
            carreraComboBox.setSelectedIndex(2);

            // Call handleClear
            Method clearMethod = Window.class.getDeclaredMethod("handleClear");
            clearMethod.setAccessible(true);
            clearMethod.invoke(window);

            // Assert everything is cleared
            assertEquals("", fields.get("nombre").getText());
            assertEquals("", fields.get("apellido").getText());
            assertEquals("", fields.get("edad").getText());
            assertEquals("", fields.get("email").getText());
            assertEquals(0, carreraComboBox.getSelectedIndex(), "Combo box should be reset to index 0");

            window.dispose();
        } catch (Exception e) {
            fail("Form clear event test failed: " + e.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testEmailFormatValidation() {
        try {
            Window window = new Window("Test", 500, 500);
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            fields.get("nombre").setText("Alice");
            fields.get("apellido").setText("Smith");
            fields.get("edad").setText("22");
            fields.get("email").setText("alice-at-domain.com"); // Invalid email format

            clickSubmitAndCaptureDialog(window);

            assertEquals("Email inválido", lastDialogTitle);
            assertTrue(lastDialogMessage.contains("no parece ser válido"));

            window.dispose();
        } catch (Exception e) {
            fail("Email format validation test failed: " + e.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testSuccessfulFormSubmit() {
        try {
            Window window = new Window("Test", 500, 500);
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            Field cbField = Window.class.getDeclaredField("carreraComboBox");
            cbField.setAccessible(true);
            JComboBox<String> carreraComboBox = (JComboBox<String>) cbField.get(window);

            fields.get("nombre").setText("Alice");
            fields.get("apellido").setText("Smith");
            fields.get("edad").setText("22");
            fields.get("email").setText("alice@domain.com");
            carreraComboBox.setSelectedIndex(1); // "Medicina"

            clickSubmitAndCaptureDialog(window);

            assertEquals("Información Personal", lastDialogTitle);
            assertTrue(lastDialogMessage.contains("Nombre: Alice"));
            assertTrue(lastDialogMessage.contains("Apellido: Smith"));
            assertTrue(lastDialogMessage.contains("Edad: 22"));
            assertTrue(lastDialogMessage.contains("Carrera: Medicina"));
            assertTrue(lastDialogMessage.contains("Email: alice@domain.com"));

            window.dispose();
        } catch (Exception e) {
            fail("Successful form submit test failed: " + e.getMessage());
        }
    }
}
