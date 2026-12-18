<p align="center">
  <img src="design/logo/marca.svg" alt="Cachalote — a faceted sperm whale" width="360">
</p>

<h1 align="center">Cachalote</h1>

<p align="center">
  <strong>The DeepSeek Harness running inside an Android phone.</strong><br>
  A native app that speaks the engine's protocol, approvals on the phone, and three possible
  engines — root, Shizuku or inside the app itself.
</p>

<p align="center">
  <a href="https://github.com/ricardojrgpimentel/cachalote/actions/workflows/ci.yml"><img src="https://github.com/ricardojrgpimentel/cachalote/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-38efc2" alt="MIT licence"></a>
  <img src="https://img.shields.io/badge/Android-arm64-38efc2" alt="Android arm64">
</p>

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/readme/chat-list.png" alt="Chat list" width="250"><br><sub>Conversations, filters and search</sub></td>
    <td align="center"><img src="docs/screenshots/readme/conversation.png" alt="A conversation" width="250"><br><sub>A real turn: thoughts, a <code>bash</code> call, the answer</sub></td>
    <td align="center"><img src="docs/screenshots/readme/settings.png" alt="Settings" width="250"><br><sub>Settings</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/readme/engine.png" alt="Engine" width="250"><br><sub>The engine: stop, restart, switch mode</sub></td>
    <td align="center"><img src="docs/screenshots/readme/virtual-screen.png" alt="Virtual screen" width="250"><br><sub>A virtual screen for the agent</sub></td>
    <td></td>
  </tr>
</table>

> **Status:** working and verified on a **Samsung Galaxy S10+ (LineageOS 23.2 / Android 16)** in
> all three modes, with the automated checks running in whichever mode the app is in.
> The full plan is in [`PLANO.md`](PLANO.md), what has been verified (with evidence) in
> [`STATUS.md`](STATUS.md), and the **clean-install run in all three modes** (root, Shizuku and
> embedded, setup wizard start to finish) in [`READINESS.md`](READINESS.md).
> Those working notes are in Portuguese.

- **Just want to use the app?** [`docs/HOW-TO-USE.md`](docs/HOW-TO-USE.md) (English) ·
  [`docs/COMO-USAR.md`](docs/COMO-USAR.md) (European Portuguese).
- **How is it built?** [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md) — the pieces, the three
  engines, the channels, the secrets and what does (and does not) restrain the agent.
- **Security:** how to report a vulnerability and the security model are in
  [`SECURITY.md`](SECURITY.md).

The rest of this README is for people who want to understand or change the code.

## What it does

An Android app that runs the [DeepSeek Harness](https://www.npmjs.com/package/@deepseek-ai/dsh)
(DSH) *on the phone*, no computer required:

- **Native chat** (Jetpack Compose) over the engine's ACP protocol — streamed text, thinking and
  tool calls; pick the model and the reasoning effort.
- **Approvals on the phone:** when the agent wants to touch something outside the allowed areas,
  a sheet pops up so you can allow or refuse it.
- **Android capabilities** handed to the agent by our own kernel plugin: notifications, seeing the
  screen, tapping, typing, keys and screenshots — through an accessibility service.
- **Virtual screen** (re-implemented with AOSP APIs, no LGPL code): a second screen where the agent
  opens apps, looks and taps **without touching your screen** — with a live preview in the app. It
  does not need the accessibility service.
- **Provider key entered in the app**, never copied from anywhere else.
- **Stop everything**, and a start-on-boot switch: the engine runs outside the app, and you can turn
  it off from the Engine screen or from a notification ("Stop the engine"), even with the app closed.
- **Turn telemetry:** at the end of every turn the chat shows the steps, the tools and the time it
  took; the **Summary** tab keeps the last six. It comes from the session log (the protocol does not
  send it).
- **Search across conversations** (title and preview, accent-insensitive) and **third-party
  licences** with the full texts.
- **Three engines, one switch** — and the Engine screen explains each one: root, Shizuku or
  embedded.

## Three engines, one switch

| Engine | Where it runs | The agent's `bash` runs as | Starts on boot | For whom |
|---|---|---|---|---|
| **root** | daemon in `/data/adb/cachalote` | root, **with a path guard + approval** | ✅ Magisk `service.d` | rooted phones |
| **Shizuku** | daemon in `/data/local/tmp/cachalote` | Shizuku's uid (0 or 2000) | ❌ | no root, with Shizuku |
| **embedded** | inside the app (`libnode.so` + extracted kernel) | the app's uid — Android's sandbox | ✅ with the app | any phone, nothing else installed |

Switch it in **Settings → Engine**. Embedded mode is the safest (the limit is Android's own
sandbox); root mode is the most powerful, and that is where the path guard does the job Android
does not (there is no Landlock on Android, and DSH's `sandboxMode` is declarative only).

## Security, without overpromising

- In root mode the engine is **not** confined by Android. What it has is (a) an allow-list of
  capabilities, (b) a **path guard** on `bash` that asks for approval on the phone for anything
  outside the allowed areas, (c) an audit log, and (d) allowed areas you configure in the app.
  It is all described in [`STATUS.md`](STATUS.md) §12 and §16.
- The provider key is written with mode `600` by the daemon and never goes through `argv`.
- No secrets in the repository (`.env`, `.credentials.yaml` and keystores are in `.gitignore`).

## Layout

```
app/                 Android app (Kotlin + Compose): ACP client, embedded engine, capabilities
daemon/              Node daemon that supervises the engine (root or Shizuku) + `cachalote` CLI
kernel-plugins/      kernel plugin that exposes Android capabilities to the agent
tools/               pipeline: extract the kernel, apply patches, package, install, test
config/              patch layer for the DSH profile (what is switched on/off in the engine)
design/              design system: theme, fonts, logo and the reference screens
docs/                Android knowledge base (88 pitfalls), how-to guides and screenshots
PLANO.md / STATUS.md plan, decisions, risks and what is verified (with evidence)
```

## Getting started

From a clone to **daemon running + app installed** in one command:

```sh
./tools/bootstrap.sh                 # root (Magisk)
./tools/bootstrap.sh --shizuku       # no root: daemon in /data/local/tmp via Shizuku
./tools/bootstrap.sh --dry-run       # only print the plan
./tools/bootstrap.sh --skip-app      # engine/daemon only
```

The bootstrap checks the prerequisites, installs the kernel from **npm** (`@deepseek-ai/dsh`),
fetches the **arm64/bionic** Node runtime from the [Termux](https://termux.dev) packages (the
official Linux binaries are glibc and do not run on Android), applies our patches, installs the
daemon and builds/installs the app.

Then:

```sh
./daemon/set-key.sh --verify              # provider key (never in argv or shell history)
./tools/app-ui-test.sh                    # 9 steps: daemon, token, key, chat
./tools/app-capabilities-test.sh --full   # Android capabilities + real interaction + the agent SEEING the screen
./tools/plugin-schema-test.sh             # no phone needed: does the kernel plugin load? (regression)
```

These tests are repeatable and protect your key: they back up and restore the `.env`.

### End-to-end tests, on a phone connected over USB

`tools/app-e2e-test.sh` runs four real user journeys through `uiautomator` + `adb`:

```sh
./tools/app-e2e-test.sh --list            # the scenarios and what they need
./tools/app-e2e-test.sh                   # all of them (about 10–12 minutes)
./tools/app-e2e-test.sh --only conversa   # just one; also accepts conversa,aprovacao
./tools/app-e2e-test.sh --only navegacao,motor   # without spending model tokens
```

| Scenario | What it proves | Needs |
|---|---|---|
| `navegacao` | cold start, the three tabs, the nine Settings sections (there and back) and search | the app installed and already set up |
| `conversa` | a real turn, telemetry, preview and count in the list, search, the queue, survives a force-stop and gets deleted | key + network |
| `aprovacao` | the path guard: refusing does not create the file, allowing does (both sheets), and it lands in the log | key + network + root |
| `motor` | restart, stop and start the engine from the UI, with the app reconnecting | root |

Scenarios that need a key are **skipped** (not failed) when there is none. The run snapshots the
conversations first and deletes only the ones it created; it does not touch the key, the mode, the
capabilities or start-on-boot. The cold start's `force-stop` turns off the accessibility service —
in root and Shizuku modes the app turns it back on by itself; in embedded mode it warns you and
offers a **Turn on** button (the banner can be dismissed) in Settings → Accessibility.

### E2E without AI, against a fake daemon

`tools/mock-e2e-test.sh` walks through the chat, a tool call, an approval (refuse and allow), the
queue running, an error, the effort picker, history, deleting and the virtual screen **with no key,
network or model**: a fake ACP daemon ([`tools/mock-acp-daemon.cjs`](tools/mock-acp-daemon.cjs))
runs on the computer and reaches the emulator through `adb reverse`.

```sh
./tools/mock-e2e-test.sh --device emulator-5554
./tools/onboarding-e2e-test.sh --device emulator-5554   # first launch, 7 steps
node tools/mock-acp-test.cjs          # only the mock's contract; runs in CI
```

It needs an **emulator** with the **debug** APK (the run writes the app's preferences to point it at
the mock and restores them at the end, so it never touches the phone). `mock-acp-test.cjs` runs in
CI and makes sure the daemon contract does not break without a device.

`plugin-schema-test.sh` exists for a concrete reason: a `{}` without a `type` in a tool schema makes
the kernel reject the **whole** plugin, and the agent is left without a single `android_*` tool —
silently, with one `warning` in the log. It catches that before it reaches the phone. See
[`STATUS.md`](STATUS.md) §21 and [`docs/knowledge-android.md`](docs/knowledge-android.md) #82.

### No-root mode (embedded)

```sh
node tools/patch-android.cjs --tree .work/f0/kernel
./tools/prepare-embed.sh                       # runtime + libs for the APK (they ship in the APK)
./tools/prepare-kernel-zip.sh --push           # development: push the kernel over adb
# or, for distribution (a light APK; the kernel is downloaded and checked against its sha256):
./tools/publish-kernel.sh --repo <owner>/<public-repo>
```

Without the kernel in the APK, the app downloads it the first time embedded mode is used — there
is a **Download kernel** button and a field for your own kernel URL in **Settings → Engine**.

## Design

The look follows a design made in Google Stitch: the screens, the theme tokens and the fonts live in
[`design/`](design/), and [`tools/design-to-compose.py`](tools/design-to-compose.py) turns the theme
into the app's `Tema.kt`. The logo is in [`design/logo/`](design/logo/).

## Credits and licences

- [DeepSeek Harness](https://www.npmjs.com/package/@deepseek-ai/dsh) — the engine.
- [woaiys3/deepseek-harness-android-app](https://github.com/woaiys3/deepseek-harness-android-app)
  (MIT) — reference project whose **Android knowledge base** we used; its overlay targets an older
  kernel version and is not used.
- Node.js, [Termux](https://termux.dev) (arm64 runtime), [Shizuku](https://shizuku.rikka.app)
  (RikkaApps), AndroidX/Jetpack Compose.
- **No LGPL code** (Operit's virtual display was left out) — see
  [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md), which also covers the bundled fonts.

Cachalote is MIT — see [`LICENSE`](LICENSE).
