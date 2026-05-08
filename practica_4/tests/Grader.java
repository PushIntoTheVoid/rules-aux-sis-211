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
                        selectClass(RecommendationSystemTest.class),
                        selectClass(RecommendationSystemRankingTest.class),
                        selectClass(HelloWorldTest.class))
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
            // RecommendationSystemTest (50 pts)
            testScores.put("RecommendationSystemTest.basicRecommendationTest", 25.0);
            testScores.put("RecommendationSystemTest.testNoMatches", 25.0);

            // RecommendationSystemRankingTest (40 pts)
            testScores.put("RecommendationSystemRankingTest.testOrderOfRecommendation", 20.0);
            testScores.put("RecommendationSystemRankingTest.testPersistenceInHistory", 20.0);

            // HelloWorldTest (10 pts)
            testScores.put("HelloWorldTest.testMainMethodExists", 10.0);
        }

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                String testName = testIdentifier.getDisplayName().replace("()", "");
                String className = "";

                if (testIdentifier.getParentId().isPresent()) {
                    String parentId = testIdentifier.getParentId().get();
                    if (parentId.contains("RecommendationSystemTest"))
                        className = "RecommendationSystemTest.";
                    else if (parentId.contains("RecommendationSystemRankingTest"))
                        className = "RecommendationSystemRankingTest.";
                    else if (parentId.contains("HelloWorldTest"))
                        className = "HelloWorldTest.";
                }

                String fullTestName = className + testName;
                boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                results.put(fullTestName, passed);
            }
        }

        public void printReport() {
            double scoreBasic = 0;
            double scoreRanking = 0;
            double scoreMain = 0;

            for (Map.Entry<String, Boolean> entry : results.entrySet()) {
                if (entry.getValue()) {
                    String name = entry.getKey();
                    double pts = testScores.getOrDefault(name, 0.0);

                    if (name.startsWith("RecommendationSystemTest")) {
                        scoreBasic += pts;
                    } else if (name.startsWith("RecommendationSystemRankingTest")) {
                        scoreRanking += pts;
                    } else if (name.startsWith("HelloWorldTest")) {
                        scoreMain += pts;
                    }
                }
            }

            double totalScore = scoreBasic + scoreRanking + scoreMain;

            System.out.println("\n========================================");
            System.out.println("      REPORTE DE CALIFICACION");
            System.out.println("========================================");
            System.out.println(String.format("1. Recomendación Básica:  %6.2f / 50.00", scoreBasic));
            System.out.println(String.format("2. Ranking e Historial:   %6.2f / 40.00", scoreRanking));
            System.out.println(String.format("3. Estructura App:        %6.2f / 10.00", scoreMain));
            System.out.println("----------------------------------------");
            System.out.println(String.format("NOTA FINAL:               %6.2f / 100.00", totalScore));
            System.out.println("========================================\n");

            if (totalScore < 99.9) {
                System.out.println("Sugerencia: Revisa la lógica de coincidencia y el guardado en el historial.");
            } else {
                System.out.println("¡Excelente trabajo! Todos los tests pasaron.");
            }
        }
    }
}
