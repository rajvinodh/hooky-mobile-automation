package validators.login;

import assertion.UISoftAssert;
import schemas.LoginScreen;

public class LoginVerifier {

    public void verifyLoginPageIsLoaded(LoginScreen loginScreen) {
        UISoftAssert.getInstance()
                .assertElementIsDisplayed(loginScreen.signInButton, "Sign In Button should be displayed");
        UISoftAssert.getInstance()
                .assertElementIsDisplayed(loginScreen.emailField, "Email Field should be displayed");
    }
}
