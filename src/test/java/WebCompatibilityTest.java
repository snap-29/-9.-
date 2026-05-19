import org.example.TestResult;
import org.example.TestReportGenerator;
import org.example.WebAppTester;
import org.junit.jupiter.api.*;

import java.util.ArrayList;
import java.util.List;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WebCompatibilityTest {

    private static final String TEST_URL = "https://www.google.com";
    private static final List<TestResult> allResults = new ArrayList<>();

    @Test
    @Order(1)
    @DisplayName("Test on Windows 11 / Chrome")
    public void testWindows11Chrome() {
        runTest("Windows 11", "chrome");
    }

    @Test
    @Order(2)
    @DisplayName("Test on macOS Sonoma / Firefox")
    public void testMacOsFirefox() {
        runTest("macOS Sonoma", "firefox");
    }

    @Test
    @Order(3)
    @DisplayName("Test on Ubuntu 22.04 / Chrome")
    public void testUbuntuChrome() {
        runTest("Ubuntu 22.04", "chrome");
    }

    @Test
    @Order(4)
    @DisplayName("Test on Windows 11 / Edge")
    public void testWindows11Edge() {
        runTest("Windows 11", "edge");
    }

    private void runTest(String osName, String browserName) {
        System.out.println("Running test: " + osName + " / " + browserName);

        WebAppTester tester = new WebAppTester(osName, browserName, TEST_URL);
        TestResult result = tester.runTest();

        synchronized (allResults) {
            allResults.add(result);
        }

        if (result.success) {
            System.out.println("Test PASSED");
        } else {
            System.out.println("Test FAILED");
            for (String error : result.errors) {
                System.out.println("  Error: " + error);
            }
        }

        TestReportGenerator.generateHtmlReport(new ArrayList<>(allResults), "test-reports/report.html");
    }

    @AfterAll
    public static void printSummary() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("TESTING SUMMARY");
        System.out.println("=".repeat(50));

        long passed = 0;
        for (TestResult r : allResults) {
            if (r.success) {
                passed++;
            }
        }

        System.out.println("Successful: " + passed + "/" + allResults.size());
        System.out.println("Failed: " + (allResults.size() - passed) + "/" + allResults.size());
        System.out.println("Report: test-reports/report.html");
    }
}