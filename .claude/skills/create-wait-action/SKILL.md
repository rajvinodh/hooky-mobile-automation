---
name: create-wait-action
description: Finds or creates a wait for a Hooky screen or element, using the framework's WaitFactory. Use when the user asks to wait for something, when a test is flaky because it acts too early, or when another skill needs to wait after a navigation, before a check or between actions.
argument-hint: "[screen or element] [#File.java]"
---

# Create a wait

Request: $ARGUMENTS

Used directly by the user, or by `create-tests`, `create-verifiers` and `create-action-groups`.
Decide on the wait before writing the code that depends on it.

If the user names a file, such as `#SettingsFlow.java` or `@path/to/SettingsFlow.java`, use it directly.

## Steps

### 1. Reuse first

Look in this order, and stop at the first that fits:

1. `waitForLoad()` or another `waitFor...` method in the screen's flow, `src/main/java/flows/<Screen>Flow.java`
2. The generated `waitForSync()`. It does something only when the schema has `waitSync = true` fields,
   and it joins several with OR.
3. A new method in the flow, when the wait will be used more than once
4. An inline wait, only when it is truly needed once

When an existing wait fits, show it and ask whether it is enough or a specific element is needed.

Never write a method named `waitForSync()`. The generated class overrides it.

### 2. Choose the pattern

| Wait for | Condition |
|---|---|
| An element | `visibilityOfElementLocated(field.getLocator())` |
| Rows in a list | `numberOfElementsToBeMoreThan(list.getLocator(), 0)` |
| Something to go away | `invisibilityOfElementLocated(field.getLocator())` |
| Any of several | `ExpectedConditions.or(...)` |
| All of several | `ExpectedConditions.and(...)` |

These search the whole screen. For a field inside a list row, or a container that appears more than
once, wait on the field itself so that only that row is checked:

```java
WaitFactory.getInstance().until(driver -> row.name.isDisplayed());
```

If several elements could signal that the screen is ready, ask whether to use OR, AND or one of them.

### 3. Write it

Put it in `flows/<Screen>Flow.java`, adding to the class if it exists.

- Return the screen, so that calls can be chained.
- Name it by intent: `waitForLoad()` for the whole screen, `waitFor<Element>ToLoad()` or
  `waitFor<Element>ToDisappear()` for one element.

```java
package flows;

import base.WaitFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import schemas.SampleSettingsScreen;

public class SampleSettingsFlow {

    private final SampleSettingsScreen sampleSettingsScreen;

    public SampleSettingsFlow(SampleSettingsScreen sampleSettingsScreen) {
        this.sampleSettingsScreen = sampleSettingsScreen;
    }

    public SampleSettingsScreen waitForSaveButtonToLoad() {
        WaitFactory.getInstance()
                .until(ExpectedConditions.visibilityOfElementLocated(sampleSettingsScreen.saveButton.getLocator()));
        return sampleSettingsScreen;
    }
}
```

## Rules

- Always `WaitFactory.getInstance()`. It waits up to 30 seconds.
- Never use `Thread.sleep`.
- In verifiers, assume the screen is already synced. Add a wait only when it is clearly needed.
- A wait does not scroll. For an element that is off screen, use `create-scroll-action`.
- Never run `mvn`. When used directly, report the files changed and give the user `mvn compile`.
