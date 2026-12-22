package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class Home extends BaseScreen {

    @Element(
            android = @Find(accessibilityId = "Workspaces"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy workspacesTitle;

    @Element(
            android = @Find(accessibilityId = "Settings"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy settingsButton;

    @Element(
            android = @Find(accessibilityId = "NO SAVED PROJECTS"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy noSavedProjectsMessage;

    @Element(
            android = @Find(accessibilityId = "New Connection"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public ElementProxy newConnectionButton;

    public SettingsScreen openSettingsScreen() {
        settingsButton.click();
        return new SettingsScreen();
    }

    public ConnectScreen openConnectScreen() {
        newConnectionButton.click();
        return new ConnectScreen();
    }
}
