import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.engine.TestExecutionResult;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import java.util.HashMap;
import java.util.Map;

public class Grader {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass(HouseTest.class),
                        selectClass(LinearModelTest.class),
                        selectClass(MainTest.class))
                .build();

        Launcher launcher = LauncherFactory.create();

        GradingListener listener = new GradingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        listener.printReport();
    }

    private static class GradingListener implements TestExecutionListener {
        private Map<String, Double> testScores = new HashMap<>();
        private Map<String, Boolean> results = new HashMap<>();

        public GradingListener() {
            // 1. Clase House (30 pts)
            testScores.put("HouseTest.testClassExists", 10.0);
            testScores.put("HouseTest.testFieldsArePrivate", 10.0);
            testScores.put("HouseTest.testConstructorAndGetters", 10.0);

            // 2. Clase LinearModel (30 pts)
            testScores.put("LinearModelTest.testClassExists", 10.0);
            testScores.put("LinearModelTest.testPredict", 20.0);

            // 3. Main/App y Desafíos (40 pts)
            testScores.put("MainTest.testAppExists", 10.0);
            testScores.put("MainTest.testMainMethodExists", 10.0);
            testScores.put("MainTest.testChallengesLogic", 20.0);
        }

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                String testName = testIdentifier.getDisplayName().replace("()", "");
                String className = "";

                if (testIdentifier.getParentId().isPresent()) {
                    String parentId = testIdentifier.getParentId().get();
                    if (parentId.contains("HouseTest")) className = "HouseTest.";
                    else if (parentId.contains("LinearModelTest")) className = "LinearModelTest.";
                    else if (parentId.contains("MainTest")) className = "MainTest.";
                }

                String fullTestName = className + testName;
                boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                results.put(fullTestName, passed);
            }
        }

        public void printReport() {
            double scoreHouse = 0;
            double scoreModel = 0;
            double scoreMain = 0;

            for (Map.Entry<String, Boolean> entry : results.entrySet()) {
                if (entry.getValue()) {
                    String name = entry.getKey();
                    double pts = testScores.getOrDefault(name, 0.0);

                    if (name.startsWith("HouseTest")) {
                        scoreHouse += pts;
                    } else if (name.startsWith("LinearModelTest")) {
                        scoreModel += pts;
                    } else if (name.startsWith("MainTest")) {
                        scoreMain += pts;
                    }
                }
            }

            double totalScore = scoreHouse + scoreModel + scoreMain;

            System.out.println("\n========================================");
            System.out.println("      REPORTE DE CALIFICACION");
            System.out.println("========================================");
            System.out.println(String.format("1. Clase House:       %6.2f / 30.00", scoreHouse));
            System.out.println(String.format("2. Clase LinearModel: %6.2f / 30.00", scoreModel));
            System.out.println(String.format("3. App y Desafíos:    %6.2f / 40.00", scoreMain));
            System.out.println("----------------------------------------");
            System.out.println(String.format("NOTA FINAL:           %6.2f / 100.00", totalScore));
            System.out.println("========================================\n");

            if (totalScore < 99.9) {
                System.out.println("Sugerencia: Revisa los desafíos y la estructura de clases en ENUNCIADO.md");
            } else {
                System.out.println("¡Excelente trabajo! Has completado todos los requisitos.");
            }
        }
    }
}
