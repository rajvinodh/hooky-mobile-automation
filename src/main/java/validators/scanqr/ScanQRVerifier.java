package validators.scanqr;

import assertion.UISoftAssert;
import schemas.ScanQRScreen;

public class ScanQRVerifier {

    public void verifyScanQRIsClosed(ScanQRScreen scanQRScreen) {
        UISoftAssert.getInstance()
                .assertElementIsNotDisplayed(scanQRScreen.closeButton, "Scan QR Close Button should not be displayed");
    }
}
