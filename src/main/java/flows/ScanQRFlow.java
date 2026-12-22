package flows;

import base.WaitFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import schemas.ScanQRScreen;

public class ScanQRFlow {

    private final ScanQRScreen scanQRScreen;

    public ScanQRFlow(ScanQRScreen scanQRScreen) {
        this.scanQRScreen = scanQRScreen;
    }

    public ScanQRScreen waitForCloseButtonToDisappear() {
        WaitFactory.getInstance()
                .until(ExpectedConditions.invisibilityOfElementLocated(scanQRScreen.closeButton.getLocator()));
        return scanQRScreen;
    }
}
