***

# Claude3270 Emulator - Quick Start Guide

Follow these steps to build the emulator from source and enable the AI Assistant features.

### Prerequisites
*   **Java JDK 11 or higher** installed (`java -version` to check).
*   **Git** installed.

---

### 1. Get the Code
Clone the repository and navigate to the source directory.

```bash
git clone https://github.com/artyecock/Claude3270.git
cd Claude3270/src
```

### 2. Build

The easiest way is to run the included build script. It compiles all source, builds the JAR, and produces a platform-appropriate app bundle in one step:

**macOS / Linux:**
```bash
bash compile.sh
```

**Windows (Command Prompt):**
```bat
compile.bat
```

Or manually, if you prefer:

> **Note:** `com/tn3270/**/*.java` does **not** work on macOS (Bash 3.2 has no globstar).
> Use `find` instead — it works on macOS, Linux, and Windows Git Bash.

```bash
find com/tn3270 -name '*.java' | xargs javac -d .
jar cvfm TN3270.jar manifest.txt com
java -jar TN3270.jar
```

See [`build.txt`](build.txt) for DMG, MSI, Linux DEB, and other packaging options.

### 3. Create a Distributable App (optional)

Copy the JAR into the clean input folder (source files are excluded from the bundle):

```bash
cp TN3270.jar jpackage-input/
```

**macOS** — produces `Claude3270.app` (no Xcode or Apple account required):
```bash
jpackage --name "Claude3270" \
  --input jpackage-input \
  --main-jar TN3270.jar \
  --main-class com.tn3270.TN3270Emulator \
  --type app-image \
  --icon jpackage-input/Claude3270.icns
```
After dragging to `/Applications`, clear the quarantine flag once:
```bash
xattr -cr /Applications/Claude3270.app
```

**Windows** (PowerShell) — produces a `Claude3270\` folder:
```powershell
jpackage --name "Claude3270" `
  --input jpackage-input `
  --main-jar TN3270.jar `
  --main-class com.tn3270.TN3270Emulator `
  --type app-image `
  --icon jpackage-input\Claude3270.ico
```

---

### 6. Get an AI API Key
To use the "Ask AI", "Attach Host File", and "Explain Code" features, you need an API key. **OpenAI** is the default provider.

1.  Go to **[platform.openai.com/api-keys](https://platform.openai.com/api-keys)**.
2.  Log in or Sign up.
3.  Click **"Create new secret key"**.
4.  Copy the key string (starts with `sk-...`).

*(Note: You can also use Google Gemini or local Ollama. See `.tn3270ai` comments for details).*

---

### 7. Configure the Emulator
Create a file named `.tn3270ai` (copy the .tn3270ai.sample from the src folder) in your home directory and paste the following configuration. **Replace `YOUR_KEY_HERE` with the key you just copied.**

```properties
# .tn3270ai
# --- AI Provider Settings ---
ai.provider=openai
ai.apiKey=sk-YOUR_KEY_HERE
ai.models=gpt-4o, gpt-4o-mini

# --- RAG / Context Awareness ---
detect.order=cms_rexx, tso_rexx, jcl, asm
detect.cms_rexx.triggers=FILE: EXEC | TEXT:/* REXX */
detect.tso_rexx.triggers=FILE:.EXEC | TEXT:Address TSO
detect.jcl.triggers=TEXT:// JOB | FILE:.JCL

# --- Expert Personas ---
context.cms_rexx.prompt=You are a z/VM CMS REXX expert. Use 'Address CMS'.
context.tso_rexx.prompt=You are a z/OS TSO/E REXX expert. Handle TSO/ISPF services.
context.jcl.prompt=You are a z/OS JCL expert. Validate JOB cards and DD statements.
```

---

### 8. Run the Emulator
Launch the application.

```bash
java -jar TN3270.jar
```

### 9. Try the "Magic" Features
1.  **Connect** to your mainframe (TSO or CMS).
2.  Use the mouse to select an error message on the screen, and right click to open the AI Chat window.
    -or-
    **Open the AI Chat** (`View` -> `Show Keyboard/AI` or `Edit` -> `Ask AI`), or select the "Ask AI" icon from the ribbon bar.
3.  **Attach a File:** Click the **Attach Host File** button in the AI window.
    *   Enter a dataset name (e.g., `USER.SOURCE(MYPROG)`).
    *   The emulator will auto-detect the OS, download the code, check for binary garbage, and feed it to the AI.
4.  **Save Code:** Ask the AI to write a REXX script. Click the **Save to Host** button inside the AI's response bubble to upload it directly to the mainframe.

---

### File Transfer — Host Type Detection

The file transfer dialog (`Edit` → `IND$FILE Transfer`) automatically routes to the right transfer method based on what you type in the **Host File** field — no need to change any settings:

| What you type | Detected as | Transfer method |
|---|---|---|
| `USER.DATA.PDS(MEMBER)` | z/OS TSO | Standard IND$FILE |
| `PROFILE EXEC A` | z/VM CMS | Standard IND$FILE |
| `/home/user/script.sh` | zLinux | Console Base64 transfer |
| `./myfile.txt` | zLinux | Console Base64 transfer |

#### zLinux 3215 Console Transfer

When a Linux-style path is detected, the emulator bypasses IND$FILE entirely and uses a **clientless shell-based protocol** that works over the 3215 console without any agent software on the guest:

**Upload (clipboard → Linux file):**
1. The emulator sends a small POSIX shell `rx()` function to the console
2. Data is Base64-encoded (URL-safe variant to avoid EBCDIC translation issues) and sent in 76-character chunks
3. Each chunk is acknowledged by the guest (`ACK`*n*) before the next is sent
4. After all chunks arrive, the emulator sends a decode pipeline: `cat file.b64 | tr '_-' '/+' | base64 -d > targetfile`

**Download (Linux file → clipboard):**
1. The emulator sends `base64 -w 76 filename | tr '/+' '_-' > tmp` to encode the file
2. A shell script splits the encoded file into 10-line chunks and sends them one at a time, waiting for `ACK` between each
3. The emulator screen-scrapes each chunk from the 3215 console display, reassembles the Base64, and decodes to bytes

**Requirements on the guest:**
- A POSIX shell (`sh`, `bash`, `dash`, or BusyBox)
- `base64`, `split`, `cat`, `tr`, `rm` (all present in any standard Linux distribution)
- The 3215 console session must be at a shell prompt before initiating a transfer
