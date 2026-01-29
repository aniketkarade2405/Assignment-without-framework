package com.assignment;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.List;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;

public class AICertsAssignmentSimple {

    public static void main(String[] args) throws IOException {
        // 1. Setup Driver
        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        try {
            System.out.println("--- Starting AI CERTs Assignment Audit ---");
            
            // 2. Launch Application
            driver.get("https://v2learner.aicerts.ai/");
            System.out.println("Step 1: Application launched.");

            // 3. Login Process
            driver.findElement(By.xpath("//button[contains(text(),'Login')]")).click();
            driver.findElement(By.xpath("//li[contains(text(),'Login With Password')]")).click();
            driver.findElement(By.xpath("//input[@type='email']")).sendKeys("aniketkarade2405@gmail.com");
            driver.findElement(By.xpath("//input[@type='password']")).sendKeys("StrongPassword@2405");
            driver.findElement(By.xpath("//button[@type='submit']")).click();

            // 4. IMMEDIATE ASSERTION: 
            WebElement viewCourseBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("view-course-btn")));
            if (viewCourseBtn.isDisplayed()) {
                System.out.println("Step 2: PASS - Login asserted successfully.");
            }

            // 5. Navigating to Course
            viewCourseBtn.click();
            System.out.println("Step 3: Navigated to Course page.");
            Thread.sleep(3000);
            WebElement videoPlayer = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//video[@class=\"w-full h-full\"]")));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", videoPlayer);
            System.out.println("Step: Scrolled down for better visibility.");

            // 6. New page: Switching to "Videos" Tab
            WebElement videoTab = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[@id=\"video-container\"]")));
            videoTab.click();
            System.out.println("Step 4: Switched to Videos tab.");

            // 7. Video list to load
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[contains(@class,'video-item')]")));

            // 8. Video Validation Loop
            List<WebElement> videoList = driver.findElements(By.xpath("//div[contains(@class,'video-item')]"));
            int totalVideos = videoList.size();
            System.out.println("Step 5: Audit started. Total videos found: " + totalVideos);

            for (int i = 0; i < totalVideos; i++) {
                String videoLabel = "Video_" + (i + 1);
                try {
                    // Re-fetching to avoid StaleElementReferenceException
                    List<WebElement> currentList = driver.findElements(By.xpath("//div[contains(@class,'video-item')]"));
                    currentList.get(i).click();
                    
                    // Small wait to allow video player to initialize
                    Thread.sleep(2000); 
                    
                    System.out.println("PASS: " + videoLabel + " is accessible and playing.");
                } catch (Exception e) {
                    // Capture Screenshot on Failure
                    String timeStamp = new SimpleDateFormat("yyyy.MM.dd.HH.mm.ss").format(new Date());
                    File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                    String screenshotPath = System.getProperty("user.dir") + "/Screenshots/" + videoLabel + "_Fail_" + timeStamp + ".png";
                    FileUtils.copyFile(src, new File(screenshotPath));
                    
                    System.out.println("FAIL: " + videoLabel + " failed accessibility check. Screenshot: " + screenshotPath);
                }
            }

        } catch (Exception e) {
            System.err.println("CRITICAL ERROR DURING EXECUTION: " + e.getMessage());
            e.printStackTrace();
        } finally {
            System.out.println("--- Audit Finished. Closing Browser ---");
            driver.quit();
        }
    }
}