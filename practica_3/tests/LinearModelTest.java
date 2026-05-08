import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class LinearModelTest {

    @Test
    void testClassExists() {
        try {
            Class.forName("LinearModel");
        } catch (ClassNotFoundException e) {
            fail("La clase LinearModel no existe");
        }
    }

    @Test
    void testPredict() {
        try {
            Class<?> clazz = Class.forName("LinearModel");
            Object model = clazz.getConstructor(double.class, double.class).newInstance(3000.0, 0.0);
            
            double result = (double) clazz.getMethod("predict", double.class).invoke(model, 90.0);
            assertEquals(270000.0, result, 0.01, "predict(90) con w=3000, b=0 debe ser 270000");
            
            result = (double) clazz.getMethod("predict", double.class).invoke(model, 100.0);
            assertEquals(300000.0, result, 0.01, "predict(100) con w=3000, b=0 debe ser 300000");
        } catch (Exception e) {
            fail("Error en LinearModel: " + e.getMessage());
        }
    }
}
