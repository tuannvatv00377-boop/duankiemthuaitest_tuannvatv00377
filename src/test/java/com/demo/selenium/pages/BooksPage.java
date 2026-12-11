package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class BooksPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    private final By bookIdHidden = By.id("book-id");
    private final By codeInput = By.id("code");
    private final By titleInput = By.id("title");
    private final By priceInput = By.id("price");
    private final By copiesInput = By.id("copies");
    private final By categoryInput = By.id("category");
    private final By saveButton = By.id("btn-save");
    private final By resetButton = By.id("btn-reset");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By bookTable = By.id("book-table");
    private final By bookRows = By.cssSelector("#book-table tbody tr[data-book-code]");

    public BooksPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
    }

    public boolean isAtBooksPage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(bookTable));
        return driver.getCurrentUrl().contains("/books");
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText().trim();
    }

    public LoginPage clickLogout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
        return new LoginPage(driver);
    }

    public void fillAndSaveBook(String code, String title, String price, String copies, String category) {
        type(codeInput, code);
        type(titleInput, title);
        type(priceInput, price);
        type(copiesInput, copies);
        type(categoryInput, category);
        wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
    }

    public void clickResetForm() {
        wait.until(ExpectedConditions.elementToBeClickable(resetButton)).click();
    }

    public void search(String keyword) {
        type(searchInput, keyword);
        wait.until(ExpectedConditions.elementToBeClickable(searchButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(bookTable));
    }

    public boolean isBookPresentByCode(String code) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(bookTable));
        return !driver.findElements(rowSelectorByCode(code)).isEmpty();
    }

    public int getDisplayedBookCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(bookTable));
        List<WebElement> rows = driver.findElements(bookRows);
        return rows.size();
    }

    public String getBookIdByCode(String code) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(rowSelectorByCode(code)));
        return row.findElement(By.cssSelector("td:nth-child(1)")).getText().trim();
    }

    public String getBookTitleByCode(String code) {
        WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(rowSelectorByCode(code)));
        return row.findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
    }

    public void clickEditBookByCode(String code) {
        String id = getBookIdByCode(code);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("btn-edit-" + id))).click();
    }

    public void clickDeleteBookByCode(String code) {
        String id = getBookIdByCode(code);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("btn-delete-" + id))).click();
    }

    public String getHiddenBookIdValue() {
        return driver.findElement(bookIdHidden).getAttribute("value");
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successMsg).isEmpty();
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(errorMsg).isEmpty();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText().trim();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }

    private By rowSelectorByCode(String code) {
        return By.cssSelector("#book-table tbody tr[data-book-code='" + code.toUpperCase() + "']");
    }

    private void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }
}
