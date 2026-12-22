package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class ScanQR extends BaseScreen {

    @Element(
            android = @Find(accessibilityId = "SCAN THE QR ON YOUR COMPUTER"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy scanTheQrOnYourComputerText;

    @Element(
            android = @Find(accessibilityId = "Close"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public ElementProxy closeButton;

    @Element(
            android = @Find(accessibilityId = "Scrim"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy scrimPartButton;

    public ConnectScreen close() {
        closeButton.click();
        return new ConnectScreen();
    }

    public ConnectScreen openConnectScreen() {
        scrimPartButton.click();
        return new ConnectScreen();
    }
}
