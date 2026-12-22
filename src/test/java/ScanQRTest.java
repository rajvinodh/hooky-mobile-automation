import base.HookyBaseTest;
import flows.ScanQRFlow;
import io.qameta.allure.Description;
import org.testng.annotations.Test;
import schemas.ConnectScreen;
import schemas.HomeScreen;
import schemas.ScanQRScreen;
import validators.connect.ConnectVerifier;
import validators.scanqr.ScanQRVerifier;

public class ScanQRTest extends HookyBaseTest {

    @Description("Verify closing Scan QR with the Close button or the scrim returns to the Connect page")
    @Test(timeOut = 600000)
    public void closingScanQRReturnsToConnectPage() {
        ScanQRVerifier scanQRVerifier = new ScanQRVerifier();
        ConnectVerifier connectVerifier = new ConnectVerifier();

        // Close with the Close button
        ScanQRScreen scanQRScreen = new HomeScreen().waitForSync()
                .openConnectScreen()
                .waitForSync()
                .openScanQRScreen()
                .waitForSync();
        ConnectScreen connectScreen = scanQRScreen.close();
        new ScanQRFlow(scanQRScreen).waitForCloseButtonToDisappear();
        connectScreen.waitForSync();

        scanQRVerifier.verifyScanQRIsClosed(scanQRScreen);
        connectVerifier.verifyConnectPageIsLoaded(connectScreen);

        // Close by tapping the scrim
        scanQRScreen = connectScreen.openScanQRScreen()
                .waitForSync();
        connectScreen = scanQRScreen.openConnectScreen();
        new ScanQRFlow(scanQRScreen).waitForCloseButtonToDisappear();
        connectScreen.waitForSync();

        scanQRVerifier.verifyScanQRIsClosed(scanQRScreen);
        connectVerifier.verifyConnectPageIsLoaded(connectScreen);
    }
}
