# Left for later

## App and screens
- [ ] Create `HomeScreen`, the start screen for tests. Until then it is a placeholder in the `create-tests` skill.
- [ ] Login and test accounts (handled by Vinodh)
- [ ] Confirm on a device that `com.vscoder.vscoder_mobile.MainActivity` launches the app
- [ ] Check which class App Curator reports for Hooky's text fields. `create-page-chunks` expects `EditText`.

## Tests
- [ ] Add pods (feature folders) in the `create-tests` project settings
- [ ] Add test groups in the `create-tests` project settings
- [ ] Data-driven tests

## Claude skills
- [ ] Try the skills on a real page saved in App Curator
- [ ] Confirm the 10-minute timeout in a real `mvn test` run
- `create-mocks` is not needed. The framework has no WireMock support.

## Framework notes
Vinodh may ask for help with these later. The skills work around them for now.
- [ ] Scroll settings that don't exist yet: starting or ending a scroll at another element (`sourceElement`, `destinationElement` and their sides), and `initialWait`, which is fixed at 2 seconds
- [ ] `alignToViewportXAxis` uses the element's vertical position and the screen height. It should use the horizontal position and the width.
- [ ] `alignToViewportYAxis` only moves elements up, and aims for half the offset (`targetY / 2`)
- [ ] A field's own swipe (`scrollDirection`) tries twice but doesn't look again after the second swipe, so it finds only what appears after one. Scroll code is written only when that isn't enough.
- [ ] `ScrollActions` builders don't check the percentages in `build()`. The skills call `validate()`.
- [ ] `keyPadTyping` on Android handles only lowercase letters, digits and spaces

## iOS
- [ ] Set the bundle ID in `src/test/resources/config/client_session.json`
- [ ] Replace the "Not implemented" iOS locators

## Before pushing the project anywhere
- [ ] Remove the stock app details from `.github/skills`, including the internal TestRail address, or keep that folder and `.github.zip` out of Git
