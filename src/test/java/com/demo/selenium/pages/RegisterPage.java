package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By registerForm = By.id("register-form");
    private final By usernameInput = By.id("username");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By registerButton = By.id("btn-register");
    private final By loginLink = By.id("link-login");
    private final By errorMsg = By.id("error-msg");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(8));
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(registerForm));
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(usernameInput, username);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmPasswordInput, confirmPassword);
        wait.until(ExpectedConditions.elementToBeClickable(registerButton)).click();
    }

    private void type(By locator, String text) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(text);
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }

    public String getUsernameValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).getAttribute("value");
    }

    public String getEmailValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput)).getAttribute("value");
    }

    public boolean isAtRegisterPage() {
        return !driver.findElements(registerForm).isEmpty();
    }

    public LoginPage clickBackToLogin() {
        wait.until(ExpectedConditions.elementToBeClickable(loginLink)).click();
        return new LoginPage(driver);
    }
}
