# Amp UI Wrapper for JetBrains

**Status**: 🚧 Prototype / Work in Progress

A JetBrains plugin attempting to provide better input UX for [Amp](https://ampcode.com) in PyCharm.

## The Problem

PyCharm's terminal (both "Reworked 2025" and "Classic" modes) doesn't support Shift+Enter for newlines when using the Amp CLI. The only workaround is typing `\` + Enter for each newline, which is awkward and fights muscle memory.

## Current Status

**Builds successfully** but **crashes at runtime** due to API compatibility issues. This is a learning project and exploration of possible solutions.

See [RATIONALE.md](RATIONALE.md) for the full story of what we tried and learned.

## What Works

- ✅ Project structure and build setup
- ✅ Gradle configuration for JetBrains plugin development
- ✅ Input UI with proper Shift+Enter support (in theory)

## What Doesn't Work

- ❌ Runtime stability (crashes on load)
- ❌ Direct terminal integration (API doesn't exist in modern PyCharm)
- ❌ Process management (wrong architecture initially)

## Building

```bash
set "JAVA_HOME=C:\Soft\PyCharm 2025.2.3\jbr"
gradlew.bat buildPlugin
```

Output: `build/distributions/amp-jetbrains-0.1.0.zip`

## Recommended Next Steps

1. **For users**: Just use `\` + Enter in the terminal for now, or ask Amp team for better input UI
2. **For developers**: See RATIONALE.md → "Option B: Proper Integration" for the correct architecture
3. **For Amp team**: Consider this a feature request for better multi-line input support

## Lessons Learned

- Amp CLI has powerful `--stream-json` capabilities for programmatic integration
- Cody plugin source is a great reference architecture
- JetBrains terminal API is unstable across versions
- Building plugins is complex but doable

## Files of Interest

- **RATIONALE.md** - Detailed exploration of approaches and learnings
- **build.gradle.kts** - Working Gradle setup for JetBrains plugins
- **src/main/resources/icons/** - Official Amp branding assets

## License

Apache 2.0

## Credits

Built with patience and persistence. Special thanks to the Amp team for building such a hackable tool.
