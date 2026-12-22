# Worked example

The screen and names are made up to show the format. Never copy them into the project. The screen has
a `sampleHeader` container with a `title`, a `settingsButton`, an `emptyState`, and a `sampleRows` list
whose rows have a `name`.

```java
package validators.samplelist;

import assertion.UISoftAssert;
import constants.SampleListConstants;
import org.openqa.selenium.NoSuchElementException;
import pageobjects.proxy.LazyProxy;
import schemas.SampleListScreen;
import schemas.SampleRow;

public class SampleListVerifier {

    public SampleListVerifier() {
    }

    public void verifyDefaultState(SampleListScreen sampleListScreen) {
        UISoftAssert.getInstance().assertElementText(sampleListScreen.sampleHeader.title,
                SampleListConstants.TITLE_TEXT, "Title should match");
        UISoftAssert.getInstance().assertElementIsDisplayed(sampleListScreen.sampleRows,
                "At least one Sample Row should be displayed");
        UISoftAssert.getInstance().assertElementIsNotDisplayed(sampleListScreen.emptyState,
                "Empty State should not be displayed");
    }

    public void verifySettingsButtonDisabled(SampleListScreen sampleListScreen) {
        UISoftAssert.getInstance().assertElementIsDisplayed(sampleListScreen.settingsButton,
                "Settings Button should be displayed");
        UISoftAssert.getInstance().assertElementIsNotEnabled(sampleListScreen.settingsButton,
                "Settings Button should be disabled");
    }

    public void verifyEachRow(SampleListScreen sampleListScreen) {
        int count = rowCount(sampleListScreen.sampleRows);
        if (count == 0) {
            UISoftAssert.getInstance().fail("No Sample Rows found, so their fields could not be verified");
            return;
        }
        for (int i = 0; i < count; i++) {
            SampleRow row = sampleListScreen.sampleRows.getItem(i);
            UISoftAssert.getInstance().assertElementIsDisplayed(row.name,
                    String.format("Name should be displayed in row %d", i + 1));
        }
    }

    public void verifyRowPresent(SampleListScreen sampleListScreen, String expectedName) {
        try {
            sampleListScreen.sampleRows.findItem(row -> row.name.getText().equals(expectedName));
        } catch (NoSuchElementException e) {
            UISoftAssert.getInstance().fail(String.format("No Sample Row named '%s' was found", expectedName));
        }
    }

    private static int rowCount(LazyProxy<?> list) {
        return list.getParent().findElements(list.getLocator()).size();
    }
}
```

Used from a test:

```java
SampleListVerifier sampleListVerifier = new SampleListVerifier();
SampleListScreen sampleListScreen = new SampleListScreen().waitForSync();
sampleListVerifier.verifyDefaultState(sampleListScreen);
```
