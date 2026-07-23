# Items to Text

Items to Text displays your currently loaded inventory, equipment, bank, and
Grand Exchange offers as a readable list in the RuneLite sidebar. Click
**Copy items** to copy the complete list to your clipboard.

## What the list means

- A populated section is the complete state most recently observed by RuneLite.
- `Empty` means the section was observed and contains nothing.
- `Unspecified` means RuneLite has not loaded that section during this session.
- Open the bank, Grand Exchange, or Grand Exchange collection box before
  copying when you want those sections refreshed.

## Development and in-game test

This project targets Java 11 and follows RuneLite's standard Plugin Hub
template. Run the Gradle `run` task through IntelliJ using RuneLite's official
Jagex Accounts development flow.

1. Enable **Items to Text** in the development client.
2. Click its list icon in RuneLite's right sidebar.
3. Open the bank and Grand Exchange to refresh those sections.
4. Click **Copy items** and paste into a text editor.
5. Confirm the readable list matches the visible account state.
