# Jarvis Agent

An Android AI agent that controls the phone through the Accessibility Service: you ask in natural language, it reads the screen, decides the next tap or keystroke, and does it.

This repository is the working folder for that project, not a tidy package. The Android source lives in `jarvis-agent/jarvis-agent/`, and its own README (`jarvis-agent/jarvis-agent/README.md`) documents the architecture in detail.

## The problem

Most phone automation needs a desktop, ADB, or a cloud service that sees your screen. Jarvis runs on the device: a Kotlin app with an Accessibility Service that can dump the current UI tree, send gestures, and loop an LLM over the result until the task is done.

## What it does

- **Two-tier actions.** Tier 1 routes the request to a high-level action (open an app, make a call, send an SMS, run a task). Tier 2 is an agent loop for anything longer: dump screen, ask the model for the next atomic action (click text, type, scroll, back), execute, repeat until done.
- **Multi-provider LLM.** OpenRouter, NVIDIA NIM, DeepSeek, OpenAI, or any OpenAI-compatible endpoint, configured with your own key.
- **Voice in and out.** Android STT and TTS.
- **Floating overlay** for a chat bubble over other apps, and **Telegram remote control** so a message can drive the phone.
- **Skill memory** that replays a task sequence that worked before.
- **Safety gate and recovery.** Destructive actions are blocked by default, and failed steps are retried or rolled back.

## Layout

```
jarvis-agent/jarvis-agent/   the Android project (Gradle, Kotlin)
jarvis-agent/docs/           a one-page project site for GitHub Pages
jarvis-agent/download/       built APK (jarvis-agent.apk)
jarvis-agent/private-agent/  the upstream project this was ported from
jarvis-agent/tool-results/   scratch output from the build session
jarvis-agent/worklog.md      what was built and when
```

## Build

```bash
cd jarvis-agent/jarvis-agent
./gradlew assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

## Install

1. Install `jarvis-agent/download/jarvis-agent.apk` (or your own build).
2. Enable the Accessibility Service in Settings > Accessibility > Jarvis Agent.
3. Add an LLM API key for your provider.
4. Talk to it from the overlay or from Telegram.

## What it does not do

- It is not on the Play Store. Accessibility-driven automation of other apps would not pass review as-is.
- It needs broad accessibility permission and your own LLM key, so it is a tool for people who understand what that means.
- It was written in one build session as a native Kotlin port of the upstream project. Treat it as a working experiment, not a maintained release: no test suite, no versioning discipline.
- This repo is a scratch dump as well as a project - do not put secrets in it.
