import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JPanel;

public class InterfaceTest {

    @Test
    public void testLabelComponent() {
        try {
            Class<?> clazz = Class.forName("ui.Label");
            assertTrue(JLabel.class.isAssignableFrom(clazz), "ui.Label must extend JLabel");
        } catch (ClassNotFoundException e) {
            fail("ui.Label component not found");
        }
    }

    @Test
    public void testInputFieldComponent() {
        try {
            Class<?> clazz = Class.forName("ui.InputField");
            assertTrue(JTextField.class.isAssignableFrom(clazz), "ui.InputField must extend JTextField");
        } catch (ClassNotFoundException e) {
            fail("ui.InputField component not found");
        }
    }

    @Test
    public void testButtonComponent() {
        try {
            Class<?> clazz = Class.forName("ui.Button");
            assertTrue(JButton.class.isAssignableFrom(clazz), "ui.Button must extend JButton");
        } catch (ClassNotFoundException e) {
            fail("ui.Button component not found");
        }
    }

    @Test
    public void testPanelComponent() {
        try {
            Class<?> clazz = Class.forName("ui.Panel");
            assertTrue(JPanel.class.isAssignableFrom(clazz), "ui.Panel must extend JPanel");
        } catch (ClassNotFoundException e) {
            fail("ui.Panel component not found");
        }
    }
}
