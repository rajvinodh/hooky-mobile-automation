---
name: create-action-groups
description: Combines several Hooky screen actions, such as taps, typing, waits, scrolls and swipes, into one reusable method in src/main/java/flows. Use when the user asks for a helper, a flow, or a single method that does several steps, or when tests repeat the same steps.
argument-hint: "[what the method should do] [#File.java]"
---

# Create an action group

Request: $ARGUMENTS

This skill decides the order of the steps and where the method goes. The details of each action
belong to the other skills:

| Step | Skill |
|---|---|
| Wait | `create-wait-action` |
| Scroll the screen or a container, align an element | `create-scroll-action` |
| Swipe inside one element | `create-element-swipe-action` |

## Steps

### 1. Understand the goal

Ask what the method should do, in plain words, unless the request says it.

### 2. Reuse first

Look for something that already does all or part of it, and call it instead of copying it:

1. the target class
2. other classes in `src/main/java/flows`, and methods on the screens in `src/main/java/schemas`
3. the framework: `PageUtils` and `ThreadActions.getTestHelper()`
4. a pattern from the skills above

Write new code only for what is left.

### 3. Ask the rest together

Use AskUserQuestion, one question each, and skip what is already known:

- **Class:** existing or new. If the user names a file, such as `#SettingsFlow.java` or
  `@path/to/SettingsFlow.java`, use it. The default is `flows/<Screen>Flow.java`.
- **Method:** new, or add to an existing one. Read an existing method before changing it.
- **Name:** suggest one that says what it achieves: `searchAndOpenFirstRow`, not `typeThenWaitThenClick`.

### 4. Break it into steps

List the steps in order and show them. For each wait, scroll or swipe, invoke the skill from the
table, passing the target class and the element. If the route between screens is unclear, use the
map in `create-tests`.

### 5. Write it and report

Report the files changed and give the user `mvn compile` to run. Never run `mvn`.

## Method rules

- Return, in this order of preference: the destination screen when the method navigates, the current
  screen when calls should be chained, or `void`.
- One step per statement. No logger, and no assertions; those belong in verifiers.
- When using a list row by index or search, check first that the list has rows, and throw an
  `IllegalStateException` that says what was missing and what could not be done. This is not needed
  when the method has already checked.
- Do not write login steps or credentials. The user handles login.

```java
package flows;

import schemas.SampleDetailsScreen;
import schemas.SampleListScreen;

public class SampleSearchFlow {

    private final SampleListScreen sampleListScreen;

    public SampleSearchFlow(SampleListScreen sampleListScreen) {
        this.sampleListScreen = sampleListScreen;
    }

    public SampleDetailsScreen searchAndOpenFirstRow(String search) {
        sampleListScreen.clearAndEnterSearch(search);
        sampleListScreen.waitForSync();
        if (!sampleListScreen.sampleRows.isDisplayed()) {
            throw new IllegalStateException(
                    String.format("No rows found for '%s', so the first one could not be opened", search));
        }
        return sampleListScreen.sampleRows.getItem(0)
                .openSampleDetailsScreen()
                .waitForSync();
    }
}
```

## Helpers from the framework

Import `static support.actions.ThreadActions.getTestHelper`.

| Call | Use |
|---|---|
| `getTestHelper().keyPadTyping(text)` | Types with the device keyboard. On Android it handles only lowercase letters, digits and spaces; use `sendKeys` for anything else. |
| `getTestHelper().clearAppData(List.of())` | Clears the app's data, including the login. Confirm with the user first. |
| `getTestHelper().terminateApp()`, `activateApp()`, `relaunchApp()` | Controls the app |
| `getTestHelper().switchToWebView()`, `switchToNativeView()` | Changes the context |

Always switch back from a web view in `finally`:

```java
getTestHelper().switchToWebView();
try {
    // web view actions
} finally {
    getTestHelper().switchToNativeView();
}
```
