# Hooky Mobile Automation

Appium tests for the Hooky app using the page object framework.

## Prerequisites

- Java 17+
- Maven
- Node.js

### Appium

```bash
npm install -g appium
appium driver install uiautomator2
appium driver install xcuitest   # iOS only
```

### Environment Variables

Add the following to your `~/.zshrc` or `~/.bashrc`, replacing the paths with the output of `which node` and `which appium` on your machine:

```bash
export NODE_BINARY_PATH="/Users/$USER/.nvm/versions/node/v22.15.1/bin/node"
export APPIUM_BINARY_PATH="/Users/$USER/.nvm/versions/node/v22.15.1/bin/appium"
```

Then reload:
```bash
source ~/.zshrc   # or source ~/.bashrc
```

### App details

Replace the `REPLACE_WITH_...` values in `src/test/resources/config/session.json`:

| Platform | Values |
|---|---|
| Android | `appium:appPackage`, `appium:appActivity` |
| iOS | `appium:bundleId` |

`devMode=true` in `src/test/resources/env.properties` expects the app to be installed already. To install a build for each run, set `devMode=false` and `appPath`.

---

## Project Layout

| Folder | Contents |
|---|---|
| `src/main/java/schemas` | Screen definitions (`@Screen`); the framework generates a `...Screen` class from each |
| `src/main/java/flows` | Reusable steps built on the generated screens, such as login |
| `src/main/java/validators` | Verifiers, which hold the soft assertions for each screen |
| `src/test/java` | Test classes, which extend `HookyBaseTest` |
| `src/test/resources` | Environment, Appium session and TestNG suite configuration |
| `.run` | Shared IntelliJ run configuration |

The `...Screen` classes are created in `target/generated-sources/annotations`. If the IDE can't find them, run `mvn compile` and reload the Maven project.

---

## Running Tests

Connect a device or start an emulator first.

**Android (default):**
```bash
mvn test -Dhooky.email='you@example.com' -Dhooky.password='your-password'
```

**iOS** (not working yet: the iOS locators and bundle ID are placeholders):
```bash
mvn test -Dplatform=ios
```

### Login

`HookyBaseTest` runs before each test. If the app opens on the Home page, it does nothing. If it opens on the Login page, it logs in with `hooky.email` and `hooky.password`.

The two properties are needed only when the app is logged out. `LoginTest` signs out at the end, so pass them on every run. Use a test account, and never commit the credentials.

Tests that need to start logged out should extend `BaseTest` instead.

### Choosing what runs

Maven runs only the classes listed in `src/test/resources/testng.xml`. Add each new test class there, inside the existing `<test>` block.

To run a different suite file:
```bash
mvn test -DsuiteXmlFile=src/test/resources/<suite>.xml
```

Keep `parallel="methods" thread-count="1"` in every suite file. Tests still run one at a time, but without it they fail with "Driver not initialised for thread". Running a single class or method from the IDE, or with `-Dtest=...`, fails for the same reason.

### From IntelliJ

Open this folder as the project, then choose **Hooky Tests (testng.xml)** in the run menu.

To add the login properties, duplicate the configuration, turn off **Store as project file** on the copy, and add them there. The original is shared through Git.
