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

public class ComprehensiveSonyMusicScraper {
    private static final String[] SONY_MUSIC_URLS = {
            "https://www.sony.ca/en/home-theatre-sound-bars/gallery",
            "https://www.sony.ca/en/audio-systems",
            "https://www.sony.ca/en/wireless-speakers",
            "https://www.sony.ca/en/home-theatre-sound-bars/home-theatre-systems",
            "https://www.sony.ca/en/boomboxes-radios-portable-cd-players",
            "https://www.sony.ca/en/home-theatre-sound-bars/av-receivers",
            "https://www.sony.ca/en/home-theatre-sound-bars/optional-speakers",
            "https://www.sony.ca/en/home-theatre-sound-bars/home-theatre-speakers",
            "https://www.sony.ca/en/home-theatre-sound-bars/neckband-speakers"
    };

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static Set<String> processedProducts = new HashSet<>();
    private static int totalProductsFound = 0;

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
        // Remove explicit chromedriver path to let Selenium Manager handle it
        // System.setProperty("webdriver.chrome.driver",
        // "D:\\ACC Advanced Computing Concepts LAB\\Selenium assignment 1
        // ACC\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments(
                "--user-agent=Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/140.0.7339.208 Safari/537.36");
        options.addArguments("--disable-web-security");
        options.addArguments("--allow-running-insecure-content");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-plugins");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private static void scrapeAllSonyMusicSystems() {
        try (FileWriter writer = new FileWriter("sony_music_systems_complete.csv")) {
            // Write comprehensive CSV header
            writer.write(
                    "Product Name,Price,Model Number,Category,Key Features,Sound Technology,Rating,Availability,Connectivity,Product URL,Source Page\n");

            System.out.println("=== COMPREHENSIVE SONY MUSIC SYSTEMS DATA EXTRACTION ===");
            System.out.println("Extracting from " + SONY_MUSIC_URLS.length + " Sony product pages...\n");

            for (int i = 0; i < SONY_MUSIC_URLS.length; i++) {
                String url = SONY_MUSIC_URLS[i];
                System.out.println(">>> PAGE " + (i + 1) + "/" + SONY_MUSIC_URLS.length + ": " + getPageName(url));
                System.out.println("URL: " + url);

                int beforeCount = processedProducts.size();
                scrapeProductsFromPage(url, writer);
                int newProducts = processedProducts.size() - beforeCount;

                System.out.println("✓ Extracted " + newProducts + " new products from this page");
                System.out.println("Total unique products so far: " + processedProducts.size() + "\n");

                // Wait between pages to avoid overwhelming the server
                if (i < SONY_MUSIC_URLS.length - 1) {
                    Thread.sleep(3000);
                }
            }

            System.out.println("=== EXTRACTION COMPLETE ===");
            System.out.println("📊 FINAL RESULTS:");
            System.out.println("• Total unique Sony music systems extracted: " + processedProducts.size());
            System.out.println("• Data saved to: sony_music_systems_complete.csv");
            System.out.println("• Categories covered: Soundbars, Home Theatre, Audio Systems, Speakers, and more");

        } catch (IOException e) {
            System.err.println("❌ Error writing to CSV file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Error during comprehensive scraping: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String getPageName(String url) {
        if (url.contains("soundbars/gallery"))
            return "Soundbars Gallery";
        if (url.contains("audio-systems"))
            return "Audio Systems";
        if (url.contains("wireless-speakers"))
            return "Wireless Speakers";
        if (url.contains("home-theatre-systems"))
            return "Home Theatre Systems";
        if (url.contains("boomboxes"))
            return "Boomboxes & Radios";
        if (url.contains("av-receivers"))
            return "A/V Receivers";
        if (url.contains("optional-speakers"))
            return "Optional Speakers";
        if (url.contains("theatre-speakers"))
            return "Home Theatre Speakers";
        if (url.contains("neckband-speakers"))
            return "Neckband Speakers";
        return "Sony Products";
    }

    private static void scrapeProductsFromPage(String url, FileWriter writer) {
        try {
            driver.get(url);
            Thread.sleep(5000);

            // Handle consent and loading
            handleConsentBanners();
            waitForPageLoad();
            loadAllProductsComprehensive();

            // Extract products using multiple strategies
            extractAllProductsFromPage(writer, url);

        } catch (Exception e) {
            System.err.println("❌ Error scraping " + url + ": " + e.getMessage());
        }
    }

    private static void handleConsentBanners() {
        try {
            String[] consentSelectors = {
                    "#onetrust-accept-btn-handler",
                    "button[id*='accept']",
                    "button[class*='accept']",
                    "button[aria-label*='Accept']",
                    ".ot-sdk-show-settings",
                    "[data-testid*='accept']"
            };

            for (String selector : consentSelectors) {
                try {
                    List<WebElement> buttons = driver.findElements(By.cssSelector(selector));
                    for (WebElement button : buttons) {
                        if (button.isDisplayed()) {
                            button.click();
                            System.out.println("✓ Accepted cookies/consent");
                            Thread.sleep(2000);
                            return;
                        }
                    }
                } catch (Exception e) {
                    // Continue to next selector
                }
            }
        } catch (Exception e) {
            // No consent banner found
        }
    }

    private static void waitForPageLoad() {
        try {
            // Wait for various possible product containers
            String[] waitSelectors = {
                    "product-gallery",
                    "[class*='product']",
                    "[class*='gallery']",
                    "[data-product]",
                    ".aem-Grid",
                    "main",
                    "[role='main']"
            };

            boolean loaded = false;
            for (String selector : waitSelectors) {
                try {
                    wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(selector)));
                    System.out.println("✓ Page content loaded");
                    loaded = true;
                    break;
                } catch (Exception e) {
                    // Try next selector
                }
            }

            if (!loaded) {
                System.out.println("⚠ Using fallback wait");
                Thread.sleep(5000);
            }

            Thread.sleep(3000);

        } catch (Exception e) {
            System.out.println("⚠ Page load wait completed with issues");
        }
    }

    private static void loadAllProductsComprehensive() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            System.out.println("🔄 Loading all products comprehensively...");

            // Comprehensive scrolling and loading strategy
            for (int i = 0; i < 10; i++) {
                // Scroll down to trigger lazy loading
                js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
                Thread.sleep(2000);

                // Look for and click various load more buttons
                String[] loadMoreSelectors = {
                        "button:contains('Load More')",
                        "button:contains('Show More')",
                        "button:contains('View All')",
                        "button:contains('See All')",
                        ".load-more",
                        ".show-more",
                        "[class*='load'][class*='more']",
                        "[data-action*='load']",
                        "button[class*='pagination']",
                        ".pagination button",
                        "[aria-label*='Load']",
                        "[aria-label*='More']"
                };

                boolean clickedSomething = false;
                for (String selector : loadMoreSelectors) {
                    try {
                        List<WebElement> buttons = driver.findElements(By.cssSelector(selector));
                        for (WebElement button : buttons) {
                            if (button.isDisplayed() && button.isEnabled()) {
                                js.executeScript("arguments[0].click();", button);
                                System.out.println("✓ Clicked load more button");
                                Thread.sleep(3000);
                                clickedSomething = true;
                                break;
                            }
                        }
                        if (clickedSomething)
                            break;
                    } catch (Exception e) {
                        // Continue with next selector
                    }
                }

                // Check if we've scrolled to the bottom
                Boolean atBottom = (Boolean) js.executeScript(
                        "return (window.innerHeight + window.scrollY) >= document.body.offsetHeight;");
                if (atBottom && !clickedSomething) {
                    System.out.println("✓ Reached bottom of page");
                    break;
                }

                // Scroll back up periodically to ensure all content is loaded
                if (i % 3 == 0) {
                    js.executeScript("window.scrollTo(0, 0);");
                    Thread.sleep(1000);
                }
            }

            // Final comprehensive scroll
            js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
            Thread.sleep(2000);
            js.executeScript("window.scrollTo(0, 0);");
            Thread.sleep(2000);

            System.out.println("✓ Comprehensive loading complete");

        } catch (Exception e) {
            System.out.println("⚠ Error in comprehensive loading: " + e.getMessage());
        }
    }

    private static void extractAllProductsFromPage(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("🔍 Extracting products using multiple detection strategies...");

            int initialCount = processedProducts.size();

            // Strategy 1: Price-based detection (most reliable for e-commerce)
            extractByPriceDetection(writer, sourceUrl);

            // Strategy 2: Product name detection
            extractByProductNames(writer, sourceUrl);

            // Strategy 3: Product link detection
            extractByProductLinks(writer, sourceUrl);

            // Strategy 4: Image-based detection
            extractByProductImages(writer, sourceUrl);

            // Strategy 5: Container-based detection
            extractByProductContainers(writer, sourceUrl);

            int newProducts = processedProducts.size() - initialCount;
            System.out.println("✓ Strategies complete - found " + newProducts + " products on this page");

        } catch (Exception e) {
            System.err.println("❌ Error in extraction: " + e.getMessage());
        }
    }

    private static void extractByPriceDetection(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("  → Strategy 1: Price-based detection");

            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Find all elements that might contain prices
            List<WebElement> priceElements = (List<WebElement>) js.executeScript(
                    "return Array.from(document.querySelectorAll('*'))" +
                            ".filter(el => el.textContent && " +
                            "(el.textContent.includes('$') && el.textContent.match(/\\$[\\d,]+/) || " +
                            "el.className.toLowerCase().includes('price') || " +
                            "el.textContent.includes('CAD')))");

            System.out.println("    Found " + priceElements.size() + " potential price elements");

            Pattern pricePattern = Pattern.compile("\\$[\\d,]+(?:\\.\\d{2})?|CAD\\s*[\\d,]+|Contact for Price");

            for (WebElement priceElement : priceElements) {
                try {
                    String priceText = priceElement.getText().trim();
                    Matcher matcher = pricePattern.matcher(priceText);

                    if (matcher.find() || priceText.toLowerCase().contains("contact")) {
                        WebElement productContainer = findNearestProductContainer(priceElement);
                        if (productContainer != null) {
                            ProductData product = extractComprehensiveProductData(productContainer, matcher.group(0),
                                    sourceUrl);
                            if (product != null && saveProductData(product, writer)) {
                                System.out.println("    ✓ " + product.name);
                            }
                        }
                    }
                } catch (Exception e) {
                    // Continue with next element
                }
            }
        } catch (Exception e) {
            System.out.println("    ❌ Price detection failed: " + e.getMessage());
        }
    }

    private static void extractByProductNames(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("  → Strategy 2: Product name detection");

            // Look for elements that likely contain Sony product names
            String[] nameSelectors = {
                    "h1", "h2", "h3", "h4", "h5", "h6",
                    "[class*='title']", "[class*='name']", "[class*='heading']",
                    "[class*='product']", "a[href*='product']", "a[href*='model']"
            };

            int found = 0;
            for (String selector : nameSelectors) {
                List<WebElement> nameElements = driver.findElements(By.cssSelector(selector));
                for (WebElement nameElement : nameElements) {
                    try {
                        String nameText = nameElement.getText().trim();
                        if (looksLikeSonyProduct(nameText)) {
                            WebElement productContainer = findNearestProductContainer(nameElement);
                            if (productContainer != null) {
                                ProductData product = extractComprehensiveProductData(productContainer, null,
                                        sourceUrl);
                                if (product != null && saveProductData(product, writer)) {
                                    found++;
                                    System.out.println("    ✓ " + product.name);
                                }
                            }
                        }
                    } catch (Exception e) {
                        // Continue with next element
                    }
                }
            }
            System.out.println("    Found " + found + " products by name detection");
        } catch (Exception e) {
            System.out.println("    ❌ Name detection failed: " + e.getMessage());
        }
    }

    private static void extractByProductLinks(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("  → Strategy 3: Product link detection");

            List<WebElement> productLinks = driver.findElements(By.cssSelector(
                    "a[href*='product'], a[href*='model'], a[href*='sound'], " +
                            "a[href*='theatre'], a[href*='audio'], a[href*='speaker'], " +
                            "a[href*='ht-'], a[href*='bravia']"));

            System.out.println("    Found " + productLinks.size() + " product links");

            int found = 0;
            for (WebElement link : productLinks) {
                try {
                    WebElement productContainer = findNearestProductContainer(link);
                    if (productContainer != null) {
                        ProductData product = extractComprehensiveProductData(productContainer, null, sourceUrl);
                        if (product != null && saveProductData(product, writer)) {
                            found++;
                            System.out.println("    ✓ " + product.name);
                        }
                    }
                } catch (Exception e) {
                    // Continue with next link
                }
            }
            System.out.println("    Found " + found + " products by link detection");
        } catch (Exception e) {
            System.out.println("    ❌ Link detection failed: " + e.getMessage());
        }
    }

    private static void extractByProductImages(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("  → Strategy 4: Product image detection");

            List<WebElement> productImages = driver.findElements(By.cssSelector(
                    "img[src*='product'], img[src*='model'], img[alt*='Sony'], " +
                            "img[src*='sound'], img[src*='theatre'], img[src*='audio'], " +
                            "img[src*='ht-'], img[src*='bravia']"));

            System.out.println("    Found " + productImages.size() + " product images");

            int found = 0;
            for (WebElement image : productImages) {
                try {
                    WebElement productContainer = findNearestProductContainer(image);
                    if (productContainer != null && hasProductCharacteristics(productContainer)) {
                        ProductData product = extractComprehensiveProductData(productContainer, null, sourceUrl);
                        if (product != null && saveProductData(product, writer)) {
                            found++;
                            System.out.println("    ✓ " + product.name);
                        }
                    }
                } catch (Exception e) {
                    // Continue with next image
                }
            }
            System.out.println("    Found " + found + " products by image detection");
        } catch (Exception e) {
            System.out.println("    ❌ Image detection failed: " + e.getMessage());
        }
    }

    private static void extractByProductContainers(FileWriter writer, String sourceUrl) {
        try {
            System.out.println("  → Strategy 5: Container-based detection");

            String[] containerSelectors = {
                    "[class*='product']", "[class*='item']", "[class*='card']",
                    "[class*='tile']", "[data-product]", "article",
                    ".gallery-item", "[class*='gallery'] > div",
                    "[class*='grid'] > div"
            };

            int found = 0;
            for (String selector : containerSelectors) {
                List<WebElement> containers = driver.findElements(By.cssSelector(selector));
                for (WebElement container : containers) {
                    try {
                        if (hasProductCharacteristics(container)) {
                            ProductData product = extractComprehensiveProductData(container, null, sourceUrl);
                            if (product != null && saveProductData(product, writer)) {
                                found++;
                                System.out.println("    ✓ " + product.name);
                            }
                        }
                    } catch (Exception e) {
                        // Continue with next container
                    }
                }
            }
            System.out.println("    Found " + found + " products by container detection");
        } catch (Exception e) {
            System.out.println("    ❌ Container detection failed: " + e.getMessage());
        }
    }

    private static boolean looksLikeSonyProduct(String text) {
        if (text == null || text.trim().length() < 3)
            return false;

        text = text.toLowerCase();
        String[] productIndicators = {
                "bravia", "ht-", "soundbar", "theatre", "audio", "speaker",
                "stereo", "system", "receiver", "subwoofer", "surround",
                "dolby", "atmos", "wireless", "bluetooth", "sony"
        };

        for (String indicator : productIndicators) {
            if (text.contains(indicator))
                return true;
        }

        // Check for model number patterns
        return text.matches(".*[a-z]{2,3}[-_][a-z0-9]+.*");
    }

    private static WebElement findNearestProductContainer(WebElement element) {
        WebElement current = element;
        for (int i = 0; i < 15; i++) {
            try {
                if (hasProductCharacteristics(current)) {
                    return current;
                }
                current = current.findElement(By.xpath(".."));
            } catch (Exception e) {
                break;
            }
        }
        return element;
    }

    private static boolean hasProductCharacteristics(WebElement element) {
        try {
            // Check for typical product container characteristics
            boolean hasImage = !element.findElements(By.cssSelector("img")).isEmpty();
            boolean hasText = element.getText().trim().length() > 20;
            boolean hasLink = !element.findElements(By.cssSelector("a")).isEmpty();

            String className = element.getAttribute("class");
            if (className != null) {
                className = className.toLowerCase();
                if (className.contains("product") || className.contains("item") ||
                        className.contains("card") || className.contains("tile")) {
                    return true;
                }
            }

            return hasImage && hasText && hasLink;

        } catch (Exception e) {
            return false;
        }
    }

    // Product data class to hold extracted information
    private static class ProductData {
        String name, price, model, category, features, soundTech, rating, availability, connectivity, productUrl;

        String getUniqueId() {
            return (name + "|" + price + "|" + model).toLowerCase();
        }

        String toCsvRow() {
            return String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                    cleanCsvField(name), cleanCsvField(price), cleanCsvField(model),
                    cleanCsvField(category), cleanCsvField(features), cleanCsvField(soundTech),
                    cleanCsvField(rating), cleanCsvField(availability), cleanCsvField(connectivity),
                    cleanCsvField(productUrl), cleanCsvField(category + " Page"));
        }
    }

    private static ProductData extractComprehensiveProductData(WebElement container, String knownPrice,
            String sourceUrl) {
        try {
            ProductData product = new ProductData();

            // Extract product name
            product.name = extractProductName(container);

            // Extract price
            product.price = knownPrice != null ? knownPrice : extractPrice(container);

            // Extract model number
            product.model = extractModel(container);

            // Determine category
            product.category = determineCategory(sourceUrl, product.name);

            // Extract features
            product.features = extractFeatures(container);

            // Extract sound technology
            product.soundTech = extractSoundTechnology(container);

            // Extract rating
            product.rating = extractRating(container);

            // Extract availability
            product.availability = extractAvailability(container);

            // Extract connectivity
            product.connectivity = extractConnectivity(container);

            // Extract product URL
            product.productUrl = extractProductUrl(container);

            // Validate extracted data
            if (product.name.equals("Unknown Product") && product.price.equals("Price not available")) {
                return null;
            }

            return product;

        } catch (Exception e) {
            return null;
        }
    }

    private static String extractProductName(WebElement container) {
        String[] nameSelectors = {
                "h1", "h2", "h3", "h4", ".title", ".name", "[class*='title']",
                "[class*='name']", "[class*='heading']", ".product-name",
                "a[href*='product']", "a[href*='model']"
        };

        for (String selector : nameSelectors) {
            try {
                List<WebElement> elements = container.findElements(By.cssSelector(selector));
                for (WebElement element : elements) {
                    String text = element.getText().trim();
                    if (!text.isEmpty() && text.length() > 3 && text.length() < 200 &&
                            !isCommonButtonText(text)) {
                        return text;
                    }
                }
            } catch (Exception e) {
                // Continue
            }
        }
        return "Unknown Product";
    }

    private static boolean isCommonButtonText(String text) {
        text = text.toLowerCase();
        String[] buttonTexts = {
                "learn more", "where to buy", "compare", "add to", "view", "see",
                "buy now", "shop", "details", "specs", "support"
        };

        for (String buttonText : buttonTexts) {
            if (text.equals(buttonText) || text.contains(buttonText)) {
                return true;
            }
        }
        return false;
    }

    private static String extractPrice(WebElement container) {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            List<WebElement> priceElements = (List<WebElement>) js.executeScript(
                    "var container = arguments[0];" +
                            "var allElements = container.querySelectorAll('*');" +
                            "return Array.from(allElements).filter(el => " +
                            "el.textContent && (el.textContent.includes('$') || " +
                            "el.className.toLowerCase().includes('price')));",
                    container);

            Pattern pricePattern = Pattern.compile("\\$[\\d,]+(?:\\.\\d{2})?");

            for (WebElement element : priceElements) {
                String text = element.getText().trim();
                if (text.toLowerCase().contains("contact")) {
                    return "Contact for Price";
                }
                Matcher matcher = pricePattern.matcher(text);
                if (matcher.find()) {
                    return matcher.group();
                }
            }
        } catch (Exception e) {
            // Fallback
        }

        return "Price not available";
    }

    private static String extractModel(WebElement container) {
        String[] modelSelectors = {
                "[class*='model']", "[data-model]", ".product-code", ".sku",
                "[class*='code']", "[class*='number']"
        };

        for (String selector : modelSelectors) {
            try {
                WebElement element = container.findElement(By.cssSelector(selector));
                String text = element.getText().trim();
                if (!text.isEmpty() && text.length() < 50) {
                    return text;
                }
            } catch (Exception e) {
                // Continue
            }
        }

        // Try to extract model from product name or text
        String allText = container.getText();
        Pattern modelPattern = Pattern.compile("(HT-[A-Z0-9]+|[A-Z]{2,3}-[A-Z0-9]+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = modelPattern.matcher(allText);
        if (matcher.find()) {
            return matcher.group(1);
        }

        return "N/A";
    }

    private static String determineCategory(String sourceUrl, String productName) {
        if (sourceUrl.contains("soundbar") || productName.toLowerCase().contains("soundbar"))
            return "Soundbar";
        if (sourceUrl.contains("speaker") || productName.toLowerCase().contains("speaker"))
            return "Speaker";
        if (sourceUrl.contains("theatre") || productName.toLowerCase().contains("theatre"))
            return "Home Theatre";
        if (sourceUrl.contains("audio-systems") || productName.toLowerCase().contains("audio"))
            return "Audio System";
        if (sourceUrl.contains("boombox") || productName.toLowerCase().contains("boombox"))
            return "Boombox";
        if (sourceUrl.contains("radio") || productName.toLowerCase().contains("radio"))
            return "Radio";
        if (sourceUrl.contains("receiver") || productName.toLowerCase().contains("receiver"))
            return "A/V Receiver";
        if (productName.toLowerCase().contains("bravia"))
            return "Bravia Theatre";

        return "Music System";
    }

    private static String extractFeatures(WebElement container) {
        String[] featureSelectors = {
                ".features", ".specs", ".description", ".highlights",
                "ul li", ".feature-list", "[class*='feature']"
        };

        StringBuilder features = new StringBuilder();
        for (String selector : featureSelectors) {
            try {
                List<WebElement> elements = container.findElements(By.cssSelector(selector));
                for (WebElement element : elements) {
                    String text = element.getText().trim();
                    if (!text.isEmpty() && text.length() < 100 && !isCommonButtonText(text)) {
                        if (features.length() > 0)
                            features.append("; ");
                        features.append(text);
                        if (features.length() > 300)
                            break;
                    }
                }
                if (features.length() > 100)
                    break;
            } catch (Exception e) {
                // Continue
            }
        }

        return features.length() > 0 ? features.toString() : "N/A";
    }

    private static String extractSoundTechnology(WebElement container) {
        String allText = container.getText().toLowerCase();
        StringBuilder soundTech = new StringBuilder();

        String[] technologies = {
                "dolby atmos", "dts:x", "360 spatial sound mapping", "s-force pro",
                "vertical surround engine", "ldac", "high-resolution audio",
                "360 reality audio", "wireless surround", "bluetooth"
        };

        for (String tech : technologies) {
            if (allText.contains(tech.toLowerCase())) {
                if (soundTech.length() > 0)
                    soundTech.append(", ");
                soundTech.append(tech);
            }
        }

        return soundTech.length() > 0 ? soundTech.toString() : "N/A";
    }

    private static String extractRating(WebElement container) {
        String[] ratingSelectors = {
                ".rating", "[class*='star']", "[class*='rating']",
                "[aria-label*='star']", "[data-rating]"
        };

        for (String selector : ratingSelectors) {
            try {
                WebElement element = container.findElement(By.cssSelector(selector));
                String rating = element.getAttribute("aria-label");
                if (rating == null)
                    rating = element.getAttribute("data-rating");
                if (rating == null)
                    rating = element.getText();

                if (rating != null && !rating.trim().isEmpty()) {
                    return rating.trim();
                }
            } catch (Exception e) {
                // Continue
            }
        }

        return "N/A";
    }

    private static String extractAvailability(WebElement container) {
        String allText = container.getText().toLowerCase();

        if (allText.contains("in stock"))
            return "In Stock";
        if (allText.contains("out of stock"))
            return "Out of Stock";
        if (allText.contains("available"))
            return "Available";
        if (allText.contains("discontinued"))
            return "Discontinued";
        if (allText.contains("coming soon"))
            return "Coming Soon";

        return "Check Availability";
    }

    private static String extractConnectivity(WebElement container) {
        String allText = container.getText().toLowerCase();
        StringBuilder connectivity = new StringBuilder();

        String[] connectOptions = {
                "wi-fi", "bluetooth", "hdmi", "usb", "aux", "optical",
                "ethernet", "wireless", "chromecast", "airplay"
        };

        for (String conn : connectOptions) {
            if (allText.contains(conn)) {
                if (connectivity.length() > 0)
                    connectivity.append(", ");
                connectivity.append(conn.toUpperCase());
            }
        }

        return connectivity.length() > 0 ? connectivity.toString() : "N/A";
    }

    private static String extractProductUrl(WebElement container) {
        try {
            List<WebElement> links = container.findElements(By.cssSelector("a[href]"));
            for (WebElement link : links) {
                String href = link.getAttribute("href");
                if (href != null && (href.contains("product") || href.contains("model") ||
                        href.contains("theatre") || href.contains("sound") || href.contains("audio"))) {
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

    private static boolean saveProductData(ProductData product, FileWriter writer) {
        try {
            String uniqueId = product.getUniqueId();
            if (!processedProducts.contains(uniqueId)) {
                writer.write(product.toCsvRow() + "\n");
                writer.flush();
                processedProducts.add(uniqueId);
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error saving product: " + e.getMessage());
        }
        return false;
    }

    private static String cleanCsvField(String field) {
        if (field == null || field.trim().isEmpty())
            return "N/A";
        return field.replaceAll("\"", "\"\"")
                .replaceAll(",", ";")
                .replaceAll("\n|\r", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}