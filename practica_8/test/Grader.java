import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.engine.TestExecutionResult;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

public class Grader {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass(AllCompleteInterfacesTest.class),
                        selectClass(DataModelsTest.class),
                        selectClass(FileDocumentReaderTest.class),
                        selectClass(HashTableIndexerTest.class),
                        selectClass(RankersTest.class),
                        selectClass(BasicSearcherTest.class),
                        selectClass(AppStructureTest.class))
                .build();

        Launcher launcher = LauncherFactory.create();

        GradingListener listener = new GradingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        listener.printReport();
    }

    private static class GradingListener implements TestExecutionListener {
        private int cat1Passed = 0, cat1Total = 6;
        private int cat2Passed = 0, cat2Total = 3;
        private int cat3Passed = 0, cat3Total = 3;
        private int cat4Passed = 0, cat4Total = 3;
        private int cat5Passed = 0, cat5Total = 2;
        private int cat6Passed = 0, cat6Total = 3;
        private int cat7Passed = 0, cat7Total = 3;

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;
                if (passed) {
                    String uniqueId = testIdentifier.getUniqueId();
                    if (uniqueId.contains("AllCompleteInterfacesTest")) {
                        cat1Passed++;
                    } else if (uniqueId.contains("DataModelsTest")) {
                        cat2Passed++;
                    } else if (uniqueId.contains("FileDocumentReaderTest")) {
                        cat3Passed++;
                    } else if (uniqueId.contains("HashTableIndexerTest")) {
                        cat4Passed++;
                    } else if (uniqueId.contains("RankersTest")) {
                        cat5Passed++;
                    } else if (uniqueId.contains("BasicSearcherTest")) {
                        cat6Passed++;
                    } else if (uniqueId.contains("AppStructureTest")) {
                        cat7Passed++;
                    }
                }
            }
        }

        public void printReport() {
            double score1 = (cat1Passed / (double) cat1Total) * 15.0;
            double score2 = (cat2Passed / (double) cat2Total) * 15.0;
            double score3 = (cat3Passed / (double) cat3Total) * 10.0;
            double score4 = (cat4Passed / (double) cat4Total) * 15.0;
            double score5 = (cat5Passed / (double) cat5Total) * 15.0;
            double score6 = (cat6Passed / (double) cat6Total) * 15.0;
            double score7 = (cat7Passed / (double) cat7Total) * 15.0;
            double totalScore = score1 + score2 + score3 + score4 + score5 + score6 + score7;

            System.out.println("\n========================================================");
            System.out.println("            REPORTE DE CALIFICACION AUTOMATICA");
            System.out.println("========================================================");
            System.out.println(String.format("1. Interfaces completas:          %d/%d tests pasados -> %5.2f / 15.00", cat1Passed, cat1Total, score1));
            System.out.println(String.format("2. Modelos de datos y Processor:  %d/%d tests pasados -> %5.2f / 15.00", cat2Passed, cat2Total, score2));
            System.out.println(String.format("3. Lectura de archivos (NIO.2):   %d/%d tests pasados -> %5.2f / 10.00", cat3Passed, cat3Total, score3));
            System.out.println(String.format("4. Indice invertido:              %d/%d tests pasados -> %5.2f / 15.00", cat4Passed, cat4Total, score4));
            System.out.println(String.format("5. Algoritmos de ranking:         %d/%d tests pasados -> %5.2f / 15.00", cat5Passed, cat5Total, score5));
            System.out.println(String.format("6. Motor de busqueda (Basic):     %d/%d tests pasados -> %5.2f / 15.00", cat6Passed, cat6Total, score6));
            System.out.println(String.format("7. Aplicacion e Inyeccion Func:   %d/%d tests pasados -> %5.2f / 15.00", cat7Passed, cat7Total, score7));
            System.out.println("--------------------------------------------------------");
            System.out.println(String.format("NOTA FINAL:                                            %5.2f / 100.00", totalScore));
            System.out.println("========================================================\n");
        }
    }
}