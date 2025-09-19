package multiplewindows;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import org.testng.annotations.*;   // Import TestNG annotations

import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.time.Duration;

public class RediffMultipleWindow {

    WebDriver driver = null;
    Scanner sc;
    ExtentReports extent;
    ExtentSparkReporter sparkReporter;
    ExtentTest extentTest;
    String parentWindow;

    // ----------------- Before Suite -----------------
    @BeforeSuite
    public void setupReport() {
        sparkReporter = new ExtentSparkReporter("ExtentReport.html");
        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        extent.setSystemInfo("Host Name", "Rediff Test Host");
        extent.setSystemInfo("Environment", "QA");
        extent.setSystemInfo("User Name", "Snowlin");

        sparkReporter.config().setDocumentTitle("Rediff Multiple Window Test Report");
        sparkReporter.config().setReportName("Rediff Automation Results");
        sparkReporter.config().setTheme(Theme.DARK);

        System.out.println("Extent Report Setup Completed.");
    }

    // ----------------- Before Class -----------------
    @BeforeClass
    public void setupBrowser() {
        sc = new Scanner(System.in);
        System.out.println("Enter the Browser:");
        String browser = sc.nextLine();

        if (browser.equalsIgnoreCase("Chrome")) {
            System.setProperty("webdriver.chrome.driver", "C:\\Users\\2425521\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
            driver = new ChromeDriver();
        } else if (browser.equalsIgnoreCase("edge")) {
            System.setProperty("webdriver.edge.driver", "C:\\Users\\2425521\\Downloads\\edgedriver_win64\\msedgedriver.exe");
            driver = new EdgeDriver();
        } else {
            System.out.println("Invalid Browser");
            throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        driver.manage().window().maximize();
        System.out.println("Browser Launched Successfully.");
    }

    // ----------------- Before Method -----------------
    @BeforeMethod
    public void startTest() {
        extentTest = extent.createTest("Rediff Multiple Window Scenario");
        extentTest.log(Status.INFO, "Starting Rediff Multiple Window Scenario.");
    }

    // ----------------- Test -----------------
    @Test
    public void testMultipleWindows() throws Exception {
        try {
            driver.get("https://www.rediff.com");
            extentTest.log(Status.INFO, "Navigated to Rediff.com");

            // Screenshot Home
            ScreenshotUtil.takeScreenshot(driver, "rediff_homepage.png");
            extentTest.addScreenCaptureFromPath("rediff_homepage.png", "Rediff Homepage");

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement createAccountLink = wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Create Account")));
            createAccountLink.click();

            parentWindow = driver.getWindowHandle();

            // Switch to Create Account page
            Set<String> allWindows = driver.getWindowHandles();
            for (String window : allWindows) {
                if (!window.equals(parentWindow)) {
                    driver.switchTo().window(window);
                    break;
                }
            }

            extentTest.log(Status.INFO, "Switched to Create Account page. Title: " + driver.getTitle());
            ScreenshotUtil.takeScreenshot(driver, "rediff_create_account_page.png");
            extentTest.addScreenCaptureFromPath("rediff_create_account_page.png", "Create Account Page");

            // List links
            List<WebElement> links = driver.findElements(By.tagName("a"));
            extentTest.log(Status.INFO, "Total links on Create Account page: " + links.size());

            // Click Terms and Conditions
            WebElement termsLink = driver.findElement(By.linkText("terms and conditions"));
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView(true);", termsLink);
            wait.until(ExpectedConditions.elementToBeClickable(termsLink));
            js.executeScript("arguments[0].click();", termsLink);

            // Switch to Terms window
            Set<String> allWindowsAfterTerms = driver.getWindowHandles();
            String termsWindowHandle = null;
            for (String handle : allWindowsAfterTerms) {
                if (!handle.equals(parentWindow) && !handle.equals(driver.getWindowHandle())) {
                    termsWindowHandle = handle;
                    break;
                }
            }

            if (termsWindowHandle != null) {
                driver.switchTo().window(termsWindowHandle);
                extentTest.log(Status.INFO, "Switched to Terms and Conditions page. Title: " + driver.getTitle());

                ScreenshotUtil.takeScreenshot(driver, "rediff_terms_conditions_page.png");
                extentTest.addScreenCaptureFromPath("rediff_terms_conditions_page.png", "Terms and Conditions Page");
            }

            // Validate title
            String expectedTitle = "Rediffmail: Terms and Conditions";
            String actualTitle = driver.getTitle();
            if (actualTitle.equals(expectedTitle)) {
                extentTest.log(Status.PASS, "Title matches: " + actualTitle);
            } else {
                extentTest.log(Status.FAIL, "Title does not match. Expected: " + expectedTitle + ", Actual: " + actualTitle);
            }

            driver.close(); // close child
            driver.switchTo().window(parentWindow);

            ScreenshotUtil.takeScreenshot(driver, "result_screenshot.png");
            extentTest.addScreenCaptureFromPath("result_screenshot.png", "Parent Window After Return");

        } catch (Exception e) {
            extentTest.log(Status.FAIL, "Test failed: " + e.getMessage());
            throw e;
        }
    }

    // ----------------- After Method -----------------
    @AfterMethod
    public void endTest() {
        extentTest.log(Status.INFO, "Test execution finished.");
    }

    // ----------------- After Class -----------------
    @AfterClass
    public void closeBrowser() {
        if (driver != null) {
            driver.quit();
            System.out.println("Browser Closed.");
        }
        if (sc != null) {
            sc.close();
        }
    }

    // ----------------- After Suite -----------------
    @AfterSuite
    public void tearDownReport() {
        if (extent != null) {
            extent.flush();
            System.out.println("Extent Report generated successfully: ExtentReport.html");
        }
    }
}