<p align="center">
  <img src="icon.png" width="96" alt="Claude3270 icon"/>
</p>

<h1 align="center">Claude3270</h1>
<p align="center">
  A modern, open-source TN3270 / TN3270E terminal emulator written in Java,<br/>
  with an integrated AI assistant, multi-session tile view, and IND$FILE clipboard transfer.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-11%2B-blue?logo=java" alt="Java 11+"/>
  <img src="https://img.shields.io/badge/platform-macOS%20%7C%20Windows%20%7C%20Linux-lightgrey" alt="Platform"/>
  <img src="https://img.shields.io/badge/license-Open%20Source-green" alt="License"/>
  <img src="https://img.shields.io/badge/protocol-TN3270E-orange" alt="TN3270E"/>
</p>

---

![Claude3270 dual-session tile view — 3279-3 (left) and 3290 amber (right) connected to z/VM](screenshot.jpg)

---

## Features

### Terminal Emulation
- **TN3270E** protocol with full RFC 2355 negotiation — BIND-IMAGE, RESPONSES, SCS-CTL-CODES functions
- **TLS / SSL** connections supported out of the box
- Models: **3278-2, 3278-3, 3278-4, 3278-5, 3279-2, 3279-3, 3290** (62x160 / DYNAMIC)
- 3270 extended attributes: color, highlighting, character set (including APL `0xF1`)
- Correct **EAU**, **WCC Reset**, **PT wrap-around**, **insert mode** boundary handling per GA23-0059
- **Multi-session tile view** — open multiple independent sessions in one window

### File Transfer
- **IND$FILE upload and download** — transfer directly to/from the **clipboard** (no intermediate local file needed)
- Works with z/OS TSO and z/VM CMS using the standard IND$FILE protocol
- **zLinux 3215 console transfer** — clientless upload/download to a zLinux guest running in 3215 console mode; no IND$FILE agent required on the guest; uses a Base64 + ACK flow-control shell protocol driven entirely from the emulator
- Auto-detects host type from the filename in the transfer dialog: TSO datasets (`USER.DATA.PDS(MEMBER)`), CMS files (`PROFILE EXEC A`), and Linux paths (`/home/user/file` or `./script.sh`) are routed automatically to the correct transfer method

### AI Assistant
- **Inline AI chat panel** — ask questions about what's on the screen without leaving the emulator
- **Context-aware expert personas** — automatically detects CMS REXX, TSO REXX, JCL, Assembler from screen content and switches AI persona accordingly
- **Attach Host File** — downloads a dataset or CMS file and feeds it directly to the AI
- **Save to Host** — upload an AI-generated file straight back to the mainframe from the response bubble
- Supports **OpenAI** (GPT-4o), **xAI Grok**, **Google Gemini**, **Ollama** (local), and **IBM watsonx**

### UI & UX
- Ribbon toolbar with one-click access to common functions
- Programmable function key bar (F1–F24, PA1–PA3, Clear, Reset, etc.)
- Multiple color schemes — green, white, amber, Solarized, and more; per-model defaults (3290 defaults to amber)
- Right-click context menu: **Ask AI**, **Copy**, **Paste**, **IND$FILE** without leaving the keyboard
- Font size adjustment live during session
- **Data stream debugger** and scroll-back session recorder
- Click "grid" symbol in the session tab to gather all sessions into a "tiled view"
- Double-click a tab to "tear off" a session into its own window, click "down slanted arrow" in the session tab to re-integrate session into tile view
- On MacOS, use Command + (plus) and Command - (minus) to grow/shrink window
- On Windows, use Cntrl + and Cntrl -
- Debug mode enables Page Scrolling (forward and reverse) using PF19/PF20; much like PF7/PF8, but for entire session (useful for z/Linux 3215 consoles)

### Supported Hosts
Tested and working with:
- **IBM z/OS** — TSO, ISPF, VTAM applications
- **IBM z/VM** — CMS, XEDIT, CP console
- **IBM OSA ICC** (Integrated Console Controller) consoles
- **zLinux** — guests connected via z/VM 3215 console (file transfer only)

---

## Quick Start

### Prerequisites
- **Java JDK 11 or higher** — `java -version` to check
- **Git**

### 1. Clone
```bash
git clone https://github.com/artyecock/Claude3270.git
cd Claude3270/src
```

### 2. Compile, Build, and Package

The quickest path is the provided build script — it compiles, builds the JAR, and produces a platform-appropriate app bundle in one step:

**macOS / Linux:**
```bash
bash compile.sh
```

**Windows (Command Prompt):**
```bat
compile.bat
```

Or manually:
```bash
find com/tn3270 -name '*.java' | xargs javac -d .
jar cvfm TN3270.jar manifest.txt com
java -jar TN3270.jar
```

See [`src/build.txt`](src/build.txt) for DMG, MSI, Linux DEB, and other packaging options.

### 3. Connect
1. Enter a hostname and port in the connection bar (default port **23** for Telnet, **992** for TLS)
2. Select your terminal model (3278-2 is the most compatible default)
3. Press **Connect**

---

## AI Setup (optional)

Create `~/.tn3270ai` (copy `.tn3270ai.sample` from `src/`) and add your API key:

```properties
ai.provider=openai
ai.apiKey=sk-YOUR_KEY_HERE
ai.models=gpt-4o, gpt-4o-mini
```

For local/offline use with Ollama:
```properties
ai.provider=ollama
ai.ollamaUrl=http://localhost:11434
ai.models=llama3, mistral
```

For IBM watsonx:
```properties
ai.provider=watsonx
ai.apiKey=YOUR_IAM_KEY
ai.watsonxProjectId=YOUR_PROJECT_ID
```

See `.tn3270ai.sample` for the full list of options including host-type detection triggers and expert persona prompts.

---

## Building a Distributable App

```bash
cp TN3270.jar jpackage-input/
```

**macOS** (no Xcode required):
```bash
jpackage --name "Claude3270" \
  --input jpackage-input \
  --main-jar TN3270.jar \
  --main-class com.tn3270.TN3270Emulator \
  --type app-image \
  --icon jpackage-input/Claude3270.icns
# Then: xattr -cr /Applications/Claude3270.app
```

**Windows** (PowerShell):
```powershell
jpackage --name "Claude3270" `
  --input jpackage-input `
  --main-jar TN3270.jar `
  --main-class com.tn3270.TN3270Emulator `
  --type app-image `
  --icon jpackage-input\Claude3270.ico
```

See [`src/build.txt`](src/build.txt) for DMG, MSI, and Linux DEB instructions.

---

## Project Background

When my favorite commercial TN3270 emulator stopped working for several of my target hosts, I
started looking for a macOS replacement. Finding nothing that quite fit, I began a conversation
with Claude.ai to explore whether a usable emulator could be built quickly in Java.

I had background knowledge of 3270 data streams from writing Assembler implementations almost
45 years ago. Claude.ai was able to translate those Assembler routines — particularly the
underdocumented IND$FILE file transfer protocol — into Java, and to interpret the logic well
enough to produce a working implementation.

The development became a multi-AI collaboration:
- **Claude** — primary architecture and protocol implementation; translated 45-year-old Assembler
- **ChatGPT** — tcpdump analysis and protocol troubleshooting
- **Google Gemini** — UI polish and layout
- **IBM Bob** — protocol conformance (GA23-0059), code cleanup, and documentation

The project eventually grew beyond its original scope and became material for a **VM Workshop presentation** on AI-assisted mainframe development.

---

## Acknowledgements

- Protocol references: IBM GA23-0059 *3270 Data Stream Programmer's Reference*, RFC 2355 (*TN3270E*)
- IND$FILE protocol reverse-engineered from my Assembler implementation for RXLDEV written c. 1980

---

*Arty Ecock — November 2025*
