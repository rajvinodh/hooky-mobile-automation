# Worked example

The page, locators and names here are made up to show the format. Never copy them into the project.

## Response from `get_page_elements`

Fields that do not affect the output (`id`, `elementDesc`, `textValue`, `pageChunkId`, `summary`)
are left out. `elementClass` is shown only on the text input.

```json
{
  "found": true,
  "pageName": "Sample List Page",
  "staticElements": [
    {"elementName": "Settings Button", "strategy": "accessibility_id", "locator": "Settings",
     "isPattern": false, "navigatesToPage": "Sample Settings", "alwaysOnScreen": true,
     "syncElement": false, "swipeDirection": "NONE"},
    {"elementName": "Search Field", "elementClass": "android.widget.EditText",
     "strategy": "id", "locator": "sample_search",
     "isPattern": false, "navigatesToPage": null, "alwaysOnScreen": true,
     "syncElement": false, "swipeDirection": "NONE"},
    {"elementName": "Empty State", "strategy": "text", "locator": "Nothing here",
     "isPattern": false, "navigatesToPage": null, "alwaysOnScreen": false,
     "syncElement": true, "swipeDirection": "NONE"},
    {"elementName": "Footer Link", "strategy": "id", "locator": "sample_footer",
     "isPattern": false, "navigatesToPage": null, "alwaysOnScreen": true,
     "syncElement": false, "swipeDirection": "UP"}
  ],
  "chunks": [
    {"chunkName": "Sample Header", "chunkType": "static",
     "containerStrategy": "id", "containerLocator": "sample_header",
     "navigatesToPage": null, "alwaysOnScreen": true, "syncElement": false, "swipeDirection": "NONE",
     "innerElements": [
       {"elementName": "Title", "strategy": "id", "locator": "sample_header_title",
        "isPattern": false, "navigatesToPage": null, "alwaysOnScreen": true,
        "syncElement": false, "swipeDirection": "NONE"}],
     "innerChunks": []},
    {"chunkName": "Sample Row Item", "chunkType": "dynamic",
     "containerStrategy": "android_uiautomator",
     "containerLocator": "new UiSelector().resourceIdMatches(\"sample_row_\\d+\")",
     "navigatesToPage": "Sample Details", "alwaysOnScreen": true, "syncElement": true,
     "swipeDirection": "NONE",
     "innerElements": [
       {"elementName": "Name", "strategy": "id", "locator": "sample_row_name",
        "isPattern": false, "navigatesToPage": null, "alwaysOnScreen": true,
        "syncElement": false, "swipeDirection": "NONE"}],
     "innerChunks": []}
  ]
}
```

## Answers from the user

- "Sample Header": single container
- "Sample Row Item": repeated item
- Wait strategy for "Sample Row Item" and "Empty State": OR

## `SampleList.java`

`emptyState` is declared directly after `sampleRows`, so the generated wait is
"a row is present OR the empty state is visible".

```java
package schemas;

import pageobjects.ScrollDirection;
import pageobjects.annotation.Container;
import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Lazy;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;
import pageobjects.proxy.LazyProxy;

@Screen
public class SampleList extends BaseScreen {

    @Container(
            android = @Find(resourceId = "sample_header"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public SampleHeader sampleHeader;

    @Element(
            android = @Find(accessibilityId = "Settings"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy settingsButton;

    @Element(
            android = @Find(resourceId = "sample_search"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy searchField;

    @Lazy(
            android = @Find(uiAutomator = "new UiSelector().resourceIdMatches(\"sample_row_\\d+\")"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public LazyProxy<SampleRow> sampleRows;

    @Element(
            android = @Find(uiAutomator = "new UiSelector().text(\"Nothing here\")"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true,
            alwaysOnScreen = false
    )
    public ElementProxy emptyState;

    @Element(
            android = @Find(resourceId = "sample_footer"),
            ios = @Find(accessibilityId = "Not implemented"),
            scrollDirection = ScrollDirection.UP
    )
    public ElementProxy footerLink;

    public void enterSearch(String search) {
        searchField.sendKeys(search);
    }

    public void clearAndEnterSearch(String search) {
        searchField.clear();
        searchField.sendKeys(search);
    }

    public SampleSettingsScreen openSampleSettingsScreen() {
        settingsButton.click();
        return new SampleSettingsScreen();
    }
}
```

## `SampleHeader.java` (single container)

```java
package schemas;

import pageobjects.annotation.Component;
import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.proxy.ContainerProxy;
import pageobjects.proxy.ElementProxy;

@Component
public class SampleHeader extends ContainerProxy {

    @Element(
            android = @Find(resourceId = "sample_header_title"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy title;
}
```

## `SampleRow.java` (repeated item)

```java
package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Item;
import pageobjects.base.BaseItem;
import pageobjects.context.ScreenContext;
import pageobjects.proxy.ElementProxy;

@Item
public class SampleRow extends BaseItem {

    @Element(
            android = @Find(resourceId = "sample_row_name"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy name;

    public SampleDetailsScreen openSampleDetailsScreen() {
        getBoundElement().click();
        ScreenContext.invalidateCurrent();
        return new SampleDetailsScreen();
    }
}
```

## A popup

From a page named "Delete Popup" with a synced title, a "Yes" button that navigates to "Sample List
Page", and a "No" button.

```java
package schemas;

import pageobjects.annotation.Element;
import pageobjects.annotation.Find;
import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;
import pageobjects.proxy.ElementProxy;

@Screen
public class DeletePopup extends BaseScreen {

    @Element(
            android = @Find(resourceId = "delete_title"),
            ios = @Find(accessibilityId = "Not implemented"),
            waitSync = true
    )
    public ElementProxy title;

    @Element(
            android = @Find(resourceId = "delete_yes"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy yesButton;

    @Element(
            android = @Find(resourceId = "delete_no"),
            ios = @Find(accessibilityId = "Not implemented")
    )
    public ElementProxy noButton;

    public SampleListScreen confirm() {
        yesButton.click();
        return new SampleListScreen();
    }

    public void cancel() {
        noButton.click();
    }
}
```

## Placeholders

`SampleSettings` and `SampleDetails` had no schema, so each gets an empty class. Both are reported.

```java
package schemas;

import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;

@Screen
public class SampleSettings extends BaseScreen {
}
```

```java
package schemas;

import pageobjects.annotation.Screen;
import pageobjects.base.BaseScreen;

@Screen
public class SampleDetails extends BaseScreen {
}
```

## If the wait strategy were AND

Suppose "Settings Button" were also a sync element and the user answered AND. The field gets
`waitSync = true`, and `flows/SampleListFlow.java` holds the wait. The empty state stays an
alternative to the list. Tests call `new SampleListFlow(new SampleListScreen()).waitForLoad()`.

```java
package flows;

import base.WaitFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import schemas.SampleListScreen;

public class SampleListFlow {

    private final SampleListScreen sampleListScreen;

    public SampleListFlow(SampleListScreen sampleListScreen) {
        this.sampleListScreen = sampleListScreen;
    }

    public SampleListScreen waitForLoad() {
        WaitFactory.getInstance()
                .until(ExpectedConditions.and(
                        ExpectedConditions.visibilityOfElementLocated(sampleListScreen.settingsButton.getLocator()),
                        ExpectedConditions.or(
                                ExpectedConditions.numberOfElementsToBeMoreThan(sampleListScreen.sampleRows.getLocator(), 0),
                                ExpectedConditions.visibilityOfElementLocated(sampleListScreen.emptyState.getLocator())
                        )
                ));
        return sampleListScreen;
    }
}
```

## Used from a test

```java
SampleListScreen list = new SampleListScreen().waitForSync();
list.clearAndEnterSearch("First");
String title = list.sampleHeader.title.getText();
SampleDetailsScreen details = list.sampleRows
        .findItem(row -> row.name.getText().equals("First"))
        .openSampleDetailsScreen()
        .waitForSync();
```
