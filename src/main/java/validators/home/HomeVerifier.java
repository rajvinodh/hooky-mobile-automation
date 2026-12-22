package validators.home;

import assertion.UISoftAssert;
import schemas.HomeScreen;

public class HomeVerifier {

    public void verifyHomePageIsLoaded(HomeScreen homeScreen) {
        UISoftAssert.getInstance()
                .assertElementIsDisplayed(homeScreen.workspacesTitle, "Workspaces Title should be displayed");
    }
}
