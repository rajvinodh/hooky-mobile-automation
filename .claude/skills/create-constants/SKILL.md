---
name: create-constants
description: Creates or updates constants classes in src/main/java/constants for expected texts, labels and error messages used by the Hooky tests and verifiers. Use when the user asks to add or create a constant, or when another skill such as create-verifiers needs an expected text.
argument-hint: "[screen or element] [#File.java]"
---

# Create constants

Request: $ARGUMENTS

Used directly by the user, or by `create-verifiers` and other skills that already know the screen
and element.

If the user names a file, such as `#SignInConstants.java` or `@path/to/SignInConstants.java`, use it
directly and skip the placement question.

## Steps

### 1. Get the value

When the screen and element are known, look the text up in App Curator:

```bash
curl -s -G http://localhost:3000/api/mcp/get_page_elements --data-urlencode "pageName=<name>"
```

- The server matches on *contains*. Check that `pageName` in the response is exactly the page you
  asked for; otherwise ignore the response.
- Find the element in `staticElements`, or in the `innerElements` of `chunks` and their
  `innerChunks`, and read `textValue`.
- If `textValue` is set, use it.
- If it is null, or the server or page is unavailable, ask the user for the text.
- For an element inside a repeated item, `textValue` comes from one captured row. Ask the user what
  text to expect instead of using it for every row.
- Never call `POST /api/mcp/clear`. It deletes the user's saved pages.

If the user or the calling skill already gave the text, use that.

### 2. Choose the class

Scan `src/main/java/constants` for the current classes, then ask:

- add to an existing class (list them),
- a new class in an existing package, or
- a new package and class.

Suggest `<Screen>Constants`, for example `SignInConstants`.

### 3. Name it

`UPPER_SNAKE_CASE` ending in `_TEXT`, from the element's name:

| Element | Text | Constant |
|---|---|---|
| Page Title | "Welcome back" | `PAGE_TITLE_TEXT` |
| Next Button | "NEXT" | `NEXT_BUTTON_TEXT` |
| Email error | "The email is invalid" | `INVALID_EMAIL_ERROR_TEXT` |

Show the name and the value together and ask the user to confirm. The value is whatever was on
screen when it was captured, so point it out if it looks like changing data: a name, date or count.

### 4. Write it

If a constant with the same meaning and value exists in the class, reuse it. If the name exists with
a different value, show both and ask before changing it.

- Read an existing file first. Add after the last constant, or in order if the file is alphabetical.
- Only `public static final String`, with one blank line between constants.
- Private constructor, and a package that matches the folder.
- Break after `=` when the line would pass about 120 characters.

```java
package constants;

public class SampleListConstants {

    private SampleListConstants() {
        // Prevent instantiation
    }

    public static final String TITLE_TEXT = "Sample list";

    public static final String DELETE_WARNING_TEXT =
            "This removes the selected row from your list. You can add it again later from the settings page.";
}
```

### 5. Return

Give the reference, for example `SampleListConstants.TITLE_TEXT`, to the user or the calling skill.
Never run `mvn`. When used directly, give the user `mvn compile` to run.
