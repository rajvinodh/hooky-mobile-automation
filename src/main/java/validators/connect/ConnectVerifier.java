package validators.connect;

import assertion.UISoftAssert;
import schemas.ConnectScreen;

public class ConnectVerifier {

    public void verifyConnectPageIsLoaded(ConnectScreen connectScreen) {
        UISoftAssert.getInstance()
                .assertElementIsDisplayed(connectScreen.scanQRButton, "Scan QR Button should be displayed");
    }
}
