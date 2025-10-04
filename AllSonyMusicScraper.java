import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.JavascriptExecutor;
import java.time.Duration;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class AllSonyMusicScraper {
    private static final String[] SONY_MUSIC_URLS = {
        "https://www.sony.ca/en/home-theatre-sound-bars/gallery",
        "https://www.sony.ca/en/audio-systems",
        "https://www.sony.ca/en/wireless-speakers",
        "https://www.sony.ca/en/home-theatre-sound-bars/home-theatre-systems"
    };
    
    private static WebDriver driver;
    private static WebDriverWait wait;
    private static Set<String> processedProducts = new HashSet<>();

    public static void main(String[] args) {
        setupDriver();
        try {
            scrapeAllSonyMusicSystems();
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    private static void setupDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36");
        options.addArguments("--disable-web-security");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private static void scrapeAllSonyMusicSystems() {
        try (FileWriter writer = new FileWriter("sony_all_music_systems.csv")) {
            writer.write("Product Name,Price,Model Number,Category,Features,Sound Technology,Rating,Availability,Product URL,Source Page\n");
            
            System.out.println("=== EXTRACTING ALL SONY MUSIC SYSTEMS DATA ===");
            
            for (int i = 0; i < SONY_MUSIC_URLS.length; i++) {
                String url = SONY_MUSIC_URLS[i];
                System.out.println("\n>>> PAGE " + (i + 1) + "/" + SONY_MUSIC_URLS.length + ": " + getPageName(url));
                
                int beforeCount = processedProducts.size();
                scrapeProductsFromPage(url, writer);
                int newProducts = processedProducts.size() - beforeCount;
                
                System.out.println("✓ Extracted " + newProducts + " new products");
                System.out.println("Total products so far: " + processedProducts.size());
                
                if (i < SONY_MUSIC_URLS.length - 1) {
                    try {
                        Thread.sleep(3000);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
            
            System.out.println("\n=== EXTRACTION COMPLETE ===");
            System.out.println("Total Sony music systems extracted: " + processedProducts.size());
            System.out.println("Data saved to: sony_all_music_systems.csv");
            
        } catch (IOException e) {
            System.err.println("Error writing to CSV: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error during scraping: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String getPageName(String url) {
        if (url.contains("soundbars/gallery")) return "Soundbars Gallery";
        if (url.contains("audio-systems")) return "Audio Systems";
        if (url.contains("wireless-speakers")) return "Wireless Speakers";
        if (url.contains("home-theatre-systems")) return "Home Theatre Systems";
        return "Sony Products";
    }

    private static void scrapeProductsFromPage(String url, FileWriter writer) {
        try {
            driver.get(url);
            Thread.sleep(5000);
            
            handleConsentBanners();
            waitForPageLoad();
            loadAllProducts();
            extractProducts(writer, url);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Thread interrupted while scraping " + url);
        } catch (Exception e) {
            System.err.println("Error scraping " + url + ": " + e.getMessage());
        }
    }

    private static void handleConsentBanners() {
        try {
            String[] selectors = {
                "#onetrust-accept-btn-handler",
                "button[id*='accept']",
                "button[class*='accept']"
            };
            
            for (String selector : selectors) {
                try {
                    List<WebElement> buttons = driver.findElements(By.cssSelector(selector));
                    for (WebElement button : buttons) {
                        if (button.isDisplayed()) {
                            button.click();
                            System.out.println("✓ Accepted consent");
                            try {
                                Thread.sleep(2000);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            return;
                        }
                    }
                } catch (Exception e) {
                    // Continue
                }
            }
        } catch (Exception e) {
            // No consent banner
        }
    }

    private static void waitForPageLoad() {
        try {
            String[] waitSelectors = {
                "product-gallery", "[class*='product']", ".aem-Grid", "main"
            };
            
            for (String selector : waitSelectors) {
                try {
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
                    System.out.println("✓ Page loaded");
                    break;
                } catch (Exception e) {
                    // Try next
                }
            }
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        } catch (Exception e) {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static void loadAllProducts() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            
            for (int i = 0; i < 8; i++) {
                js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                try {
                    List<WebElement> loadButtons = driver.findElements(By.cssSelector(
                        "button:contains('Load More'), button:contains('Show More'), .load-more"
                    ));
                    
                    for (WebElement button : loadButtons) {
                        if (button.isDisplayed() && button.isEnabled()) {
                            js.executeScript("arguments[0].click();", button);
                            System.out.println("✓ Clicked load more");
                            try {
                                Thread.sleep(3000);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                            break;
                        }
                    }
                } catch (Exception e) {
                    // No load more buttons
                }
                
                js.executeScript("window.scrollTo(0, 0);");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            System.out.println("✓ All products loaded");
            
        } catch (Exception e) {
            System.out.println("Loading completed with issues");
        }
    }

    private static void extractProducts(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("🔍 Extracting products...");
            
            // Find price elements first (most reliable)
            extractByPrice(writer, sourceUrl);
            
            // Find by product containers
            extractByContainers(writer, sourceUrl);
            
            // Find by product links
            extractByLinks(writer, sourceUrl);
            
        } catch (Exception e) {
            System.err.println("Error in extraction: " + e.getMessage());
        }
    }

    private static void extractByPrice(FileWriter writer, String sourceUrl) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            
            List<WebElement> priceElements = (List<WebElement>) js.executeScript(
                "return Array.from(document.querySelectorAll('*'))" +
                ".filter(el => el.textContent && el.textContent.includes('$'))"
            );
            
            Pattern pricePattern = Pattern.compile("\\$[\\d,]+(?:\\.\\d{2})?");
            
            for (WebElement priceElement : priceElements) {
                try {
                    String priceText = priceElement.getText().trim();
                    Matcher matcher = pricePattern.matcher(priceText);
                    
                    if (matcher.find()) {
                        WebElement container = findProductContainer(priceElement);
                        if (container != null) {
                            String productData = extractProductData(container, matcher.group(), sourceUrl);
                            if (productData != null && saveProduct(productData, writer)) {
                                System.out.println("    ✓ " + productData.split(",")[0]);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Continue
                }
            }
        } catch (Exception e) {
            System.out.println("Price extraction failed: " + e.getMessage());
        }
    }

    private static void extractByContainers(FileWriter writer, String sourceUrl) {
        try {
            List<WebElement> containers = driver.findElements(By.cssSelector(
                "[class*='product'], [class*='item'], [class*='card'], article"
            ));
            
            for (WebElement container : containers) {
                try {
                    if (looksLikeProduct(container)) {
                        String productData = extractProductData(container, null, sourceUrl);
                        if (productData != null && saveProduct(productData, writer)) {
                            System.out.println("    ✓ " + productData.split(",")[0]);
                        }
                    }
                } catch (Exception e) {
                    // Continue
                }
            }
        } catch (Exception e) {
            System.out.println("Container extraction failed: " + e.getMessage());
        }
    }

    private static void extractByLinks(FileWriter writer, String sourceUrl) {
        try {
            List<WebElement> productLinks = driver.findElements(By.cssSelector(
                "a[href*='product'], a[href*='model'], a[href*='sound'], a[href*='theatre']"
            ));
            
            for (WebElement link : productLinks) {
                try {
                    WebElement container = findProductContainer(link);
                    if (container != null) {
                        String productData = extractProductData(container, null, sourceUrl);
                        if (productData != null && saveProduct(productData, writer)) {
                            System.out.println("    ✓ " + productData.split(",")[0]);
                        }
                    }
                } catch (Exception e) {
                    // Continue
                }
            }
        } catch (Exception e) {
            System.out.println("Link extraction failed: " + e.getMessage());
        }
    }

    private static WebElement findProductContainer(WebElement element) {
        WebElement current = element;
        for (int i = 0; i < 15; i++) {
            try {
                if (looksLikeProduct(current)) {
                    return current;
                }
                current = current.findElement(By.xpath(".."));
            } catch (Exception e) {
                break;
            }
        }
        return element;
    }

    private static boolean looksLikeProduct(WebElement element) {
        try {
            String className = element.getAttribute("class");
            if (className != null && className.toLowerCase().contains("product")) {
                return true;
            }
            
            boolean hasImage = !element.findElements(By.cssSelector("img")).isEmpty();
            boolean hasText = element.getText().trim().length() > 20;
            boolean hasLink = !element.findElements(By.cssSelector("a")).isEmpty();
            
            return hasImage && hasText && hasLink;
        } catch (Exception e) {
            return false;
        }
    }

    private static String extractProductData(WebElement container, String knownPrice, String sourceUrl) {
        try {
            // Extract product name
            String productName = extractProductName(container);
            
            // Extract price
            String price = knownPrice != null ? knownPrice : extractPrice(container);
            
            // Extract model
            String model = extractModel(container);
            
            // Determine category
            String category = determineCategory(sourceUrl, productName);
            
            // Extract features
            String features = extractFeatures(container);
            
            // Extract sound technology
            String soundTech = extractSoundTech(container);
            
            // Extract rating
            String rating = extractRating(container);
            
            // Extract availability
            String availability = extractAvailability(container);
            
            // Extract URL
            String productUrl = extractProductUrl(container);
            
            if (productName.equals("Unknown Product") && price.equals("Price not available")) {
                return null;
            }
            
            return String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                cleanField(productName), cleanField(price), cleanField(model),
                cleanField(category), cleanField(features), cleanField(soundTech),
                cleanField(rating), cleanField(availability), cleanField(productUrl),
                cleanField(getPageName(sourceUrl)));
                
        } catch (Exception e) {
            return null;
        }
    }

    private static String extractProductName(WebElement container) {
        String[] selectors = {
            "h1", "h2", "h3", "h4", ".title", ".name", "[class*='title']",
            "[class*='name']", "a[href*='product']"
        };
        
        for (String selector : selectors) {
            try {
                List<WebElement> elements = container.findElements(By.cssSelector(selector));
                for (WebElement element : elements) {
                    String text = element.getText().trim();
                    if (!text.isEmpty() && text.length() > 3 && text.length() < 200 &&
                        !text.toLowerCase().matches(".*(learn more|where to buy|compare|add to).*")) {
                        return text;
                    }
                }
            } catch (Exception e) {
                // Continue
            }
        }
        return "Unknown Product";
    }

    private static String extractPrice(WebElement container) {
        try {
            String allText = container.getText();
            Pattern pricePattern = Pattern.compile("\\$[\\d,]+(?:\\.\\d{2})?");
            Matcher matcher = pricePattern.matcher(allText);
            if (matcher.find()) {
                return matcher.group();
            }
            
            if (allText.toLowerCase().contains("contact")) {
                return "Contact for Price";
            }
        } catch (Exception e) {
            // Continue
        }
        return "Price not available";
    }

    private static String extractModel(WebElement container) {
        try {
            String allText = container.getText();
            Pattern modelPattern = Pattern.compile("(HT-[A-Z0-9]+|[A-Z]{2,3}-[A-Z0-9]+)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = modelPattern.matcher(allText);
            if (matcher.find()) {
                return matcher.group(1);
            }
        } catch (Exception e) {
            // Continue
        }
        return "N/A";
    }

    private static String determineCategory(String sourceUrl, String productName) {
        String name = productName.toLowerCase();
        
        if (sourceUrl.contains("soundbar") || name.contains("soundbar")) return "Soundbar";
        if (sourceUrl.contains("speaker") || name.contains("speaker")) return "Speaker";
        if (sourceUrl.contains("theatre") || name.contains("theatre")) return "Home Theatre";
        if (sourceUrl.contains("audio-systems") || name.contains("audio")) return "Audio System";
        if (name.contains("bravia")) return "Bravia Theatre";
        if (name.contains("receiver")) return "A/V Receiver";
        
        return "Music System";
    }

    private static String extractFeatures(WebElement container) {
        try {
            String allText = container.getText().toLowerCase();
            StringBuilder features = new StringBuilder();
            
            String[] featureKeywords = {
                "dolby atmos", "dts:x", "360 spatial", "wireless", "bluetooth",
                "wi-fi", "subwoofer", "surround", "channels"
            };
            
            for (String feature : featureKeywords) {
                if (allText.contains(feature)) {
                    if (features.length() > 0) features.append("; ");
                    features.append(feature);
                }
            }
            
            return features.length() > 0 ? features.toString() : "N/A";
        } catch (Exception e) {
            return "N/A";
        }
    }

    private static String extractSoundTech(WebElement container) {
        try {
            String allText = container.getText().toLowerCase();
            StringBuilder tech = new StringBuilder();
            
            String[] technologies = {
                "dolby atmos", "dts:x", "360 spatial sound mapping", "ldac",
                "high-resolution audio", "360 reality audio"
            };
            
            for (String t : technologies) {
                if (allText.contains(t)) {
                    if (tech.length() > 0) tech.append(", ");
                    tech.append(t);
                }
            }
            
            return tech.length() > 0 ? tech.toString() : "N/A";
        } catch (Exception e) {
            return "N/A";
        }
    }

    private static String extractRating(WebElement container) {
        try {
            List<WebElement> ratingElements = container.findElements(By.cssSelector(
                ".rating, [class*='star'], [aria-label*='star']"
            ));
            
            for (WebElement element : ratingElements) {
                String rating = element.getAttribute("aria-label");
                if (rating == null) rating = element.getText();
                if (rating != null && !rating.trim().isEmpty()) {
                    return rating.trim();
                }
            }
        } catch (Exception e) {
            // Continue
        }
        return "N/A";
    }

    private static String extractAvailability(WebElement container) {
        try {
            String allText = container.getText().toLowerCase();
            if (allText.contains("in stock")) return "In Stock";
            if (allText.contains("out of stock")) return "Out of Stock";
            if (allText.contains("available")) return "Available";
            if (allText.contains("discontinued")) return "Discontinued";
        } catch (Exception e) {
            // Continue
        }
        return "Check Availability";
    }

    private static String extractProductUrl(WebElement container) {
        try {
            List<WebElement> links = container.findElements(By.cssSelector("a[href]"));
            for (WebElement link : links) {
                String href = link.getAttribute("href");
                if (href != null && (href.contains("product") || href.contains("model") ||
                    href.contains("theatre") || href.contains("sound"))) {
                    if (!href.startsWith("http")) {
                        href = "https://www.sony.ca" + (href.startsWith("/") ? href : "/" + href);
                    }
                    return href;
                }
            }
        } catch (Exception e) {
            // Continue
        }
        return "N/A";
    }

    private static boolean saveProduct(String productData, FileWriter writer) {
        try {
            String uniqueId = productData.split(",")[0] + "|" + productData.split(",")[1];
            if (!processedProducts.contains(uniqueId)) {
                writer.write(productData + "\n");
                writer.flush();
                processedProducts.add(uniqueId);
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error saving product: " + e.getMessage());
        }
        return false;
    }

    private static String cleanField(String field) {
        if (field == null || field.trim().isEmpty()) return "N/A";
        return field.replaceAll("\"", "\"\"")
                   .replaceAll(",", ";")
                   .replaceAll("\n|\r", " ")
                   .replaceAll("\\s+", " ")
                   .trim();
    }
}