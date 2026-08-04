# CloudStream Web (Unofficial Client)

**CloudStream Web** is a self-hosted web client for [CloudStream 3](https://github.com/recloudstream/cloudstream) plugins — a Vite/React frontend backed by a Kotlin/Ktor server that runs `.cs3` Dalvik plugins on the JVM (no Android emulator) and serves playback straight to any browser on your LAN.

This repo is a standalone extraction of the "Modern Web Client" from [cloudstream-desktop-unofficial](https://github.com/SusyBegula/cloudstream-desktop-unofficial) — same server/frontend code, but buildable and runnable entirely on its own, without the Compose Desktop app or its dependencies.

---

## 🚀 Key Features

- **Browser-native playback**: HLS/DASH via `hls.js`/`dash.js`, with automatic proxying so the browser never needs custom auth headers a provider requires.
- **Server-side HEVC/H.265 transcoding**: browsers can't decode HEVC (Chromium ships no decoder at all on Linux) — the server detects incompatible tracks via `ffprobe` and transparently transcodes just what's needed via `ffmpeg`, preferring hardware encoders (VAAPI → NVENC → QSV, tested at runtime) with a software `libx264` fallback.
- **Instant full-length seeking** on transcoded streams: the real duration is known upfront, and seeking past what's been transcoded so far restarts the encode from that point instead of stalling.
- **Continue Watching**: the details page resumes exactly where you left off (or advances to the next episode once one's finished), with per-episode progress bars and thumbnails.
- **Remembered source per title**: pick a preferred stream source once and it's reused for every episode of that show, falling back automatically if that source isn't available for a given episode.
- **Plugin repository management, bookmarks, and watch history**, all persisted server-side (`~/.local/share/CloudStreamDesktop` on Linux) so they survive across devices hitting the same server.

---

## 🛠 Architecture Overview

```text
cloudstream-web-unofficial/
├── android-reference/       # Submodule: upstream CloudStream Android core (only :library is used)
├── android-stubs/           # Mocked Android APIs (Context, Log, Uri, Intent) for plain JVM
├── common/                  # Shared data models, storage utilities (bookmarks/history/preferences), logging
├── api-models/              # Kotlin Multiplatform DTOs shared between server and (any) client
├── player-abstraction/      # Stream proxying, header injection, and the ffmpeg transcode pipeline
├── plugin-runtime/          # Runtime dex2jar converter & PluginSecurityVerifier (ASM analyzer)
├── server-app/               # Ktor HTTP API + WebSocket + embedded stream proxy
│   └── src/main/kotlin/com/lagradost/webclient/server/
│       ├── Main.kt          # Entry point — wires up all routes on one Netty engine
│       ├── init/            # Startup bootstrap (network, plugins)
│       └── routes/          # /api/* route handlers (providers, search, resolve, history, ...)
└── web-frontend/            # Vite + React + TypeScript UI
    └── src/
        ├── api/              # Typed fetch client for the server's REST/WebSocket API
        ├── screens/          # Home, Details, Player, Library, Extensions
        └── components/       # VideoPlayer (hls.js/dash.js) and shared UI
```

Module dependency graph: `server-app` → `api-models`, `library` (from `android-reference`), `android-stubs`, `plugin-runtime`, `player-abstraction`, `common`. `player-abstraction` and `plugin-runtime` also depend on `library`/`common`/`android-stubs`. `web-frontend` is a standalone Vite project with no Gradle relationship — it just talks to `server-app` over HTTP.

---

## 📦 Building & Running

### Prerequisites
- **JDK 21+**
- **Node.js** (for `web-frontend`)
- **Git** (required for the `android-reference` submodule)
- **ffmpeg** (optional but recommended) — enables automatic HEVC/H.265 transcoding for providers that only offer H.265 streams, which most browsers can't play natively. Install via your system package manager (e.g. `sudo pacman -S ffmpeg`, `sudo apt install ffmpeg`). Without it, HEVC streams will still resolve but won't play in-browser.

### 1. Clone the Repository
Always clone with `--recursive` to fetch the `android-reference` submodule:
```bash
git clone --recursive https://github.com/SusyBegula/cloudstream-web-unofficial.git
cd cloudstream-web-unofficial
```

> [!WARNING]
> **DO NOT download as a ZIP file** from GitHub — ZIP downloads exclude submodules and will cause compilation failures in `:library`.

### 2. Run Locally

**Build the frontend once, then run the server (serves the app at `http://localhost:8080`):**
```bash
cd web-frontend && npm install && npm run build && cd ..
./gradlew :server-app:run
```

**Or, for frontend development with hot module reload:**
```bash
# Terminal 1 (backend):
./gradlew :server-app:run

# Terminal 2 (Vite frontend with HMR at http://localhost:3000):
cd web-frontend && npm run dev
```

### 3. Run Unit Tests
```bash
./gradlew :server-app:test
```

---

## 📜 DMCA Notice & Disclaimer

**This repository acts purely as a blank-slate media player shell.**
The application does not ship with, host, or distribute any plugins, media files, or pre-configured content sources. Everything must be explicitly installed by the user at their own discretion. The developers hold no responsibility or liability for how users utilize this software.

---

## 🙏 Acknowledgements

Acknowledgement to the original **CloudStream** project developers and contributors for their open-source Android codebase and extension architecture.
