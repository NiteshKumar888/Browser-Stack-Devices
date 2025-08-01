package com.browserstack;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.net.URL;
import java.util.Hashtable;
import java.util.Map;

public class BrowserStackTestNGTest {

    public WebDriver driver;

    public static final String USERNAME = "pmniteshkumar_p1ayKZ";
    public static final String AUTOMATE_KEY = "NpPSDqqJ9NyqySxykhHJ";
    public static final String URL = "https://" + USERNAME + ":" + AUTOMATE_KEY + "@hub-cloud.browserstack.com/wd/hub";

    @BeforeMethod(alwaysRun = true)
    @Parameters(value = { "browser", "os", "os_version", "browser_version" })
    public void setUp(String browser, String os, String osVersion, String browserVersion, Method method) throws Exception {
    	DesiredCapabilities caps = new DesiredCapabilities();
    	caps.setCapability("os", "Windows");
    	caps.setCapability("os_version", "10");
    	caps.setCapability("browser", "Chrome");
    	caps.setCapability("browser_version", "120.0");
    	caps.setCapability("name", "ElPaisScraperTest"); // Test name
    	caps.setCapability("build", "Build 1.0"); // Optional

        driver = new RemoteWebDriver(new URL(URL), caps);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}

