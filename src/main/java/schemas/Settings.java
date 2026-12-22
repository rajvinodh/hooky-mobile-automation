package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class Settings extends BaseScreen {

    @Element(
            android = @Find(accessibilityId = "Settings"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy settingsTitle;

    @Element(
            android = @Find(accessibilityId = "Back"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy backButton;

    @Element(
            android = @Find(accessibilityId = "Sign Out"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public ElementProxy signOutButton;

    public HomeScreen openHomeScreen() {
        backButton.click();
        return new HomeScreen();
    }

    public LoginScreen openLoginScreen() {
        signOutButton.click();
        return new LoginScreen();
    }
}
