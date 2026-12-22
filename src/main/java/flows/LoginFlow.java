package flows;

import base.WaitFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import schemas.HomeScreen;
import schemas.LoginScreen;

public class LoginFlow {

    private static final String EMAIL_PROPERTY = "hooky.email";
    private static final String PASSWORD_PROPERTY = "hooky.password";

    /** Logs in only when the app opens on the login screen, and returns the home screen either way. */
    public HomeScreen loginIfNeeded() {
        LoginScreen loginScreen = new LoginScreen();
        HomeScreen homeScreen = new HomeScreen();
        waitForLoginOrHomeToLoad(loginScreen, homeScreen);
        if (homeScreen.newConnectionButton.isDisplayed()) {
            return homeScreen;
        }
        return login(requiredProperty(EMAIL_PROPERTY), requiredProperty(PASSWORD_PROPERTY));
    }

    public HomeScreen login(String email, String password) {
        // The newest screen is the one the framework refreshes after each action, so create it here.
        LoginScreen loginScreen = new LoginScreen();
        loginScreen.clearAndEnterEmail(email);
        loginScreen.clearAndEnterPassword(password);
        return loginScreen.openHomeScreen().waitForSync();
    }

    private void waitForLoginOrHomeToLoad(LoginScreen loginScreen, HomeScreen homeScreen) {
        WaitFactory.getInstance()
                .until(ExpectedConditions.or(
                        ExpectedConditions.visibilityOfElementLocated(loginScreen.signInButton.getLocator()),
                        ExpectedConditions.visibilityOfElementLocated(homeScreen.newConnectionButton.getLocator())
                ));
    }

    private static String requiredProperty(String name) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    String.format("The app is logged out and -D%s is not set, so login could not be done", name));
        }
        return value;
    }
}
