---
name: create-page-chunks
description: Generates or updates Hooky page objects (@Screen, @Component and @Item classes in src/main/java/schemas) from the pages, elements and chunks saved in the App Curator MCP server. Use when the user asks to create, generate or refresh a page, screen, chunk, component or list item for the Hooky tests.
argument-hint: "[page name] [#File.java]"
---

# Create page chunks

Turn a page saved in App Curator into annotated schema classes. The framework's annotation
processor generates the runtime classes from them at compile time.

Requested page: $ARGUMENTS

If the user names a file, such as `#SignIn.java` or `@path/to/SignIn.java`, use that file directly
for the screen.

For a complete input and the classes it produces, read [examples.md](examples.md) before writing code.

## Rules

- Fetch fresh data on every run. Never save page lists or responses in the project.
- Only call the GET endpoints below. `POST /api/mcp/clear` deletes the user's saved pages.
- Never invent a locator. Every Android locator comes from the API.
- **Ask about every chunk, every time: is it a single container or a repeated item?** See step 3.
- Never run `mvn`. Give the user the command.
- Android only for now. iOS locators get the placeholder shown below.

## Steps

### 1. Pick the page

```bash
curl -s http://localhost:3000/api/mcp/list_pages
```

- No connection: tell the user to start App Curator, and stop.
- `total` is 0: tell the user no pages are saved yet, and stop.
- No page requested, or no match: show the names and ask which to generate.
- Several pages requested: finish one before starting the next.

### 2. Fetch it

```bash
curl -s -G http://localhost:3000/api/mcp/get_page_elements --data-urlencode "pageName=<name>"
```

The server matches on *contains*, so "Home" can return "Home Settings". Check that `pageName` in
the response is exactly the page you asked for. If it is not, stop and tell the user which page
came back; one of the two needs renaming in App Curator.

The response has `staticElements[]` and `chunks[]`. A chunk has a container locator,
`innerElements[]`, and `innerChunks[]` nested one level deep.

### 3. Ask about each chunk

For every entry in `chunks[]` and `innerChunks[]`, ask with AskUserQuestion (up to 4 per call):

> Is "<chunkName>" a single container or a repeated item?

Use `chunkType` only to mark the likely answer: `static` suggests single, `dynamic` suggests
repeated. Do not skip the question because `chunkType`, the locator or an existing class seems to
answer it. If the page also has several sync elements, ask for the wait strategy now (see Waiting for a
page). Write no code for the page until every question is answered.

| Answer | Class | Field on the parent |
|---|---|---|
| Single container | `@Component`, extends `ContainerProxy` | `@Container` of type `Xxx` |
| Repeated item | `@Item`, extends `BaseItem` | `@Lazy` of type `LazyProxy<Xxx>` |

If a class for the chunk already exists as the other kind, show the conflict and ask before changing it.

### 4. Check what exists

Search `src/main/java/schemas` for the page, its chunks and its navigation targets.

- Always ask for the destination package of new classes, with `schemas` as the default. Skip the
  question only when the user already named the file or package. Classes that exist stay where they are.
- Reuse the existing class for a chunk that is shared between pages.
- When a class exists, merge: update changed locators, add new fields, keep hand-written methods.
  List fields that App Curator no longer has; do not delete them.

### 5. Write the classes

Follow the mapping below.

### 6. Report

- Files created or changed.
- Anything listed under "Report" in the sections below.
- The compile command for the user to run: `mvn compile`

## Naming

- Screen: page name in PascalCase without a trailing Page or Screen. "Sign In Page" becomes
  `SignIn`, and the processor generates `SignInScreen`.
- Chunk: PascalCase without a trailing Component, Container, Item or Chunk, because the processor
  adds `Component` or `Item`. "Chat Item" becomes `Chat`.
- If two classes would share a name, prefix the chunk with its page: `HomeHeader`.
- Field: `elementName` in camelCase. If it is null, derive a name from `elementDesc` and report it.
- Lists are plural: `chats`.

Field types use the class you write (`Header`, `LazyProxy<Chat>`), never the generated
`HeaderComponent` or `ChatItem`. Navigation methods return the generated `XxxScreen`.

## Field mapping

| API field | Java |
|---|---|
| `strategy` / `containerStrategy` and its locator | `android = @Find(...)` |
| `syncElement: true` | `waitSync = true` |
| `alwaysOnScreen: false` | `alwaysOnScreen = false` |
| `swipeDirection` other than `NONE` | `scrollDirection = ScrollDirection.<same value>` |
| `navigatesToPage` | navigation method |
| `elementClass` | not generated; identifies text inputs (see Methods) |
| `isPattern`, `textValue` | not generated |

Leave out attributes that equal the default (`waitSync = false`, `alwaysOnScreen = true`, `NONE`).

| Strategy | `@Find` attribute |
|---|---|
| `id` | `resourceId` |
| `accessibility_id` | `accessibilityId` |
| `android_uiautomator` | `uiAutomator` |
| `class`, `class_name` | `className` |
| `xpath` | `xpath` |
| `text` | `uiAutomator = "new UiSelector().text(\"...\")"` |
| `partial_text` | `uiAutomator = "new UiSelector().textContains(\"...\")"` |

Set exactly one attribute per `@Find`. For any other strategy, stop and ask.

Copy the decoded locator exactly, then escape `\` and `"` for Java: `item_\d+` is written `item_\\d+`.

Both platforms are required, so every field also gets:

```java
ios = @Find(accessibilityId = "Not implemented")
```

An `isPattern: true` static element matches several nodes, and `@Element` uses the first. Report it.

## Waiting for a page

Count the sync elements that belong to the screen: `staticElements[]` and top-level `chunks[]` with
`syncElement: true`. Do the same separately for each single container, using its inner elements and
inner chunks.

**None.** The generated `waitForSync()` returns immediately. Report it and suggest which element to
mark as sync in App Curator.

**One.** Set `waitSync = true` on it and use the generated `waitForSync()`. Do not ask.

**Several.** Ask every time with AskUserQuestion, naming the elements:

> <Page> has several sync elements: <names>. How should the wait work?

| Answer | What to do |
|---|---|
| OR: any one is enough | `waitSync = true` on all of them. Use the generated `waitForSync()`, which joins them with OR. |
| AND: all must appear | `waitSync = true` on all of them, plus a wait method in `flows` (below). |
| One primary element | Ask which one, and set `waitSync = true` on that one only. Use the generated `waitForSync()`. |

An element with `alwaysOnScreen: false`, such as an empty state, is an alternative to the list it
replaces. Say so in the question. Under AND, join it to its list with OR, and require everything else.

### AND wait

The generated class overrides `waitForSync()`, so an AND wait cannot go in the schema. Write
`waitForLoad()` in `flows/<Screen>Flow.java`, adding to that class if it exists. For a single
container, name the method `waitFor<Container>()` and put it in the flow of its screen.

- Join the conditions with `ExpectedConditions.and(...)`.
- `@Element` and `@Container`: `visibilityOfElementLocated(field.getLocator())`
- `@Lazy`: `numberOfElementsToBeMoreThan(field.getLocator(), 0)`

Report that tests must call `waitForLoad()` for this page, because `waitForSync()` is still OR.

### Limits of the generated wait

- `waitSync` with `alwaysOnScreen = false` only counts when it is an `@Element` declared **directly
  after** a `@Lazy` that has `waitSync = true`, and only one per list. Order the fields that way. If
  one cannot be placed and the answer was OR, write `waitForLoad()` with `ExpectedConditions.or(...)`
  instead, and report it. If it is the only sync element, report that it does not count.
- `@Item` classes have no wait. Leave `waitSync` off their fields and do not count them.
- A sync field inside a component affects that component's `waitForSync()`, not the screen's.
- The wait does not swipe. Report a sync field that also has a swipe direction.

## Methods

Generate text input, popup and navigation methods only. Fields are public, so do not add wrappers
for other clicks or for reading text. Steps that combine several actions belong in `flows`.

### Text inputs

An element is a text input when its `elementClass` ends in `EditText`. If the class is missing or
different but the name suggests typing (field, input, search box), ask the user.

For every text input, always generate both methods, in the class that declares the field:

```java
public void enterSearch(String search) {
    searchField.sendKeys(search);
}

public void clearAndEnterSearch(String search) {
    searchField.clear();
    searchField.sendKeys(search);
}
```

- Do not click the field first.
- Name the methods after the field's purpose, without a trailing Field, Input, EditText or Box:
  `emailField` gives `enterEmail` and `clearAndEnterEmail`.

### Popups and dialogs

Treat a page as a popup when its name says so (popup, dialog, alert, bottom sheet). If it is unclear,
ask. A popup is still a `@Screen`.

- Add `close()`, `confirm()` and `cancel()` for the buttons it has. Each clicks its field. Map by
  meaning: X or Dismiss is `close`, OK or Yes is `confirm`, No is `cancel`. Ask when unsure.
- A button with `navigatesToPage` returns that `<Target>Screen` from the same method, and gets no
  separate `open...` method. Otherwise the method returns `void`.
- A popup must have a sync element, ideally its container. If none is marked, ask which one to use
  and set `waitSync = true` on it.

### Navigation

For each `navigatesToPage`, add `open<Target>Screen()`:

| What is clicked | Where the method goes | Body |
|---|---|---|
| Element | class that declares the field | `field.click();` |
| Single container itself | parent that declares the `@Container` | `field.click();` |
| Repeated item itself | the `@Item` class | `getBoundElement().click();` then `ScreenContext.invalidateCurrent();` |

Each ends with `return new <Target>Screen();`. The caller decides when to call `waitForSync()`.
If two fields in one class open the same target, name them `open<Target>ScreenFrom<Field>()`.

If the target has no schema yet, create an empty `@Screen` class for it so the project compiles, and
report it as a placeholder. Do not generate its elements unless the user asked for that page.
A page saved with no elements or chunks gets the same empty class.
