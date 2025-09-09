package com.Harsh.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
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

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        // Read LambdaTest credentials ONLY from environment variables
        String username = System.getenv("LT_USERNAME");
        String accessKey = System.getenv("LT_ACCESS_KEY");

        if (username == null || accessKey == null) {
            throw new RuntimeException("LT_USERNAME or LT_ACCESS_KEY environment variable not set!");
        }

        try {
            // Browser & platform capabilities
            MutableCapabilities capabilities = new MutableCapabilities();
            capabilities.setCapability("browserName", "Chrome");
            capabilities.setCapability("browserVersion", "latest");

            Map<String, Object> ltOptions = new HashMap<>();
            ltOptions.put("platformName", "Windows 11");
            ltOptions.put("build", "Wikipedia Test Build");
            ltOptions.put("name", "Wikipedia Search Test");
            ltOptions.put("selenium_version", "4.21.0");

            capabilities.setCapability("LT:Options", ltOptions);

            // Connect to LambdaTest Remote WebDriver (Java 20 safe)
            URL hubUrl = java.net.URI.create("https://" + username + ":" + accessKey + "@hub.lambdatest.com/wd/hub").toURL();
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
    public void searchWikipedia() {
        try {
            driver.get("https://www.wikipedia.org/");
            WebElement searchBox = driver.findElement(By.id("searchInput"));
            searchBox.sendKeys("Selenium (software)");
            searchBox.submit();

            wait.until(ExpectedConditions.titleContains("Selenium"));
            String title = driver.getTitle();
            System.out.println("Page title: " + title);
            Assert.assertTrue(title.contains("Selenium"), "Title does not contain 'Selenium'");
        } catch (Exception e) {
            e.printStackTrace();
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
