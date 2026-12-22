import base.HookyBaseTest;
import io.qameta.allure.Description;
import org.testng.annotations.Test;
import schemas.HomeScreen;
import schemas.LoginScreen;
import schemas.SettingsScreen;
import validators.home.HomeVerifier;
import validators.login.LoginVerifier;

public class LoginTest extends HookyBaseTest {

    @Description("Verify the Home page is loaded for a logged-in user")
    @Test(timeOut = 600000)
    public void homePageIsLoaded() {
        HomeVerifier homeVerifier = new HomeVerifier();

        HomeScreen homeScreen = new HomeScreen().waitForSync();

        homeVerifier.verifyHomePageIsLoaded(homeScreen);
    }

    // Runs last in this class, because it leaves the app logged out.
    @Description("Verify the user returns to the Login page after signing out")
    @Test(priority = 100, timeOut = 600000)
    public void logoutShowsLoginPage() {
        LoginVerifier loginVerifier = new LoginVerifier();

        SettingsScreen settingsScreen = new HomeScreen().waitForSync()
                .openSettingsScreen()
                .waitForSync();
        LoginScreen loginScreen = settingsScreen.openLoginScreen()
                .waitForSync();

        loginVerifier.verifyLoginPageIsLoaded(loginScreen);
    }
}
