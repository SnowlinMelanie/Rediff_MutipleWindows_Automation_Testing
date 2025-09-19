package multiplewindows;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;

import java.io.IOException;
import java.nio.file.Files; // Import Files for creating temporary directory
import java.nio.file.Path; // Import Path for creating temporary directory

/**
 * Utility class for setting up and providing WebDriver instances.
 */
public class WebDriverSetup {

    /**
     * Initializes and returns a WebDriver instance based on the specified browser.
     *
     * @param browser The name of the browser (e.g., "Chrome", "Edge").
     * @return A WebDriver instance.
     * @throws IllegalArgumentException If an invalid browser name is provided.
     */
    public static WebDriver getDriver(String browser) {
        WebDriver driver = null;
        if (browser.equalsIgnoreCase("Chrome")) {
            ChromeOptions options = new ChromeOptions();
            options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
            options.addArguments("disable-popup-blocking");

            // --- FIX FOR "user data directory is already in use" ERROR ---
            try {
                // Create a temporary directory for user data
                Path userDataDir = Files.createTempDirectory("chrome_profile_");
                options.addArguments("--user-data-dir=" + userDataDir.toAbsolutePath().toString());
                // Optional: To see Chrome running without a visible browser window, uncomment the line below.
                // options.addArguments("--headless");
            } catch (IOException e) {
                System.err.println("Error creating temporary user data directory: " + e.getMessage());
                // Fallback to default or handle error appropriately
            }
            // -----------------------------------------------------------
            
            System.setProperty("webdriver.chrome.driver", "C:\\Users\\2425521\\Downloads\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe");
            driver = new ChromeDriver(options);
        } else if (browser.equalsIgnoreCase("Edge")) {
            // Edge options can be added similarly if needed
            System.setProperty("webdriver.edge.driver", "C:\\Users\\2425521\\Downloads\\msedgedriver 1.exe");
            driver = new EdgeDriver();
        } else {
            throw new IllegalArgumentException("Invalid Browser: " + browser + ". Please choose 'Chrome' or 'Edge'.");
        }
        return driver;
    }
}