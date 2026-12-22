package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class Login extends BaseScreen {

    @Element(
            android = @Find(xpath = "//android.widget.EditText[1]"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy emailField;

    @Element(
            android = @Find(xpath = "//android.widget.EditText[2]"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy passwordField;

    @Element(
            android = @Find(accessibilityId = "Sign in"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public ElementProxy signInButton;

    @Element(
            android = @Find(accessibilityId = "Forgot password?"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy forgotPasswordButton;

    public void enterEmail(String email) {
        emailField.sendKeys(email);
    }

    public void clearAndEnterEmail(String email) {
        emailField.click();
        emailField.clear();
        emailField.sendKeys(email);
    }

    public void enterPassword(String password) {
        passwordField.sendKeys(password);
    }

    public void clearAndEnterPassword(String password) {
        passwordField.click();
        passwordField.clear();
        passwordField.sendKeys(password);
    }

    public HomeScreen openHomeScreen() {
        signInButton.click();
        return new HomeScreen();
    }

    public ForgotPasswordScreen openForgotPasswordScreen() {
        forgotPasswordButton.click();
        return new ForgotPasswordScreen();
    }
}
