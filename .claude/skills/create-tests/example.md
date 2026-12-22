# Worked example

The screens and names are made up to show the format. Never copy them into the project.

Request: "Check that opening a row from the sample list shows its details."

Route from `NAVIGATION.md`, with `SampleListScreen` as the start screen:

```
- `sampleRows.<row>.openSampleDetailsScreen()` → `SampleDetailsScreen`
```

## `src/test/java/SampleListTest.java`

```java
import base.BaseTest;
import io.qameta.allure.Description;
import org.testng.annotations.Test;
import schemas.SampleDetailsScreen;
import schemas.SampleListScreen;
import validators.sampledetails.SampleDetailsVerifier;

public class SampleListTest extends BaseTest {

    @Description("Verify that opening a row shows its details")
    @Test(timeOut = 600000)
    public void openRowShowsDetails() {
        SampleDetailsVerifier sampleDetailsVerifier = new SampleDetailsVerifier();

        SampleListScreen sampleListScreen = new SampleListScreen().waitForSync();
        SampleDetailsScreen sampleDetailsScreen = sampleListScreen.sampleRows
                .findItem(row -> row.name.getText().equals("First"))
                .openSampleDetailsScreen()
                .waitForSync();

        sampleDetailsVerifier.verifyDefaultState(sampleDetailsScreen);
    }
}
```

`SampleDetailsVerifier` comes from the `create-verifiers` skill.

## `src/test/resources/testng.xml`

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="Hooky Mobile Automation" verbose="1" parallel="classes" thread-count="1">

    <test name="Hooky">
        <classes>
            <class name="SampleListTest"/>
        </classes>
    </test>

</suite>
```
