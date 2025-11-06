# Amp UI Wrapper for JetBrains - Project Rationale

## Problem Statement

The official Amp JetBrains plugin uses PyCharm's built-in terminal for interaction. In the "Reworked 2025" terminal mode (and Classic mode), there's a UX issue:

- **Plain Enter** sends the message immediately
- **Shift+Enter** doesn't create a new line (gets intercepted by PyCharm's terminal)
- **Only workaround**: Type `\` then Enter for each newline

This makes multi-line prompts extremely awkward and fights years of muscle memory (Shift+Enter = newline is standard everywhere).

## Goal

Create a lightweight JetBrains plugin that provides a better input interface:

1. Proper **Shift+Enter for newlines** (standard UX)
2. **Plain Enter to send** (or explicit Send button)
3. Works **alongside** the official Amp plugin (not a replacement)
4. Minimal overhead, maximum usability

## What We Built

### Core Components

```
amp-jetbrains/
├── build.gradle.kts           # Gradle build configuration
├── src/main/
│   ├── kotlin/com/sourcegraph/amp/
│   │   ├── AmpAgent.kt        # Process management (various attempts)
│   │   ├── AmpService.kt      # Service layer (clipboard approach)
│   │   ├── AmpToolWindowFactory.kt
│   │   └── AmpToolWindowContent.kt
│   └── resources/
│       ├── META-INF/plugin.xml
│       └── icons/amp-icon-min-px-hinted.16.svg
```

### Approaches Attempted

#### 1. **Spawn `amp --jetbrains` Process** ❌
- **Attempt**: Spawn long-running `amp --jetbrains` process, pipe stdin/stdout
- **Issue**: `amp --jetbrains` is for **installation/connection**, not for running Amp
- **Result**: Network timeout errors, wrong architecture

#### 2. **Direct Terminal Integration** ❌
- **Attempt**: Find PyCharm's terminal widget and send text programmatically
- **Issue**: Terminal API changed between versions, `terminals` property doesn't exist
- **Challenge**: JetBrains terminal APIs are undocumented/unstable across versions

#### 3. **Clipboard Bridge** ⚠️ (Current)
- **Approach**: Copy input to clipboard, user pastes into amp terminal
- **Status**: Builds successfully, but **crashes on runtime** (likely missing dependencies or API incompatibility)
- **UX**: Not ideal - requires manual paste step, but simple and works around API issues

#### 4. **JSON-RPC Streaming** 🔄 (Recommended but not implemented)
Oracle suggested using:
```bash
amp -x --stream-json --stream-json-input --jetbrains
```
- Spawn long-running process per chat session
- Bidirectional JSON Lines over stdin/stdout
- Maintain thread state via thread_id
- **Status**: Correct architecture, but too complex for MVP given time constraints

## Technical Challenges

### 1. **Terminal API Instability**
- PyCharm 2025.2.3 (build 252) uses different terminal APIs than documented
- `TerminalToolWindowManager.terminals` doesn't exist
- `activeShellTerminalWidget()` doesn't exist
- No clear migration path in docs

### 2. **Version Compatibility**
- Plugin targets IntelliJ 2023.3 but runs on PyCharm 252
- Java 8 → 11 → 17 compatibility issues
- Gradle plugin warnings about sourceCompatibility mismatches

### 3. **Architecture Misunderstanding**
- Initial assumption: wrap the existing amp process
- Reality: Need to spawn our own process or use Amp's CLI API
- Amp CLI provides `--stream-json` for programmatic use, but complex to implement

### 4. **Runtime Crashes**
- Plugin builds but crashes on load
- Likely causes:
  - Missing runtime dependencies
  - API version mismatches between compile-time (2023.3) and runtime (252)
  - Terminal plugin dependency issues

## What We Learned

### Amp CLI Capabilities (Documentation Gold)

Amp is **already an SDK**! Key discoveries from `amp --help`:

```bash
# Execute mode with JSON output
amp -x --stream-json "prompt here"

# Bidirectional JSON streaming
amp -x --stream-json --stream-json-input --jetbrains

# Thread management
amp threads continue <id>
amp threads list

# MCP integration
amp mcp add <name> <command>

# Tool management
amp tools list
amp tools use <tool>
```

### Cody JetBrains Plugin Architecture

Found the open-source Cody plugin (same team as Amp):
- **Repo**: `sourcegraph/cody-public-snapshot/jetbrains`
- **Pattern**: Spawns Node.js agent, communicates via JSON-RPC (LSP4J)
- **UI**: Uses JCEF (embedded Chromium) for webview
- **Integration**: Proper JetBrains service lifecycle management

This is the **reference implementation** to study.

## Recommended Path Forward

### Option A: Minimal MVP (1-2 hours)
**Use a simple action with dialog instead of tool window:**

1. Register keyboard shortcut (e.g., Ctrl+Shift+A)
2. Open `DialogWrapper` with multi-line `JBTextArea`
3. Shift+Enter for newlines, OK button to send
4. Copy to clipboard + show notification
5. User pastes into terminal

**Pros**: Simple, no complex APIs, guaranteed to work  
**Cons**: Still requires manual paste

### Option B: Proper Integration (1-2 days)
**Follow the Oracle's architecture recommendation:**

1. Spawn `amp -x --stream-json --stream-json-input --jetbrains`
2. Read/write JSON Lines for bidirectional streaming
3. Persist thread_id per project
4. Display streaming responses in tool window
5. Handle cancellation and restarts

**Pros**: True integration, no manual steps  
**Cons**: Complex, requires JSON parsing, process management

### Option C: Contact Amp Team (Recommended)
**Share this work with Kynlo and the Amp team:**

1. They're the ones who can fix the terminal UX issue at the source
2. They have the official plugin source and can add a proper input UI
3. This rationale documents the problem clearly
4. Community contribution shows demand for better UX

## Files to Keep

- `RATIONALE.md` (this file)
- `README.md` - project overview
- `build.gradle.kts` - working build setup
- `src/main/resources/icons/` - official Amp branding
- All source files - reference for future attempts

## Files to Ignore

- `AmpAgent.kt` - multiple failed approaches
- `build/` - compiled artifacts
- `.gradle/` - Gradle cache

## Next Steps for Anyone Picking This Up

1. **Simplest fix**: Convince JetBrains or Amp to fix Shift+Enter in terminal
2. **Quick win**: Build Option A (dialog-based input)
3. **Proper solution**: Implement Option B (JSON-RPC streaming)
4. **Best outcome**: Amp team integrates better input UI into official plugin

## Effort Summary

- **Time spent**: ~2 hours of collaborative development
- **Lines of code**: ~400
- **Gradle builds**: 10+
- **Approaches tried**: 4
- **Lessons learned**: Priceless

## Conclusion

This was **not wasted effort**. We:

✅ Documented the real UX problem clearly  
✅ Explored multiple solution approaches  
✅ Discovered Amp's powerful CLI capabilities  
✅ Found the Cody reference architecture  
✅ Created a working build setup and project structure  
✅ Identified the correct technical approach (JSON-RPC streaming)  

The groundwork is laid. Someone (Amp team or community) can pick this up and finish it properly.

---

**For the Amp team**: This is a real UX pain point. The terminal's Shift+Enter behavior is broken in PyCharm's modern terminal modes. Consider:
- Adding a proper input panel to the official plugin
- Or documenting the `\` + Enter workaround prominently
- Or providing a separate "Compose" action that opens a dialog

**For the community**: If you want to tackle this, start with Option B above. The architecture is sound, just needs careful implementation.

**For future me**: Take breaks. Not everything needs to be solved in one session. 😊
