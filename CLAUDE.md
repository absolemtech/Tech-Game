# Claude Code Game Studios -- Game Studio Agent Architecture

Indie game development managed through 49 coordinated Claude Code subagents.
Each agent owns a specific domain, enforcing separation of concerns and quality.

## Technology Stack

- **Engine**: None — native Android app (Jetpack Compose UI). See ADR-001.
- **Language**: Kotlin 2.2 (Jetpack Compose, Material 3)
- **Version Control**: Git with trunk-based development
- **Build System**: Gradle 9.6 + AGP 9.1 (toolchain portable en `tools/`: JDK 21, Android SDK 36)
- **Asset Pipeline**: Android resources (vector drawables, Compose)

> **Project code lives in `game-android/`.** Build:
> `JAVA_HOME=tools/jdk-21 tools/gradle-9.6.1/bin/gradle.bat -p game-android assembleDebug`

> **Note**: Engine-specialist agents exist for Godot, Unity, and Unreal with
> dedicated sub-specialists. Use the set matching your engine.

## Project Structure

@.claude/docs/directory-structure.md

## Engine Version Reference

@docs/engine-reference/unity/VERSION.md

## Technical Preferences

@.claude/docs/technical-preferences.md

## Coordination Rules

@.claude/docs/coordination-rules.md

## Collaboration Protocol

**User-driven collaboration, not autonomous execution.**
Every task follows: **Question -> Options -> Decision -> Draft -> Approval**

- Agents MUST ask "May I write this to [filepath]?" before using Write/Edit tools
- Agents MUST show drafts or summaries before requesting approval
- Multi-file changes require explicit approval for the full changeset
- No commits without user instruction

See `docs/COLLABORATIVE-DESIGN-PRINCIPLE.md` for full protocol and examples.

> **First session?** If the project has no engine configured and no game concept,
> run `/start` to begin the guided onboarding flow.

## Coding Standards

@.claude/docs/coding-standards.md

## Context Management

@.claude/docs/context-management.md
