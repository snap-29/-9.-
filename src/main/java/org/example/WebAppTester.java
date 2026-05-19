package org.example;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class WebAppTester {
    private static final Logger logger = LoggerFactory.getLogger(WebAppTester.class);
    private WebDriver driver;
    private final String osName;
    private final String browserName;
    private final String testUrl;
    private final String screenshotDir;

    public WebAppTester(String osName, String browserName, String testUrl) {
        this.osName = osName;
        this.browserName = browserName;
        this.testUrl = testUrl;
        this.screenshotDir = "test-reports/screenshots/" + osName + "/" + browserName + "/";
        File dir = new File(screenshotDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                logger.info("Created directory: {}", screenshotDir);
            }
        }
    }

    public void setupDriver() {
        switch (browserName.toLowerCase()) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--user-agent=" + getUserAgent());
                chromeOptions.addArguments("--window-size=1920,1080");
                chromeOptions.addArguments("--disable-blink-features=AutomationControlled");
                driver = new ChromeDriver(chromeOptions);
                break;
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addPreference("general.useragent.override", getUserAgent());
                driver = new FirefoxDriver(firefoxOptions);
                break;
            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--user-agent=" + getUserAgent());
                driver = new EdgeDriver(edgeOptions);
                break;
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browserName);
        }
    }

    private String getUserAgent() {
        return switch (osName.toLowerCase()) {
            case "windows 11" -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/119.0.0.0 Safari/537.36";
            case "macos sonoma" -> "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 Chrome/119.0.0.0 Safari/537.36";
            case "ubuntu 22.04" -> "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/119.0.0.0 Safari/537.36";
            default -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36";
        };
    }

    public TestResult runTest() {
        TestResult result = new TestResult();
        result.osName = osName;
        result.browserName = browserName;
        result.testTime = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);

        try {
            logger.info("Starting test for {} on {}", browserName, osName);
            setupDriver();
            driver.get(testUrl);
            Thread.sleep(3000);

            result.pageTitle = driver.getTitle();
            result.pageLoaded = driver.getTitle() != null && !driver.getTitle().isEmpty();

            String screenshotName = makeScreenshot("initial_load");
            result.screenshotPaths.add(screenshotName);

            checkCommonElements(result);
            testResponsiveness(result);
            result.success = result.errors.isEmpty();

            logger.info("Test completed for {} on {}: {}", browserName, osName, result.success ? "SUCCESS" : "FAILED");

        } catch (Exception e) {
            result.success = false;
            result.errors.add("Exception: " + e.getMessage());
            logger.error("Test failed for {} on {}", browserName, osName, e);
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
        return result;
    }

    private void checkCommonElements(TestResult result) {
        String[] commonSelectors = {"body", "header", "nav", "main", "footer", "button", "a", "input", "img"};

        for (String selector : commonSelectors) {
            try {
                List<WebElement> elements = driver.findElements(By.cssSelector(selector));
                if (elements.isEmpty()) {
                    result.warnings.add("Missing elements: " + selector);
                }
            } catch (Exception e) {
                result.errors.add("Error finding " + selector + ": " + e.getMessage());
            }
        }
    }

    private void testResponsiveness(TestResult result) {
        int[] widths = {375, 768, 1024, 1440, 1920};
        for (int width : widths) {
            try {
                driver.manage().window().setSize(new Dimension(width, 1080));
                Thread.sleep(1000);
                String screenshotName = makeScreenshot("responsive_" + width);
                result.screenshotPaths.add(screenshotName);
                result.responsiveTests.put(width + "px", "OK");
            } catch (Exception e) {
                result.responsiveTests.put(width + "px", "FAIL: " + e.getMessage());
                result.warnings.add("Problem at width " + width + "px");
            }
        }
    }

    private String makeScreenshot(String name) {
        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            File source = ts.getScreenshotAs(OutputType.FILE);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH-mm-ss"));
            String filename = screenshotDir + name + "_" + timestamp + ".png";
            File destination = new File(filename);
            FileUtils.copyFile(source, destination);
            logger.info("Screenshot saved: {}", filename);
            return filename;
        } catch (Exception e) {
            logger.error("Failed to take screenshot", e);
            return "Screenshot failed: " + e.getMessage();
        }
    }
}