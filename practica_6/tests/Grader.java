import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.LauncherDiscoveryRequest;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.engine.TestExecutionResult;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;

import tests.*;

import java.util.HashMap;
import java.util.Map;

public class Grader {
    public static void main(String[] args) {
        LauncherDiscoveryRequest request = LauncherDiscoveryRequestBuilder.request()
                .selectors(
                        selectClass(PaymentMethodTest.class),
                        selectClass(CreditCardTest.class),
                        selectClass(PayPalTest.class),
                        selectClass(CryptoPaymentTest.class),
                        selectClass(CashPaymentTest.class),
                        selectClass(StoreTest.class)
                )
                .build();

        Launcher launcher = LauncherFactory.create();
        
        GradingListener listener = new GradingListener();
        launcher.registerTestExecutionListeners(listener);
        launcher.execute(request);

        listener.printReport();
    }

    private static class GradingListener implements TestExecutionListener {
        private Map<String, TestSuiteResult> results = new HashMap<>();

        public GradingListener() {
            results.put("PaymentMethodTest", new TestSuiteResult(15, 5));
            results.put("CreditCardTest", new TestSuiteResult(10, 5));
            results.put("PayPalTest", new TestSuiteResult(10, 5));
            results.put("CryptoPaymentTest", new TestSuiteResult(15, 6));
            results.put("CashPaymentTest", new TestSuiteResult(15, 6));
            results.put("StoreTest", new TestSuiteResult(35, 3));
        }

        @Override
        public void executionFinished(TestIdentifier testIdentifier, TestExecutionResult testExecutionResult) {
            if (testIdentifier.isTest()) {
                String className = getTestClassName(testIdentifier);
                boolean passed = testExecutionResult.getStatus() == TestExecutionResult.Status.SUCCESSFUL;

                if (results.containsKey(className)) {
                    results.get(className).addTest(passed);
                }
            }
        }

        private String getTestClassName(TestIdentifier testIdentifier) {
            String uniqueId = testIdentifier.getUniqueId();
            if (uniqueId.contains("PaymentMethodTest")) return "PaymentMethodTest";
            if (uniqueId.contains("CreditCardTest")) return "CreditCardTest";
            if (uniqueId.contains("PayPalTest")) return "PayPalTest";
            if (uniqueId.contains("CryptoPaymentTest")) return "CryptoPaymentTest";
            if (uniqueId.contains("CashPaymentTest")) return "CashPaymentTest";
            if (uniqueId.contains("StoreTest")) return "StoreTest";
            return "";
        }

        public void printReport() {
            double totalScore = 0;

            System.out.println("\n========================================");
            System.out.println("      REPORTE DE CALIFICACION");
            System.out.println("========================================");
            
            totalScore += printSuite("PaymentMethod", results.get("PaymentMethodTest"));
            totalScore += printSuite("CreditCard", results.get("CreditCardTest"));
            totalScore += printSuite("PayPal", results.get("PayPalTest"));
            totalScore += printSuite("CryptoPayment", results.get("CryptoPaymentTest"));
            totalScore += printSuite("CashPayment", results.get("CashPaymentTest"));
            totalScore += printSuite("Store", results.get("StoreTest"));

            System.out.println("========================================");
            System.out.println(String.format("NOTA FINAL: %.2f / 100.00", totalScore));
            System.out.println("========================================\n");
        }

        private double printSuite(String label, TestSuiteResult result) {
            double score = result.getScore();
            System.out.println(String.format("%-15s: %d/%d tests pasados | Puntaje: %.2f / %.2f", 
                label, result.passed, result.total, score, (double)result.maxPoints));
            return score;
        }
    }

    private static class TestSuiteResult {
        int maxPoints;
        int total;
        int passed = 0;

        TestSuiteResult(int maxPoints, int total) {
            this.maxPoints = maxPoints;
            this.total = total;
        }

        void addTest(boolean passed) {
            if (passed) this.passed++;
        }

        double getScore() {
            if (total == 0) return 0;
            return (double) passed / total * maxPoints;
        }
    }
}
