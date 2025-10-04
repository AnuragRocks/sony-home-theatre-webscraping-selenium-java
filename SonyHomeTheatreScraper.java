import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.JavascriptExecutor;
import java.io.FileWriter;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class SonyHomeTheatreScraper {
    public static void main(String[] args) throws Exception {
        // Set up Chrome options
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        
        // Update this path to your chromedriver location
        System.setProperty("webdriver.chrome.driver", "C:\\Windows\\chromedriver.exe");

        WebDriver driver = new ChromeDriver(options);
        
        try {
            driver.get("https://www.sony.ca/en/home-theatre-sound-bars/home-theatre-systems");

            // Wait for the page to load completely
            WebDriverWait wait = new WebDriverWait(driver, java.time.Duration.ofSeconds(20));
            
            // Wait for the product gallery component to load
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("product-gallery")));
            
            // Give additional time for the dynamic content and prices to load
            Thread.sleep(5000);
            
            // Scroll down to ensure all content is loaded
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
            Thread.sleep(3000);
            
            // Scroll back up
            js.executeScript("window.scrollTo(0, 0);");
            Thread.sleep(2000);

            FileWriter csvWriter = new FileWriter("sony_home_theatres.csv");
            csvWriter.append("Product Name,Price,Model,Rating,Features,Product URL\n");

            Set<String> processedProducts = new HashSet<>();
            
            System.out.println("Starting to scrape Sony Home Theatre products...");
            
            // Look for price elements first to understand the structure
            List<WebElement> priceElements = driver.findElements(By.xpath("//*[contains(text(), '$') and contains(text(), ',')]"));
            System.out.println("Found " + priceElements.size() + " potential price elements");
            
            for (WebElement priceElement : priceElements) {
                try {
                    String priceText = priceElement.getText().trim();
                    if (priceText.matches(".*\\$[0-9,]+\\.?[0-9]*.*")) {
                        System.out.println("Found price: " + priceText);
                        
                        // Try to find the product name near this price
                        WebElement parentElement = priceElement;
                        String productName = "";
                        String productModel = "";
                        String rating = "";
                        String features = "";
                        String productUrl = "";
                        
                        // Search up the DOM tree for product information
                        for (int level = 0; level < 10; level++) {
                            try {
                                parentElement = parentElement.findElement(By.xpath(".."));
                                
                                // Look for product name
                                if (productName.isEmpty()) {
                                    List<WebElement> nameElements = parentElement.findElements(By.xpath(".//*[contains(text(), 'BRAVIA') or contains(text(), 'HT-') or contains(text(), 'Theatre')]"));
                                    for (WebElement nameEl : nameElements) {
                                        String name = nameEl.getText().trim();
                                        if (name.length() > 5 && name.length() < 200 && !name.equals(priceText)) {
                                            productName = name;
                                            break;
                                        }
                                    }
                                }
                                
                                // Look for rating
                                if (rating.isEmpty()) {
                                    List<WebElement> ratingElements = parentElement.findElements(By.xpath(".//*[contains(@class, 'rating') or contains(@class, 'star') or contains(text(), '4.5') or contains(text(), '5.0')]"));
                                    if (!ratingElements.isEmpty()) {
                                        rating = ratingElements.get(0).getText().trim();
                                    }
                                }
                                
                                // Look for link
                                if (productUrl.isEmpty()) {
                                    List<WebElement> linkElements = parentElement.findElements(By.tagName("a"));
                                    for (WebElement link : linkElements) {
                                        String href = link.getAttribute("href");
                                        if (href != null && href.contains("sony.ca") && (href.contains("ht-") || href.contains("bravia"))) {
                                            productUrl = href;
                                            break;
                                        }
                                    }
                                }
                                
                            } catch (Exception e) {
                                break;
                            }
                        }
                        
                        // If we didn't find a good product name, skip this price
                        if (productName.isEmpty() || productName.length() < 5) {
                            continue;
                        }
                        
                        // Extract model from name
                        if (productName.contains("HT-")) {
                            int start = productName.indexOf("HT-");
                            int end = start + 6; // HT-XXX format
                            if (end <= productName.length()) {
                                productModel = productName.substring(start, end);
                            }
                        } else if (productName.contains("BRAVIA")) {
                            if (productName.contains("Theatre Quad")) {
                                productModel = "BRAVIA Theatre Quad";
                            } else if (productName.contains("Theatre System")) {
                                productModel = "BRAVIA Theatre System";
                            }
                        }
                        
                        // Clean up the data
                        productName = productName.replace("\"", "'");
                        priceText = priceText.replace("\"", "'");
                        
                        // Check if we've already processed this product
                        String productKey = productName + "_" + priceText;
                        if (processedProducts.contains(productKey)) {
                            continue;
                        }
                        processedProducts.add(productKey);
                        
                        // Look for features in the product name or nearby elements
                        if (productName.toLowerCase().contains("dolby atmos")) {
                            features += "Dolby Atmos; ";
                        }
                        if (productName.toLowerCase().contains("360 spatial")) {
                            features += "360 Spatial Sound Mapping; ";
                        }
                        if (productName.toLowerCase().contains("5.1ch")) {
                            features += "5.1 Channel; ";
                        }
                        if (productName.toLowerCase().contains("1,000 w")) {
                            features += "1,000W Total Power; ";
                        }
                        if (features.isEmpty()) {
                            features = "Premium Home Theatre System";
                        }
                        
                        csvWriter.append("\"" + productName + "\",\"" + priceText + "\",\"" + productModel + "\",\"" + rating + "\",\"" + features + "\",\"" + productUrl + "\"\n");
                        System.out.println("Scraped: " + productName + " - " + priceText);
                    }
                } catch (Exception e) {
                    System.out.println("Error processing price element: " + e.getMessage());
                }
            }
            
            // Also try to get products without visible prices
            System.out.println("\nLooking for additional products without prices...");
            List<WebElement> productElements = driver.findElements(By.xpath("//*[contains(text(), 'BRAVIA Theatre') or contains(text(), 'HT-A') or contains(text(), 'HT-S')]"));
            
            for (WebElement productElement : productElements) {
                try {
                    String name = productElement.getText().trim();
                    if (name.length() > 10 && name.length() < 200) {
                        // Check if we already have this product
                        boolean alreadyProcessed = false;
                        for (String processed : processedProducts) {
                            if (processed.contains(name.substring(0, Math.min(20, name.length())))) {
                                alreadyProcessed = true;
                                break;
                            }
                        }
                        
                        if (!alreadyProcessed) {
                            String model = "";
                            if (name.contains("HT-")) {
                                int start = name.indexOf("HT-");
                                int end = start + 6;
                                if (end <= name.length()) {
                                    model = name.substring(start, end);
                                }
                            } else if (name.contains("BRAVIA")) {
                                model = "BRAVIA Theatre Series";
                            }
                            
                            csvWriter.append("\"" + name + "\",\"Contact for Price\",\"" + model + "\",\"\",\"Premium Home Theatre System\",\"\"\n");
                            System.out.println("Additional product: " + name);
                            processedProducts.add(name + "_no_price");
                        }
                    }
                } catch (Exception e) {
                    // Skip this element
                }
            }

            csvWriter.flush();
            csvWriter.close();

            System.out.println("\nScraping complete! Total products found: " + processedProducts.size());
            System.out.println("Data saved to sony_home_theatres.csv");
            
        } finally {
            driver.quit();
        }
    }
}
