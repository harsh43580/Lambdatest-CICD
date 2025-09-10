package com.Harsh.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.openqa.selenium.MutableCapabilities;

import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class WikipediaTest {

    private RemoteWebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        // 🔒 Hardcoded LambdaTest credentials (only for local use!)
        String username = "harshc";
        String accessKey = "LT_88k1bI6lm83G4JpruXAGqLXZze0X4jprV7hYS68o1UDweyA";

        try {
            // Browser & platform capabilities
            MutableCapabilities capabilities = new MutableCapabilities();
            capabilities.setCapability("browserName", "Chrome");
            capabilities.setCapability("browserVersion", "latest");

            Map<String, Object> ltOptions = new HashMap<>();
            ltOptions.put("platformName", "Windows 11");
            ltOptions.put("build", "Localhost Test Build");
            ltOptions.put("name", "Localhost App Test");
            ltOptions.put("selenium_version", "4.21.0");

            // 🔑 Tunnel configs (for Jenkins)
            ltOptions.put("tunnel", true);
            ltOptions.put("tunnelName", "jenkinsTunnel"); // must match tunnelName when starting LT tunnel in Jenkins

            capabilities.setCapability("LT:Options", ltOptions);

            // Connect to LambdaTest Remote WebDriver
            URL hubUrl = java.net.URI.create(
                "https://" + username + ":" + accessKey + "@hub.lambdatest.com/wd/hub"
            ).toURL();
            driver = new RemoteWebDriver(hubUrl, capabilities);

            driver.manage().window().maximize();
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            System.out.println("Connected to LambdaTest successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to initialize RemoteWebDriver: " + e.getMessage());
        }
    }

    @Test
    public void openLocalhostApp() {
        try {
            driver.get("http://localhost:8080/");

            // ✅ Adjust checks according to your app
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("h1")));

            WebElement header = driver.findElement(By.tagName("h1"));
            String headerText = header.getText();

            System.out.println("Localhost page header: " + headerText);

            // Example assertion (update text to match your app’s UI)
            Assert.assertTrue(headerText.contains("Sign in"), "Header does not contain 'Sign in'");

            // Mark test as passed in LambdaTest
            driver.executeScript("lambda-status=passed");

            // Keep session visible for 5 sec
            Thread.sleep(5000);

        } catch (Exception e) {
            e.printStackTrace();

            // Mark test as failed in LambdaTest
            driver.executeScript("lambda-status=failed");

            Assert.fail("Test failed due to exception: " + e.getMessage());
        }
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("Driver quit successfully.");
        }
    }
}
