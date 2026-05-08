import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

public class HouseTest {

    @Test
    void testClassExists() {
        try {
            Class.forName("House");
        } catch (ClassNotFoundException e) {
            fail("La clase House no existe");
        }
    }

    @Test
    void testFieldsArePrivate() {
        try {
            Class<?> clazz = Class.forName("House");
            Field lengthField = clazz.getDeclaredField("length");
            Field priceField = clazz.getDeclaredField("price");

            assertTrue(Modifier.isPrivate(lengthField.getModifiers()), "El atributo length debe ser privado");
            assertTrue(Modifier.isPrivate(priceField.getModifiers()), "El atributo price debe ser privado");
        } catch (Exception e) {
            fail("Error al verificar atributos: " + e.getMessage());
        }
    }

    @Test
    void testConstructorAndGetters() {
        // Usamos reflexión para instanciar si queremos evitar errores de compilación en el Grader
        // Pero para simplicidad, asumimos que el estudiante proveerá la clase.
        // Si no compila, el .bat lo atrapará.
        
        // Re-implementing with reflection to be safer during Grader execution if some classes are missing
        try {
            Class<?> clazz = Class.forName("House");
            Object house = clazz.getConstructor(double.class, double.class).newInstance(50.0, 150000.0);
            
            double length = (double) clazz.getMethod("getLength").invoke(house);
            double price = (double) clazz.getMethod("getPrice").invoke(house);
            
            assertEquals(50.0, length, 0.01, "getLength() debe retornar el valor correcto");
            assertEquals(150000.0, price, 0.01, "getPrice() debe retornar el valor correcto");
        } catch (Exception e) {
            fail("Error en constructor o getters: " + e.getMessage());
        }
    }
}
