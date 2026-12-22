package base;

import flows.LoginFlow;
import org.testng.annotations.BeforeMethod;

public class HookyBaseTest extends BaseTest {

    // Runs after BaseTest.createDriverAndLaunchApp(), because TestNG runs parent @BeforeMethods first.
    @BeforeMethod(alwaysRun = true)
    public void loginIfNeeded() {
        new LoginFlow().loginIfNeeded();
    }
}
