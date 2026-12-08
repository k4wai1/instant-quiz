# UI screens

## Theme

Dark-only Material 3 theme in `ui/theme`.

| Token | Value |
| --- | --- |
| Background | `#0D0E14` |
| Surface | `#161822` |
| Elevated surface | `#1D2030` |
| Outline | `#262938` |
| Lavender | `#CBA6F7` |
| Sky | `#89DCEB` |
| Mint | `#A6E3A1` |
| Rose | `#F38BA8` |
| Text primary | `#CDD6F4` |
| Text secondary | `#9399B2` |

No decorative animations. Only list auto-scroll and standard Material ripples.

## Root navigation

`InstantQuizRoot` keeps a string screen key: `main`, `settings` or `credits`. The main screen uses a `ModalNavigationDrawer` for chats. Status messages appear in a snackbar.

## Main session

- `QuizTopBar`: drawer, title, Settings, Credits.
- `MessageList`: empty hint or `LazyColumn` of `MessageBubble`.
- `MessageBubble`: transcript window label, one or more image thumbnails, text, time and Copy for assistant messages.
- `RecorderPanel`: recording indicator, buffer timer, 104 dp record ring with an 88 dp action button, and `1m`, `5m`, `10m`, `20m` pills.
- `InputBar`: attach menu (camera or gallery), pending image thumbnails with individual remove buttons, text field and send button. The gallery picker accepts up to 10 images; images can be sent with or without text.

Time pills are enabled when at least half of the requested window is buffered and no request is running.

## Chat drawer

`ChatDrawer` lists sessions with a two-line row:

- Title, ellipsized to one line.
- Localized date from `updatedAt`.

Each row has rename and delete actions. Delete asks for confirmation. The current chat is highlighted.

## Settings

`SettingsScreen` edits a local draft and saves it as a whole:

- Groq key, model and base URL.
- Optional Groq HTTP proxy: host, port, user and password.
- LLM base URL, key and model.
- Reasoning effort chips.
- Language chips.
- System prompt editor with Restore default.

Saving applies the language immediately through `AppCompatDelegate`.

## Credits

`CreditsScreen` shows the logo, app name, version, developer `k4wai1`, GPL-3.0 notice and a source link.

## Permissions

- `RECORD_AUDIO` is requested when starting the buffer.
- `CAMERA` is requested before the system camera intent.
- `POST_NOTIFICATIONS` is requested on Android 13+ so the foreground notification is visible.
- The gallery uses the system photo picker and needs no storage permission.
