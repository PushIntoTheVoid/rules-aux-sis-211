
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import org.junit.Test;

public class HelloWorldTest {

    @Test
    void testMainMethodExists() throws Exception {
        Class<?> clazz = Class.forName("App");

        Method mainMethod = clazz.getMethod("main", String[].class);

        assertNotNull(mainMethod, "The main method does not exist in the class");

        int modifiers = mainMethod.getModifiers();
        assertTrue(Modifier.isPublic(modifiers), "The main method must be public");
        assertTrue(Modifier.isStatic(modifiers), "The main method must be static");
        assertEquals(void.class, mainMethod.getReturnType(), "The main method must return void");
    }
}
