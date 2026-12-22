---
name: create-scroll-action
description: Creates scroll code for a Hooky screen or scrollable container, either until an element is found or as a single scroll, and can align the element afterwards. Use when an element is off screen, when the user asks to scroll, or when another skill needs to reach an element. For a swipe inside one element, such as a carousel, use create-element-swipe-action.
argument-hint: "[element or screen] [#File.java]"
---

# Create a scroll

Request: $ARGUMENTS

If the user names a file, such as `#SettingsFlow.java` or `@path/to/SettingsFlow.java`, use it directly.

## 1. Check whether code is needed

A schema field with a `scrollDirection` scrolls by itself when it is used. The framework tries twice,
so it finds an element that appears after **one** scroll.

- One scroll is enough: do not write code. Set the swipe direction on the element in App Curator and
  refresh the schema with `create-page-chunks`, or add `scrollDirection` to the field with the
  user's agreement.
- More scrolls, a custom scroll, or a single scroll without a target: continue.

## 2. Ask

Group related questions with AskUserQuestion, and skip what is already known.

**First:**
- **Class:** existing or new. Default: `flows/<Screen>Flow.java`.
- **Method:** new, or change an existing one.
- **Type:** scroll until an element is found, or scroll once.
- **Direction:** see the table below.

**Then:**
- **Settings:** default or custom.
- **Align afterwards?** Only when scrolling to an element. See Aligning.

**Only for custom settings:** number of tries, start and end percentage, duration, screenshot or
not, and the screenshot name. Suggest a name of up to six words, such as "Scroll up to Save
Button", and let the user accept it or give another.

## Directions and defaults

The direction is the way the finger moves. To see what is further down the page, scroll up.

| Class | Reveals content | Start % | End % | Rule |
|---|---|---|---|---|
| `ScrollUpActions` | below | 70 | 20 | start greater than end |
| `ScrollDownActions` | above | 20 | 70 | start less than end |
| `ScrollLeftActions` | to the right | 80 | 20 | start greater than end |
| `ScrollRightActions` | to the left | 20 | 80 | start less than end |

All of them: 10 tries, 1 second per scroll, and a screenshot after each.

The framework checks for the element before each scroll and not after the last one, so `n` tries find
an element that appears after at most `n - 1` scrolls. Set `scrollIterationCount` to one more than
the scrolls you need.

## Code

Default settings:

```java
ScrollData result = PageUtils.getInstance().scrollTillElementIsDisplayed(
        sampleSettingsScreen.saveButton.getLocator(), ScrollUpActions.getInstance());
```

Custom settings:

```java
ScrollActions scrollActions = ScrollUpActions.builder()
        .scrollIterationCount(6)
        .startPercentage(60)
        .endPercentage(30)
        .swipeDuration(Duration.ofSeconds(2))
        .screenshotName("Scroll up to Save Button")
        .build()
        .validate();
```

A single scroll:

```java
PageUtils.getInstance().scroll(ScrollLeftActions.getInstance());
ScreenContext.invalidateCurrent();
```

To scroll inside a scrollable container instead of the whole screen, pass the container:

```java
PageUtils.getInstance().scrollTillElementIsDisplayed(
        sampleListScreen.sampleHeader.title.getLocator(), sampleListScreen.sampleHeader, ScrollUpActions.getInstance());
```

A complete method:

```java
package flows;

import pageobjects.context.ScreenContext;
import schemas.SampleSettingsScreen;
import support.actions.PageUtils;
import support.actions.scroll.ScrollData;
import support.actions.scroll.ScrollUpActions;

public class SampleSettingsScrollFlow {

    private final SampleSettingsScreen sampleSettingsScreen;

    public SampleSettingsScrollFlow(SampleSettingsScreen sampleSettingsScreen) {
        this.sampleSettingsScreen = sampleSettingsScreen;
    }

    public SampleSettingsScreen scrollToSaveButton() {
        ScrollData result = PageUtils.getInstance().scrollTillElementIsDisplayed(
                sampleSettingsScreen.saveButton.getLocator(), ScrollUpActions.getInstance());
        ScreenContext.invalidateCurrent();
        if (result.getElement() == null) {
            throw new IllegalStateException("Save Button was not found after scrolling");
        }
        return sampleSettingsScreen;
    }
}
```

## Rules

- **Never change a shared default.** `getInstance()` returns one object for the whole thread. For
  other values, always use `builder()`.
- **Always end a builder with `.build().validate()`.** `build()` accepts percentages in the wrong
  order, which would scroll the wrong way. If the user's values break the rule, ask for new ones.
- **Always call `ScreenContext.invalidateCurrent()` after a scroll**, so fields are found again at
  their new position.
- **Always check `result.getElement()`.** It is null when the element was not found.
- Name methods by intent: `scrollToSaveButton()`, `scrollUntilTotalsVisible()`.
- Return the screen so that calls can be chained.
- Not available in this framework: starting or ending a scroll at another element, and changing the
  2 second hold before each scroll. If the user needs them, say so. They are in `CHECKLIST.md`.
- Never run `mvn`. When used directly, report the files changed and give the user `mvn compile`.

## Aligning

After scrolling to an element, it can be moved to a better position with one more swipe. Ask for the
axis and an offset from 0 to 100. **Tell the user the known problem of the axis they choose before
writing the code:**

- **Vertical:** it only moves an element up, and only when it is below the offset. It aims for about
  half the offset, so 40 puts the element near 20% of the screen height. Suggest twice the position
  the user wants. The element must start below that doubled offset, or nothing happens.
- **Horizontal:** it has a bug in the framework. It decides whether to swipe from the element's
  vertical position, and works out the target from the screen height instead of the width. It may
  not move, or may move to the wrong place. The user has to check the result on a device.

Add this after the null check, before returning:

```java
PageUtils.getInstance().alignToViewportYAxis(
        result.getElement(), 40, ElementViewportActions.getElementViewportActions());
ScreenContext.invalidateCurrent();
```

Use `alignToViewportXAxis` for horizontal. For custom settings, `ElementViewportActions.builder()`
accepts the duration, screenshot and screenshot name, but not percentages.
