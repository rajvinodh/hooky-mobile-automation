package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class Connect extends BaseScreen {

    @Element(
            android = @Find(accessibilityId = "Back"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy backButton;

    @Element(
            android = @Find(xpath = "//android.widget.EditText[2]"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy pairingCodeField;

    @Element(
            android = @Find(accessibilityId = "Scan the QR code from your computer"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy scanQRButton;

    @Element(
            android = @Find(accessibilityId = "Connect"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public ElementProxy connectButton;

    public void enterPairingCode(String pairingCode) {
        pairingCodeField.sendKeys(pairingCode);
    }

    public void clearAndEnterPairingCode(String pairingCode) {
        pairingCodeField.clear();
        pairingCodeField.sendKeys(pairingCode);
    }

    public HomeScreen openHomeScreenFromBackButton() {
        backButton.click();
        return new HomeScreen();
    }

    public ScanQRScreen openScanQRScreen() {
        scanQRButton.click();
        return new ScanQRScreen();
    }

    public HomeScreen openHomeScreenFromConnectButton() {
        connectButton.click();
        return new HomeScreen();
    }
}
