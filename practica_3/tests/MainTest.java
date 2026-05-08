import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.io.*;

public class MainTest {

    @Test
    void testAppExists() {
        try {
            Class.forName("App");
        } catch (ClassNotFoundException e) {
            fail("La clase App (o Main) no existe");
        }
    }

    @Test
    void testMainMethodExists() {
        try {
            Class<?> clazz = Class.forName("App");
            clazz.getMethod("main", String[].class);
        } catch (Exception e) {
            fail("El método main no existe en App");
        }
    }

    @Test
    void testChallengesLogic() {
        // Leemos el archivo App.java para buscar pistas de los desafíos
        File file = new File("src/App.java");
        if (!file.exists()) {
            fail("No se encontró el archivo src/App.java");
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean hasScanner = false;
            boolean hasArrayList = false;
            boolean hasLoop = false;
            
            while ((line = br.readLine()) != null) {
                if (line.contains("Scanner")) hasScanner = true;
                if (line.contains("ArrayList<House>") || line.contains("ArrayList <House>")) hasArrayList = true;
                if (line.contains("for") || line.contains("while")) hasLoop = true;
            }
            
            assertTrue(hasScanner, "Debe usar Scanner para la entrada manual");
            assertTrue(hasArrayList, "Debe usar ArrayList para almacenar las casas");
            assertTrue(hasLoop, "Debe usar un bucle para procesar las casas");
            
        } catch (IOException e) {
            fail("Error al leer App.java: " + e.getMessage());
        }
    }
}
