package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class ForgotPassword extends BaseScreen {

    @Element(
            android = @Find(accessibilityId = "Back"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy backButton;

    @Element(
            android = @Find(accessibilityId = "Send code"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy sendCodeButton;

    @Element(
            android = @Find(className = "android.widget.EditText"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy emailField;

    public void enterEmail(String email) {
        emailField.sendKeys(email);
    }

    public void clearAndEnterEmail(String email) {
        emailField.clear();
        emailField.sendKeys(email);
    }

    public LoginScreen openLoginScreen() {
        backButton.click();
        return new LoginScreen();
    }
}
