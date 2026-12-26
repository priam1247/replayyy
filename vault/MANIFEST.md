# vault/ — preserved originals, nothing deleted

Everything in this folder is **byte-for-byte identical** to what was in the repository
before the cleanup. No file content was modified anywhere during the cleanup; files were
only **unpacked**, **renamed** and **moved here**.

The working tree at the repository root is now the clean, unpacked project.
This folder is the archive of what it was made from.

## Layout

| Folder | What it holds |
|---|---|
| `archives/` | The project `.tar.gz` archives. `replay26.tar.gz` is the one that was unpacked into `/replay26`. The rest are redundant: their contents are byte-identical to files already inside `replay26/`. |
| `sandbox-artifacts/` | Archives that are **not project source** — build-tool/sandbox home-directory state that had been committed by accident. Kept here, not deleted. |
| `duplicates/` | Loose files that used to sit at the repository root and duplicated files inside the module. |

## duplicates/ — where each one came from

| Vaulted file | Was | Identical to |
|---|---|---|
| `Easing.kt` | `Easing.kt` | `replay26/src/main/java/app/trosic/ui/replay26/Easing.kt` |
| `Replay26Activity.kt` | `Replay26Activity.kt` | `replay26/.../replay26/Replay26Activity.kt` |
| `Replay26Activity-1.kt` | `Replay26Activity (1).kt` | `same file again — an exact twin` |
| `Replay26Content.kt` | `Replay26Content.kt` | `replay26/.../replay26/Replay26Content.kt` |
| `Replay26Screen.kt` | `Replay26Screen.kt` | `replay26/.../replay26/Replay26Screen.kt` |
| `build.gradle.library-module.kts` | `build.gradle.kts` | `replay26/build.gradle.kts` |

### The build.gradle.kts swap (important)

Before the cleanup the root held two Gradle files with confusing names:

* root `build.gradle.kts` — was actually the **`:replay26` library module** build file
  (byte-identical to the copy inside `replay26.tar.gz`). It is a duplicate, so it is
  preserved here as `duplicates/build.gradle.library-module.kts`.
* root `build.gradle (1).kts` — was the **real root buildscript** (the `buildscript {}` /
  `plugins {}` block). It had unique content, so it was promoted to the clean name
  `/build.gradle.kts`.

Both files still exist with their original bytes; only their paths changed.

## archives/ — redundancy map

| Archive | Status |
|---|---|
| `replay26.tar.gz` | **Unpacked** into `/replay26` (52 files, verified identical). |
| `kit.tar.gz` | Different gzip bytes, but unpacks to a tree **identical** to `replay26.tar.gz`. Redundant. |
| `scenes.tar.gz`, `scenes-1.tar.gz` | Identical to each other, and identical to `replay26/src/.../scenes/`. Redundant. |
| `render.tar.gz`, `render-1.tar.gz` | Identical to each other, and identical to `replay26/src/.../render/`. Redundant. |
| `player.tar.gz` | Identical to `replay26/src/.../player/`. Redundant. |
| `audio.tar.gz` | Identical to `replay26/src/.../audio/`. Redundant. |
| `share.tar.gz` | Identical to `replay26/src/.../share/`. Redundant. |

`scenes-1.tar.gz` and `render-1.tar.gz` are the former `scenes (1).tar.gz` and
`render (1).tar.gz` — browser-download twins, renamed only.

## sandbox-artifacts/ — not project source

| Archive | Contents |
|---|---|
| `cache.tar.gz` | `.cache/` — pip HTTP cache, matplotlib font list, mesa shader cache, godot cache. |
| `pm2.tar.gz` | `.pm2/` — pm2 logs and pid files. |
| `genspark-tool-cli.tar.gz` | `.genspark-tool-cli/` — a tool cache JSON. |
| `flutter_app.tar.gz` | An **empty** git repo (no commits). Note: its `.git/config` contains a personal name/email and an internal remote URL. |

These were never unpacked into the working tree.

## Checksums

SHA-256 of every file in this vault, so you can confirm nothing was altered:

```
7f061481ff0013d30f4d8453563c992c6988073070fae2c26b5e5a37b3d29a48    archives/audio.tar.gz
d66b10b1adf7e6df26b2aae0cfc67cd7f418e2b59c6f480589a58f819f20c132    archives/kit.tar.gz
67efcd21dca18e4f50ac1c3919bee3a360b3d27dd24324cc42f6427b4232b111    archives/player.tar.gz
5665bd1b10ad371ed5354ad7bef37bf7c18f911d67be7e72de4660c588ea6259    archives/render-1.tar.gz
5665bd1b10ad371ed5354ad7bef37bf7c18f911d67be7e72de4660c588ea6259    archives/render.tar.gz
643b0d731a01c353fc65413cf32142ec4c33d5a7397532a7afa48b672fc863d3    archives/replay26.tar.gz
f03d57e91f43d68a06f226bad8c9ab9bcce62c3b7cd8d0a44d64eaf6d4b9c903    archives/scenes-1.tar.gz
f03d57e91f43d68a06f226bad8c9ab9bcce62c3b7cd8d0a44d64eaf6d4b9c903    archives/scenes.tar.gz
6b3e9f52c3835fc2c63a945e39d31424f878b3eb10a40a11b8be04d072cbcdd1    archives/share.tar.gz
db10e3009bd04a45dd80eddabd5585b1f51c79ecf2cd696ed73f35ce691213e5    duplicates/Easing.kt
9b09defa8bce1d2c90c69627f478f3199084a8966300497a28ec57fa19f5fea4    duplicates/Replay26Activity-1.kt
9b09defa8bce1d2c90c69627f478f3199084a8966300497a28ec57fa19f5fea4    duplicates/Replay26Activity.kt
0b2d8743a2ae5dffcda9a26103b1bee7b1589717fbcf41573072af08c1fd946e    duplicates/Replay26Content.kt
67737fb0180c075144c1407b90867f1922416e5b5702316b0dd302b0a52cb3a2    duplicates/Replay26Screen.kt
3d2ba5192572fdcd47570869d9162243b7bccc9ad5a7972b161adf19230a5f2d    duplicates/build.gradle.library-module.kts
275866c56920e0d81c5a356e4953c2e458c8f9f00f97a5909902b607963809b4    sandbox-artifacts/cache.tar.gz
2de4b3076e97935a59b1e4983225c52bcb04053a9c604fd38c5d66c1cb0e4c3a    sandbox-artifacts/flutter_app.tar.gz
7ed9a2e0b68d1c03f765483b2067a1f32d1b106155ad55220ed6ba5ce6b8b7ab    sandbox-artifacts/genspark-tool-cli.tar.gz
e5f1804e5d4e8b46eb249b326058a1f8bed7915c73e9c16565df475046406d7c    sandbox-artifacts/pm2.tar.gz
```
