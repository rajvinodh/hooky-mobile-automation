---
name: create-element-swipe-action
description: Creates a swipe inside the bounds of one Hooky element, such as a carousel, a card, a list row or a slider. Use when the user asks to swipe an element, or when another skill needs one. To scroll the screen until something is found, use create-scroll-action.
argument-hint: "[element and direction] [#File.java]"
---

# Create an element swipe

Request: $ARGUMENTS

The swipe is a single gesture. Its percentages are measured inside the element, not the screen.

If the user names a file, such as `#SettingsFlow.java` or `@path/to/SettingsFlow.java`, use it directly.

## 1. Ask

Group related questions with AskUserQuestion, and skip what is already known.

**First:**
- **Class:** existing or new. Default: `flows/<Screen>Flow.java`.
- **Method:** new, or change an existing one.
- **Element:** which schema field, or which row of a list.
- **Direction:** up, down, left or right. This is the way the finger moves.

**Then:**
- **Settings:** default or custom.

**Only for custom settings:** start and end percentage, duration, screenshot or not, and the
screenshot name. Suggest a name of up to six words, such as "Swipe Sample Header left".

The number of tries has no effect here, because it is one gesture. Do not ask for it.

## Directions and defaults

| Class | Start % | End % | Rule |
|---|---|---|---|
| `ScrollUpActions` | 70 | 20 | start greater than end |
| `ScrollDownActions` | 20 | 70 | start less than end |
| `ScrollLeftActions` | 80 | 20 | start greater than end |
| `ScrollRightActions` | 20 | 80 | start less than end |

All of them: 1 second, with a screenshot after the swipe.

## 2. Write it

```java
package flows;

import java.time.Duration;
import pageobjects.context.ScreenContext;
import schemas.SampleListScreen;
import support.actions.PageUtils;
import support.actions.scroll.ScrollActions;
import support.actions.scroll.ScrollLeftActions;

public class SampleListSwipeFlow {

    private final SampleListScreen sampleListScreen;

    public SampleListSwipeFlow(SampleListScreen sampleListScreen) {
        this.sampleListScreen = sampleListScreen;
    }

    // Default settings
    public SampleListScreen swipeHeaderLeft() {
        PageUtils.getInstance().swipe(sampleListScreen.sampleHeader, ScrollLeftActions.getInstance());
        ScreenContext.invalidateCurrent();
        return sampleListScreen;
    }

    // Custom settings, on a list row
    public SampleListScreen swipeRowLeft(int index) {
        ScrollActions swipeActions = ScrollLeftActions.builder()
                .startPercentage(90)
                .endPercentage(30)
                .swipeDuration(Duration.ofMillis(800))
                .screenshotName("Swipe Sample Row left")
                .build()
                .validate();
        PageUtils.getInstance().swipe(sampleListScreen.sampleRows.getItem(index).getBoundElement(), swipeActions);
        ScreenContext.invalidateCurrent();
        return sampleListScreen;
    }
}
```

## Rules

- **The element must be on screen first.** Swiping a missing element throws. If it may still be
  loading, use `create-wait-action`. If it is off screen, use `create-scroll-action`.
- **Never change a shared default.** `getInstance()` returns one object for the whole thread. For
  other values, always use `builder()`.
- **Always end a builder with `.build().validate()`.** `build()` accepts percentages in the wrong
  order, which would swipe the wrong way. If the user's values break the rule, ask for new ones.
- **Always call `ScreenContext.invalidateCurrent()` after a swipe**, so fields are found again at
  their new position. Get list rows again too; do not reuse a row from before the swipe.
- Name methods by intent: `swipeHeaderLeft()`, `swipeChartUp()`.
- Return the screen so that calls can be chained.
- Never run `mvn`. When used directly, report the files changed and give the user `mvn compile`.
