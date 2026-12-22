---
name: create-verifiers
description: Creates or updates verifier classes in src/main/java/validators that hold the soft assertions for a Hooky screen. Use when the user asks to verify, check or assert something on a screen, to create a verifier, or when a test being written needs verification.
argument-hint: "[screen] [#File.java]"
---

# Create verifiers

Request: $ARGUMENTS

For a complete verifier, read [example.md](example.md) before writing code.

If the user names a file, such as `#SignInVerifier.java` or `@path/to/SignInVerifier.java`, use it
directly and skip the placement questions.

## Steps

### 1. Find the screen

- Called while writing a test: the screen is where the navigation ends. Do not ask.
- Otherwise ask which screen, listing the `@Screen` classes in `src/main/java/schemas`.

Read the schema and the classes of its `@Container` and `@Lazy` fields. If the screen has no schema,
or only an empty one, tell the user it needs `create-page-chunks` first, and stop.

### 2. Choose the class

Scan `src/main/java/validators`, then ask:

1. Existing package or a new one? Convention: `validators/<feature>/`
2. Existing verifier or a new class? Convention: `<Feature>Verifier`

### 3. Ask what to verify

Take a free text answer, match it to the screen's fields, and choose a check for each from the table
below.

### 4. Confirm the elements

Ask about every matched element with AskUserQuestion, up to 4 in one call, one question each. Show
the element and the suggested check. Options: Agree, Change the check, Skip.

Never drop an element silently. If part of the request matches no field, say so.

### 5. Confirm the summary

List the agreed and skipped elements and get a yes before writing code.

### 6. Write it

- For each text check, invoke the `create-constants` skill with the screen and element, and use the
  constant it returns. Do not put expected texts in the verifier.
- Add to an existing class without changing its other methods.
- Report the files changed, and give the user `mvn compile` to run. Never run `mvn`.

## Checks

`softAssert` stands for `UISoftAssert.getInstance()`, written out in full each time.

| Check | Suggest for | Code |
|---|---|---|
| Visible | visible, displayed, present | `softAssert.assertElementIsDisplayed(field, msg)` |
| Not visible | hidden, gone | `softAssert.assertElementIsNotDisplayed(field, msg)` |
| Text | text, label, shows | `softAssert.assertElementText(field, CONSTANT, msg)` |
| Enabled, selected | enabled, ticked | `assertElementIsEnabled`, `assertElementIsSelected` |
| Not enabled, not selected | disabled, unticked | visible check first, then `assertElementIsNotEnabled` or `assertElementIsNotSelected` |
| At least one row | has items | `softAssert.assertElementIsDisplayed(list, msg)` |
| Exact count | exactly N | `softAssert.assertEquals(rowCount(list), N, msg)` |
| Count range | between X and Y | `softAssert.assertTrue(count >= min && count <= max, msg)` |
| All rows visible | all visible | loop over `rowCount(list)`, visible check on the row's main fields |
| Fields of each row | each item | loop over `rowCount(list)` with `getItem(i)` |

Write messages yourself from the field name: `nextButton` gives "Next Button should be displayed".
Never ask the user for them.

## Assertion rules

- Only `UISoftAssert.getInstance()`. No TestNG `Assert`, and no hard assertions.
- Never keep the instance in a field. The framework replaces it before each test.
- Never call `assertAll()`. The framework does it after each test.
- Pass the field itself, never `field.resolve()`. With `resolve()`, a "not visible" check fails when
  the element is missing.
- "Not enabled" and "not selected" pass on a missing element. That is why they need a visible check
  before them.

## Lists

`LazyProxy` offers `getItem(index)` and `findItem(predicate)`, and has no size. Add this helper to a
verifier that counts or loops:

```java
private static int rowCount(LazyProxy<?> list) {
    return list.getParent().findElements(list.getLocator()).size();
}
```

- It counts only the rows currently loaded on screen. Tell the user this whenever they ask for an
  exact count or a range, or for "all" rows of a list that scrolls.
- `getItem` and `findItem` throw when there is no such row, which would end the test. Guard both:
  check the count first, or catch `org.openqa.selenium.NoSuchElementException` from `findItem`, then
  call `UISoftAssert.getInstance().fail(...)` with what was expected, and return.
- When looping up to an expected size, stop at `Math.min(rowCount(list), expected)`.
- For a list inside a container, check that the container is displayed first and return if it is not.
  Counting inside a missing container throws.
- A nested list or container is reached through its row: `getItem(0).details.title`.

## Waiting and scrolling

- Assume the screen is already synced by the navigation: `waitForSync()`, or `waitForLoad()` from
  its flow when it has one. Do not wait again.
- If something still has to appear or go away after an action, such as a spinner, invoke
  `create-wait-action` before asserting.
- A field with a `scrollDirection` scrolls by itself, but finds only what appears after one scroll.
  If that is not enough, invoke `create-scroll-action`. For a swipe inside an element, invoke
  `create-element-swipe-action`. Do not write scrolls or swipes in the verifier.

## Class structure

- Standalone class with a public no-argument constructor. No inheritance.
- Pass the generated screen (`SignInScreen`) to each method. Do not store it.
- Methods return `void`. Return the screen that was passed in only when the user wants chaining.
- Name methods `verify<What>`.
- Do not navigate inside a verifier. The test navigates, then calls the verifier as a separate statement.
