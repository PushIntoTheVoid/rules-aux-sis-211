import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import javax.swing.JTextField;

public class FormValidationTest {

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
            // Unwrapping reflection target exception if any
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
    public void testEmptyFieldsValidation() {
        try {
            Window window = new Window("Test", 500, 500);
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            // Set some fields empty
            fields.get("nombre").setText("");
            fields.get("apellido").setText("Perez");
            fields.get("edad").setText("25");
            fields.get("email").setText("test@domain.com");

            clickSubmitAndCaptureDialog(window);

            assertEquals("Campos incompletos", lastDialogTitle);
            assertTrue(lastDialogMessage.contains("complete todos los campos"));

            window.dispose();
        } catch (Exception e) {
            fail("Empty fields validation test failed: " + e.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testNonNumericAgeValidation() {
        try {
            Window window = new Window("Test", 500, 500);
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            fields.get("nombre").setText("Juan");
            fields.get("apellido").setText("Perez");
            fields.get("edad").setText("twenty");
            fields.get("email").setText("test@domain.com");

            clickSubmitAndCaptureDialog(window);

            assertEquals("Edad inválida", lastDialogTitle);
            assertTrue(lastDialogMessage.contains("entero válido"));

            window.dispose();
        } catch (Exception e) {
            fail("Non-numeric age validation test failed: " + e.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testAgeOutOfBoundsValidation() {
        try {
            Window window = new Window("Test", 500, 500);
            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            fields.get("nombre").setText("Juan");
            fields.get("apellido").setText("Perez");
            fields.get("edad").setText("150");
            fields.get("email").setText("test@domain.com");

            clickSubmitAndCaptureDialog(window);

            assertEquals("Edad inválida", lastDialogTitle);
            assertTrue(lastDialogMessage.contains("entre 1 y 120"));

            // Test negative age
            fields.get("edad").setText("-5");
            clickSubmitAndCaptureDialog(window);
            assertEquals("Edad inválida", lastDialogTitle);
            assertTrue(lastDialogMessage.contains("entre 1 y 120"));

            window.dispose();
        } catch (Exception e) {
            fail("Age out of bounds validation test failed: " + e.getMessage());
        }
    }
}
