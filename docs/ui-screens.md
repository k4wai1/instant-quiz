# UI screens

## Theme

Material 3 theme with a dark palette by default and an optional light palette selected in Settings. Colors are provided through `LocalQuizPalette`, so both palettes expose the same token names.

| Token | Dark | Light |
| --- | --- | --- |
| Background | `#0D0E14` | `#F3F3FA` |
| Surface | `#161822` | `#FFFFFF` |
| Elevated surface | `#1D2030` | `#E8E8F2` |
| Outline | `#262938` | `#D3D3E2` |
| Lavender | `#CBA6F7` | `#7C4DDB` |
| Sky | `#89DCEB` | `#0E7490` |
| Mint | `#A6E3A1` | `#15803D` |
| Rose | `#F38BA8` | `#BE123C` |
| Text primary | `#CDD6F4` | `#1E1E2A` |
| Text secondary | `#9399B2` | `#5E6076` |

Status and navigation bars follow the selected palette. The XML launch window has matching dark and light styles, and `MainActivity` applies the stored theme before `super.onCreate`, so the initial window follows the selected theme. No decorative animations. Only list auto-scroll, the live level waveform and standard Material ripples.

## Root navigation

`InstantQuizRoot` keeps a string screen key: `main`, `settings` or `credits`. The main screen uses a `ModalNavigationDrawer` for chats. Status messages appear in a snackbar.

## Main session

- `QuizTopBar`: drawer, title, Settings, Credits.
- `MessageList`: empty hint or `LazyColumn` of `MessageBubble`.
- `MessageBubble`: transcript window label, one or more image thumbnails, text, time and Copy for assistant messages.
- `RecorderPanel`: recording indicator, buffer timer, compact 40 dp waveform fed by the live audio level, a 56 dp record/stop button, a confirmed clear-recording action and `1m`, `5m`, `10m`, `20m` pills. The compact row replaces the former 104 dp ring so the panel uses less vertical space.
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
- Theme chips: Dark (default) and Light.
- System prompt editor with Restore default.

Saving applies the language immediately through `AppCompatDelegate` and the theme immediately through the shared palette.

## Credits

`CreditsScreen` shows the logo, app name, version, developer `k4wai1`, GPL-3.0 notice and a source link.

## Permissions

- `RECORD_AUDIO` is requested when starting the buffer.
- `CAMERA` is requested before the system camera intent.
- `POST_NOTIFICATIONS` is requested on Android 13+ so the foreground notification is visible.
- The gallery uses the system photo picker and needs no storage permission.
