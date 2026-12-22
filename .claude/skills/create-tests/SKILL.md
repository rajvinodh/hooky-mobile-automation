---
name: create-tests
description: Creates or extends TestNG test classes in src/test/java for the Hooky app, using the navigation map to find the route to a screen. Use when the user asks to write, add, extend or automate a Hooky test, in full or one stage at a time.
argument-hint: "[what to test] [#File.java]"
---

# Create tests

Request: $ARGUMENTS

For a complete test class, read [example.md](example.md) before writing code.

If the user names a file, such as `#ChatTest.java` or `@path/to/ChatTest.java`, use it directly and
skip the placement questions.

## Project settings

Change these when the project grows. The steps below follow them.

| Setting | Value |
|---|---|
| Start screen | `HomeScreen` (placeholder, not created yet) |
| Pods (feature folders in `src/test/java`) | none |
| Groups | none |
| Timeout | `600000` (10 minutes) |

- **To change the start screen:** update it here and in `START_SCREENS` in
  `scripts/update_navigation.py`.
- **To add pods or groups:** when the user asks for one, add it to the table. From then on, ask
  about it in step 2.

## Steps

### 1. Ask what to test

Ask for the scenario, and for a one-line description to use in `@Description`.

The user may build a test in stages: navigation, then actions, then verification. Write only the
stage they ask for, and keep the screen variables from earlier stages so later ones can use them.

### 2. Choose the place

1. **Pod:** only if the settings list pods. Ask for an existing or a new one, then for a sub-folder:
   existing, new, or none. With no pods, tests go directly in `src/test/java`.
2. **Class:** ask whether to add to an existing class (list them) or create one. Name it
   `<Feature>Test`.
3. **Groups:** only if the settings list groups. Let the user pick several and type extra ones. If
   the test is in a pod, add the pod name too.

### 3. Find the route

Refresh the map first, from the project root:

```bash
python3 .claude/skills/create-tests/scripts/update_navigation.py --update
```

If it refuses to write or prints a warning, tell the user. Do not use `--force` without asking.

Then read [NAVIGATION.md](NAVIGATION.md) and trace the calls from the start screen to the target.

- If the start screen does not exist yet, ask which existing screen the test starts from. If there
  are no screens, say the page has to be created first with `create-page-chunks`, and stop.
- If a link or screen is missing, stop, show where the route breaks, and ask. Never guess a route.
- If there are several routes, show them and ask.
- `(previous screen)` means the call returns to where the test came from: `goBack(HomeScreen::new)`.
- `<row>` means a list row: use `getItem(index)` or `findItem(predicate)`.

### 4. Write the test

Follow the conventions below. For verification, ask what should be checked, then invoke the
`create-verifiers` skill with the screen where the navigation ends.

### 5. Register and report

- Add a new class to `src/test/resources/testng.xml`. Maven runs only what is listed there.
- Report the files changed, and give the user `mvn test` to run. Never run `mvn`.

## Test class

- Extend `base.BaseTest`. It starts Appium, creates the driver, and relaunches the app before each test.
- A class in a pod declares a matching package.
- Order inside a method: navigation, actions, verification.

```java
@Description("Description of the test")
@Test(timeOut = 600000)
public void testMethodName() {
}
```

With groups:

```java
@Description("Description of the test")
@Test(groups = {"smoke", "chat"}, timeOut = 600000)
public void testMethodName() {
}
```

- Do not write data-driven tests (`@DataProvider`) yet.
- No platform annotation. The platform is chosen when running: `mvn test -Dplatform=ios`.
- No logger. The framework logs each test and each assertion.

## Navigation

- Chain from the start screen, waiting on each screen:
  `new HomeScreen().waitForSync().openSettingsScreen().waitForSync()`
- When the screen has a `waitForLoad()` in its flow, use that instead of `waitForSync()`.
- Assign the result to a screen variable, as its own statement. Never put navigation inside a
  verifier call.
- Reuse an existing flow before writing the same steps again. When a route or a set of actions is
  repeated across tests, suggest moving it to a flow with `create-action-groups`.

## Actions

- Use screen methods and flows first, then the public fields: `screen.saveButton.click()`.
- Create the verifier near the top of the method, and call it last, as a separate statement.

## Waiting and scrolling

- When the test has to wait after a navigation or before an action, invoke `create-wait-action`. It
  checks the existing waits first and asks the user whether they are enough.
- When an element is off screen, invoke `create-scroll-action`. Do not decide the direction or
  settings here; that skill asks for them.
- For a swipe inside one element, invoke `create-element-swipe-action`.
- Never use `Thread.sleep`, and never write scrolls or swipes directly in a test.

## App state

The app restarts before each test, but its data stays, including the login. Tests assume the app is
already in the state they need. The user handles login: if a test depends on it, say so and do not
write login steps or credentials.

Clear app data only for a test that needs a fresh app, and confirm with the user first, since it
also logs the app out. Put this at the start of the test (Android only):

```java
ThreadActions.getTestHelper().clearAppData(List.of());
ThreadActions.getTestHelper().activateApp();
```

## Timeout

Keep `timeOut = 600000` on every test. It depends on two things in `testng.xml`:

- The suite must have `parallel="classes" thread-count="1"`. Tests still run one at a time. Without
  it, TestNG runs a test that has a timeout on another thread, and the framework reports
  "Driver not initialised for thread". `parallel="tests"` does not work either.
- List every class in the same `<test>` block. Each block gets a new thread, and so a new driver.

Tests must therefore be run through `testng.xml`. Running one class or method directly from the
IDE, or with `-Dtest=...`, skips these settings and fails.
