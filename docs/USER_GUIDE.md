# Claude3270 — User Guide

## Table of Contents

1. [Getting Started](#1-getting-started)
2. [Connecting to a Host](#2-connecting-to-a-host)
3. [The Main Window](#3-the-main-window)
4. [Session Views — Tabs and Tiles](#4-session-views--tabs-and-tiles)
5. [Keyboard Reference](#5-keyboard-reference)
6. [Keyboard Mapping](#6-keyboard-mapping)
7. [Character Translation](#7-character-translation)
8. [Copy, Paste and Selection](#8-copy-paste-and-selection)
9. [File Transfer](#9-file-transfer)
10. [Display Settings](#10-display-settings)
11. [Terminal Settings](#11-terminal-settings)
12. [AI Assistant](#12-ai-assistant)
13. [Debug Tools](#13-debug-tools)
14. [Saved Files and Configuration](#14-saved-files-and-configuration)

---

## 1. Getting Started

Claude3270 is a TN3270 terminal emulator that connects to IBM mainframe systems over a standard TCP/IP network. It supports plain and TLS-encrypted connections, multiple simultaneous sessions, and an integrated AI assistant.

### System Requirements

- Java 11 or later
- Network access to a TN3270 host (typically port 23 for plain, 992 for TLS)

### Launching

```
java -jar TN3270.jar
```

A blank session window opens automatically on launch.

---

## 2. Connecting to a Host

Open the connection dialog with any of:
- **File → New Connection (Current Window)…**  `⌘N` / `Ctrl+N`
- **File → New Window** — opens a new emulator window and prompts for a connection
- The **New Connection** toolbar button (plug icon)

### Connection Fields

| Field | Description |
|---|---|
| **Saved Profiles** | Select a previously saved connection, or choose *(New Connection)* |
| **Hostname** | IP address or DNS name of the TN3270 host |
| **Port** | TCP port — default `23` (plain), `992` (TLS/SSL) |
| **LU Name** | Optional. Requests a specific Logical Unit from the host (leave blank for the host default) |
| **Model** | Terminal screen model — see table below |
| **Use TLS/SSL** | Encrypts the connection. Accepts self-signed certificates automatically |

### Terminal Models

| Model | Rows × Cols | Notes |
|---|---|---|
| 3278-2 | 24 × 80 | Standard monochrome |
| **3279-2** | 24 × 80 | Standard colour *(most common)* |
| 3278-3 | 32 × 80 | Tall monochrome |
| **3279-3** | 32 × 80 | Tall colour *(default)* |
| 3278-4 | 43 × 80 | Extra-tall monochrome |
| 3278-5 | 27 × 132 | Wide monochrome |
| 3290 | 62 × 160 | Large-screen partition terminal |

### Saving and Managing Profiles

- Click **Save** in the connection dialog to store the current settings under a name.
- Select a saved profile from the dropdown to reload its settings.
- Click **Delete** to remove a selected profile.

Profiles are stored in `~/.tn3270profiles` and persist between sessions.

### Reconnecting

- **File → Reconnect** — reconnects to the same host without changing any settings.
- **File → Disconnect** — closes the connection but keeps the session window open.

---

## 3. The Main Window

### Toolbar (Ribbon)

The toolbar provides single-click access to the most common actions:

| Icon | Action |
|---|---|
| Plug | New Connection |
| Disconnect | Disconnect current session |
| Reconnect | Reconnect current session |
| Upload arrow | Upload file to host |
| Download arrow | Download file from host |
| Copy | Copy selection |
| Paste | Paste clipboard |
| Select All | Select entire screen |
| Palette | Color Scheme |
| Font | Font Size |
| Keyboard | Keyboard Mapping |
| Gear | Terminal Settings |
| Sparkle | Ask AI |

### Status Bar

The status bar at the bottom of each session panel shows:
- **Connection status** — `Conn: hostname`, `TLS: hostname`, `Disconnected`, or `Failed`
- **IP address** of the connected host
- **Cursor position** — row and column (1-based)
- **Insert mode** indicator — shown when Insert is active
- **Keyboard locked** indicator — shown when the host has locked the keyboard

### On-Screen Keyboard Panel

A touch-friendly keyboard panel is docked at the bottom of the window. It provides quick access to 3270 function keys (PF1–PF24, PA1–PA3, Enter, Clear, etc.). Toggle its visibility with **View → Show Keyboard Panel**.

---

## 4. Session Views — Tabs and Tiles

Claude3270 can display multiple sessions simultaneously in two modes, switchable at any time without disconnecting.

### Tabbed View (default)

Each session appears as a tab. Click a tab to switch to it. The active tab label is **bold**; inactive tabs are grey.

- **Double-click** a tab label to pop the session out into its own window.
- Click **⊞** in the tab header to switch to Tiled View.
- Click **×** to close the session.
- If multiple windows exist, click **↙** in the tab header to merge the session into the main window.

### Tiled View

All sessions are arranged in a grid, all visible simultaneously. The window auto-sizes to fit them.

- Click anywhere in a tile (or its **Focus** button) to make it the active session.
- The active tile shows a **green border**; inactive tiles show grey.
- **Double-click** a tile header to pop it out into its own window.
- Click **≡** to switch back to Tabbed View (the clicked session becomes the selected tab).
- Click **×** to close a session.

### Popping Sessions In and Out

- **Pop Out** — Double-click a tab or tile header to detach a session into its own window.
- **Pop In / Merge** — From a secondary window, use **View → Pop-in / Merge to Main Window** (or click **↙** on any tab/tile header) to move all sessions from the current window back to the main window.

---

## 5. Keyboard Reference

### Standard 3270 Keys

| Function | Default Key |
|---|---|
| **Enter** | Enter / Return |
| **Clear** | Escape |
| **PF1 – PF12** | F1 – F12 |
| **PF13 – PF24** | Shift+F1 – Shift+F12 |
| **Tab** | Tab |
| **Back Tab** | Shift+Tab |
| **Insert** | Insert |
| **Erase to End of Field** | End |
| **Backspace** | Backspace |
| **Cursor movement** | Arrow keys |
| **Home** | Home (moves cursor to position 0,0) |

### Emulator Shortcuts

| Shortcut | Action |
|---|---|
| `⌘C` / `Ctrl+C` | Copy selection |
| `⌘V` / `Ctrl+V` | Paste |
| `⌘A` / `Ctrl+A` | Select all |
| `⌘=` / `Ctrl+=` | Increase font size |
| `⌘-` / `Ctrl+-` | Decrease font size |
| `⌘N` / `Ctrl+N` | New connection |
| `⌘W` / `Ctrl+W` | Close current session |
| `⌘Q` / `Ctrl+Q` | Exit |
| `⌘U` / `Ctrl+U` | Upload to host |
| `⌘D` / `Ctrl+D` | Download from host |
| `Ctrl+Shift+D` | Dump raw data stream to log (debug) |

### APL Characters

Cells marked with the APL character set are rendered using the built-in APL symbol table automatically — no special configuration is required.

---

## 6. Keyboard Mapping

Open **Settings → Keyboard Mapping** (or the keyboard toolbar button) to customise which physical keys trigger 3270 functions.

### Tab 1 — Map 3270 Functions

This tab shows every 3270 function organised by group:

| Group | Functions |
|---|---|
| **PF Row 1** | PF1 – PF12 |
| **PF Row 2** | PF13 – PF24 |
| **Control & Attention** | Enter, Clear, PA1, PA2, PA3, Attn, SysReq, Reset |
| **Editing** | Insert, Delete, EraseEOF, DUP, FM (Field Mark) |
| **Navigation** | Tab, BackTab, Newline |

Each button shows the function name and the key currently assigned to it. A **green border** means a custom mapping is active; `—` means the system default is used.

**To remap a function:**
1. Click the function button (e.g. **PA1**)
2. The key-capture dialog opens — press the physical key you want to assign
3. Click **Clear Assignment** to remove a custom mapping and restore the default

### Tab 2 — Translate PC Characters

Remaps individual typed characters. For example, you can make the `^` key (Shift+6) send the `¬` (Not Sign) that EBCDIC hosts expect.

**To add a translation:**
1. Optionally toggle **⇧ Shift** to work with shifted characters
2. Click the key on the keyboard grid — it fills the **When I type:** field
3. Type the target character in **send instead:** — or click **or click here → Pick Symbol…** to browse characters not on your keyboard (including hex code entry)
4. Click **Apply**

**To remove a translation:** Click a mapped key (green border) and click **Clear**, or fill the **When I type:** field and click **Clear**.

**Alt layer:** Toggle **Alt / ⌥** to view and edit mappings for `Alt+key` combinations separately from regular key mappings. These are stored independently and do not interfere with regular character input.

> **Note:** `Ctrl` and `⌘ / Win` are reserved for emulator shortcuts and cannot be remapped to host functions.

---

## 7. Character Translation

Character translation (Tab 2 of Keyboard Mapping) works at the character level, independent of key assignment. It is primarily useful for:

- **UK/European keyboards** where `Shift+3` produces `£` instead of `#`, or `\`` produces characters the host doesn't understand
- **Not Sign (¬)** — the standard EBCDIC logical-not character, which is not present on US or modern keyboards. Map `Shift+6` (`^`) → `¬` using the **Pick Symbol…** palette
- **Broken Bar (¦)** vs **Pipe (|)** — some hosts require `¦` where your keyboard produces `|`

Translations are applied after key mapping and before the character is sent to the host.

---

## 8. Copy, Paste and Selection

- **Click and drag** on the terminal screen to select text. The selection is highlighted.
- `⌘C` / `Ctrl+C` copies the selection to the system clipboard.
- `⌘A` / `Ctrl+A` selects the entire screen.
- `⌘V` / `Ctrl+V` pastes clipboard text into the current field, one character at a time, respecting field protection.

### Ask AI from Selection

Select any text on screen, then press **Enter** (or use **Edit → Ask AI**) to send the selected text directly to the AI assistant as a question. This is useful for asking about error codes, ISPF commands, or JCL snippets visible on screen.

---

## 9. File Transfer

Claude3270 supports IBM's **SENDFILE / IND$FILE** protocol for transferring files to and from TSO and CMS hosts.

### Upload (PC → Host)

1. **File → Upload to Host…** (`⌘U`)
2. Select the local file and enter the host dataset or CMS filename
3. Choose **Text** or **Binary** mode
4. Click **Send** — a progress dialog shows bytes transferred

### Download (Host → PC)

1. **File → Download from Host…** (`⌘D`)
2. Enter the host dataset or CMS filename and select a local destination
3. Choose **Text** or **Binary** mode
4. Click **Receive**

> **Prerequisite:** The host must have IND$FILE (TSO) or SENDFILE (CMS) installed and available on the ISPF command line or CMS prompt.

---

## 10. Display Settings

### Font Size

- **View → Font Size…** or the font toolbar button
- **`⌘=`** / **`Ctrl+=`** — increase
- **`⌘-`** / **`Ctrl+-`** — decrease

In **Tabs mode**, the window resizes to fit the terminal at the new font size. In **Tiles mode**, the font scales to fit the available tile area automatically when the window is resized.

### Color Schemes

**View → Color Scheme…** or the palette toolbar button opens the color scheme picker. Several built-in schemes are available (Green on Black, White on Black, Blue on White, etc.). The selected scheme is saved as the default for new sessions.

---

## 11. Terminal Settings

**Settings → Terminal Settings…** controls per-session display behaviour:

| Setting | Description |
|---|---|
| **Cursor Style** | Block, Underscore, or I-Beam |
| **Cursor Blink** | Enables or disables cursor blinking |
| **Sound** | Enables or disables the terminal bell (host-triggered alarm) |
| **Crosshair** | Draws a crosshair through the cursor position to aid alignment in dense screens |

---

## 12. AI Assistant

The built-in AI assistant can answer questions about mainframe commands, JCL, ISPF, REXX, and other host-related topics, with awareness of what is currently on your screen.

### Opening the Chat

- **Edit → Ask AI**
- The **Ask AI** toolbar button (sparkle icon)
- Select text on screen, then press **Enter** — the selection is sent as the initial question

### Supported AI Providers

Configure your preferred provider in the AI settings panel (accessible from the chat window):

| Provider | Notes |
|---|---|
| **IBM watsonx** | Requires a watsonx.ai API key and project ID |
| **OpenAI** | Requires an OpenAI API key (GPT-4 and compatible models) |
| **xAI Grok** | Requires a Grok API key |
| **Ollama** | Local inference — no API key required; Ollama must be running locally |

Configuration is stored in `~/.tn3270ai`.

### Chat Features

- The assistant has access to the current screen content when you start the chat from a selection or via Enter
- Conversation history is maintained within a session for follow-up questions
- History is saved between launches (`~/.tn3270ai_history`)

---

## 13. Debug Tools

The **Debug** menu provides tools for capturing and analysing TN3270 data streams. These are primarily intended for troubleshooting connection and display problems.

### Enabling Debug Mode

**Debug → Enable Debug Mode** — when active:
- A **green border** appears around the terminal screen
- All inbound and outbound data streams are captured in memory

### Scroll-Back Mode

While debug mode is enabled, pressing the configured scroll-back key (default **PF19**, `Shift+F7`) enters scroll-back mode:
- A **red border** indicates scroll-back mode is active
- **PF19** / `Shift+F7` — scroll backward through captured screens
- **PF20** / `Shift+F8` — scroll forward
- **Arrow keys**, **Home**, **Tab** — move the cursor through the frozen screen for inspection
- **Clear** (Escape by default) — exits scroll-back mode and returns to live mode

> The host does **not** receive any keystrokes while in scroll-back mode.

### Debug Actions

| Action | Description |
|---|---|
| **Clear Debug History** | Discards all captured data streams |
| **Export Debug Log…** | Saves captured streams to a `.txt` file |
| **Copy Data Streams to Clipboard** | Copies all captured streams as formatted text (`⌘Shift+C`) |
| **Save Debug Session…** | Saves the full capture to a `.tn3270` file for later analysis |
| **Load Debug Session…** | Loads a previously saved `.tn3270` capture |
| `Ctrl+Shift+D` | Dumps the raw stream recorder to the application log file |

---

## 14. Saved Files and Configuration

All configuration is stored in the user's home directory (`~/` on macOS/Linux, `%USERPROFILE%\` on Windows):

| File | Contents |
|---|---|
| `~/.tn3270profiles` | Saved connection profiles |
| `~/.tn3270keymap` | Keyboard mappings and character translations |
| `~/.tn3270colors` | Custom colour scheme definitions |
| `~/.tn3270default` | Name of the default colour scheme |
| `~/.tn3270ai` | AI provider configuration and API keys |
| `~/.tn3270ai_history` | AI conversation history |

> **Security note:** `~/.tn3270ai` contains API keys in plain text. Ensure appropriate file permissions are set (`chmod 600 ~/.tn3270ai` on Unix systems).
