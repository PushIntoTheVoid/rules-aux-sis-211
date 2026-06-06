import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.awt.Color;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import ui.Panel;
import ui.Label;

public class FormChallengesTest {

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
    public void testGradientColorsChanged() {
        try {
            Window window = new Window("Test", 500, 500);
            Field bgField = Window.class.getDeclaredField("backgroundPanel");
            bgField.setAccessible(true);
            Panel bgPanel = (Panel) bgField.get(window);
            assertNotNull(bgPanel, "backgroundPanel should be instantiated");

            // Inspect bgOneColor and bgTwoColor via reflection from Panel
            Field c1Field = Panel.class.getDeclaredField("bgOneColor");
            c1Field.setAccessible(true);
            Color c1 = (Color) c1Field.get(bgPanel);

            Field c2Field = Panel.class.getDeclaredField("bgTwoColor");
            c2Field.setAccessible(true);
            Color c2 = (Color) c2Field.get(bgPanel);

            Color defaultColor1 = new Color(5, 25, 55);
            Color defaultColor2 = new Color(168, 235, 18);

            assertNotEquals(defaultColor1, c1, "bgOneColor must be changed from the default (Desafio 2)");
            assertNotEquals(defaultColor2, c2, "bgTwoColor must be changed from the default (Desafio 2)");

            window.dispose();
        } catch (Exception e) {
            fail("Gradient colors verification test failed: " + e.getMessage());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testSubmitCounterUpdatesOnSuccess() {
        try {
            Window window = new Window("Test", 500, 500);
            Field counterField = Window.class.getDeclaredField("submitCount");
            counterField.setAccessible(true);

            assertEquals(0, ((Integer) counterField.get(window)).intValue(), "Initial submission count must be 0");

            Field fieldsField = Window.class.getDeclaredField("fields");
            fieldsField.setAccessible(true);
            Map<String, JTextField> fields = (Map<String, JTextField>) fieldsField.get(window);

            // Trigger submit that fails validation (empty fields)
            fields.get("nombre").setText("");
            fields.get("apellido").setText("Smith");
            fields.get("edad").setText("22");
            fields.get("email").setText("test@domain.com");

            clickSubmitAndCaptureDialog(window);
            assertEquals(0, ((Integer) counterField.get(window)).intValue(), "Submission count must NOT increment on validation failure");

            // Trigger successful submit
            fields.get("nombre").setText("Alice");
            fields.get("apellido").setText("Smith");
            fields.get("edad").setText("22");
            fields.get("email").setText("test@domain.com");

            clickSubmitAndCaptureDialog(window);
            assertEquals(1, ((Integer) counterField.get(window)).intValue(), "Submission count must increment on successful submission (Desafio 3)");

            // Verify subMissionLabel updates
            Field labelField = Window.class.getDeclaredField("subMissionLabel");
            labelField.setAccessible(true);
            Label subMissionLabel = (Label) labelField.get(window);
            assertNotNull(subMissionLabel, "subMissionLabel should be declared (Desafio 3)");
            assertTrue(subMissionLabel.getText().contains("1"), "subMissionLabel text should contain the updated count '1'");

            window.dispose();
        } catch (Exception e) {
            fail("Submit counter test failed: " + e.getMessage());
        }
    }
}
