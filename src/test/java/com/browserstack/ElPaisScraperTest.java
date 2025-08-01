package com.browserstack;

import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class ElPaisScraperTest extends BrowserStackTestNGTest {

	@Test
	public void scrapeAndTranslateArticles() throws InterruptedException, MalformedURLException {
	    DesiredCapabilities caps = new DesiredCapabilities();
	    caps.setCapability("os", "Windows");
	    caps.setCapability("os_version", "10");
	    caps.setCapability("browser", "Chrome");
	    caps.setCapability("browser_version", "120.0");
	    caps.setCapability("name", "ElPaisScraperTest");

	    WebDriver driver = new RemoteWebDriver(new URL("https://hub-cloud.browserstack.com/wd/hub"), caps);

	    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
	    driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);

	    driver.get("https://elpais.com/");
	    driver.manage().window().maximize();

        // Accept cookies if present
        try {
            WebElement acceptButton = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[aria-label='Aceptar']")));
            acceptButton.click();
        } catch (Exception ignored) {}

        // Find a visible /opinion/ link
        List<WebElement> links = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//a[contains(@href, '/opinion/')]")));
        WebElement opinionLink = null;
        for (WebElement link : links) {
            if (link.isDisplayed() && link.isEnabled()) {
                opinionLink = link;
                break;
            }
        }

        if (opinionLink == null) {
            throw new NoSuchElementException("No visible /opinion/ link found.");
        }

        // Click the opinion link
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", opinionLink);
        wait.until(ExpectedConditions.elementToBeClickable(opinionLink)).click();

        // Wait for articles list
        List<WebElement> articleLinks = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("article a[href]")));

        int articleCount = Math.min(articleLinks.size(), 3);
        for (int i = 0; i < articleCount; i++) {
            WebElement article = articleLinks.get(i);
            String url = article.getAttribute("href");
            if (!url.startsWith("http")) continue;

            driver.navigate().to(url);

            // Wait for article body to load using any of the 3 known selectors
            try {
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector("div.articulo-cuerpo, div.a_st, div.articulo__contenido")
                ));

                // Try multiple fallback selectors
                WebElement body = null;
                try {
                    body = driver.findElement(By.cssSelector("div.articulo-cuerpo"));
                } catch (NoSuchElementException e1) {
                    try {
                        body = driver.findElement(By.cssSelector("div.a_st"));
                    } catch (NoSuchElementException e2) {
                        try {
                            body = driver.findElement(By.cssSelector("div.articulo__contenido"));
                        } catch (NoSuchElementException e3) {
                            System.out.println("❌ No valid article body found for: " + url);
                            continue;
                        }
                    }
                }

                String content = body.getText();
                String title = driver.getTitle();

                System.out.println("✅ Article Title: " + title);
                System.out.println("📄 Content Preview: " + content.substring(0, Math.min(content.length(), 200)) + "...");
                System.out.println("🌍 URL: " + url);
                System.out.println("--------------------------------------------------");

            } catch (TimeoutException e) {
                System.out.println("⏳ Timeout waiting for article content on: " + url);
            }

            // Go back to article list
            driver.navigate().back();
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.cssSelector("article a[href]")));
            articleLinks = driver.findElements(By.cssSelector("article a[href]"));
        }

        driver.quit();
    }
}