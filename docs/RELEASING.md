# Release preparation

This guide is for maintainers. The current launcher supports signed base game downloads and signed incremental game updates.

## Channels

| Channel | Repository | Release eligibility |
| --- | --- | --- |
| Stable | [Main project](https://github.com/hocusyourpocus/2009Scape-Living-World) | Published, non-prerelease releases |
| Testing | [Testing](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing) | Published releases, including prereleases |

Keep these names and repository addresses compatible with installed launchers. Stable is the default for new launcher configurations. The optional separate Downloads repository is not required for this release plan.

## Before publishing

- [ ] Choose the exact approved game, client and launcher builds. Record version identifiers, compatible starting builds, SHA-256 checksums and the change summary.
- [ ] Verify distribution permissions and applicable license and attribution requirements for every component, including third-party and upstream assets, before making it public.
- [ ] Prepare the package from a clean working installation. Keep credentials, account records, private settings, saves, live economy state, raw logs and personal information out of both release assets and Git commits.
- [ ] Run the regression tests, test an upgrade from an existing world, and test the full installation on a separate clean Windows x64 PC. Verify game startup, tutorial arrival, saving, logout, quitting, relaunch, screenshot/reporting controls and recoverable world deletion.
- [ ] Test a public download with a blank token. Verify that invalid signatures, mismatched versions and corrupt downloads are rejected. Check recovery after interrupted downloads.
- [ ] Update the client and server code in [source](../source/README.md) to match the release and run `source/verify.py` against it. Update the hashes in that script first.
- [ ] Prepare the release notes and source companion. The Windows installer is not presently code-signed, so disclose that clearly.
- [ ] Prepare a draft release with the matching assets. Publish only when the package is approved for the intended audience.

## Launcher 0.2.9 and game V12.9

Keep the [V12.9 Stable release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.9-game-12.9) and its exact tag `lw-0.2.9-game-12.9` intact. The online EXE includes Java 11 and looks up that tag for first-run installation. The three separate signatures cover the base package, launcher and game update. The Windows EXE itself is unsigned.

| Channel | Source | Target |
| --- | --- | --- |
| Stable | Public V12.8, sequence 0 | V12.9, sequence 1 |
| Testing | V12.8 Bot Fixes Testing 1, sequence 1 | [V12.9 Testing 2](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/releases/tag/lw-12.9-v4-r3-testing-2), sequence 2 |

The two channels use the same payload and separate signed manifests. Stable sequence 1 is the next public baseline. Testing sequence 2 is the next preview baseline. Start from the corresponding published game, verify both JAR hashes and advance the correct sequence. Keep older required releases online. Use a launcher version above 0.2.9 and new tags for future updates. The examples below describe the previous release cycle.

## Launcher 0.2.8 revision 2 and game V12.8

Keep [the published release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-r2-game-12.8) and its nine matching files together. The Windows installer looks up the exact stable tag `lw-0.2.8-r2-game-12.8` through the public API. A draft or prerelease cannot serve new profiles.

- `Living-World-Setup-0.2.8-r2-x64.exe` is the single download for players.
- `base.json`, `base.sig` and `game.zip` are the signed base package.
- `Living-World-0.2.8-r2-Sources.zip` includes the launcher, native wrapper, tests and matching Java sources.
- `launcher.json`, `launcher.sig` and `LivingWorldLauncher.jar` are the signed launcher update.
- `SHA256SUMS.txt` identifies the exact files.

Follow BUILD.md and windows/BASE-RELEASE.md in the source archive for future releases. Use a new tag and paired EXE for a new base build. Keep large archives on GitHub Releases and exclude personal worlds, account data and private keys.

Revision 2 uses a separate application folder. Keep the 0.2.7 and both 0.2.8 tagged downloads intact for previously distributed installers. The updater compares three numeric version fields. Future automatic launcher releases must increment this version.

## Game updates

1. Work from two clean builds. Extract the current public game.zip for the baseline. It is V12.9 with Client V4 R3, Stable sequence 1. Build the proposed successor in a separate folder. Never package a player's world.
2. Test the successor, including actual loading, saving, shutdown and relaunch. Review every selected file for redistribution, compatibility, private data and credentials. Keep a UTF-8 list of exact relative paths, one per line using forward slashes. Write plain-text release notes of up to 4,096 characters.
3. Sign on a trusted machine using Python 3.11+ and OpenSSL. The encrypted signing key must match resources/update-public.pem. Keep both private files outside the source and release directories. Omitting --pass-file allows OpenSSL to prompt. This example illustrates a possible future release. Replace NEXT with the new game version.

```sh
python3 packaging/sign-game.py --before clean-12.9 --after clean-NEXT \
  --from 1 --sequence 2 --version NEXT --tag lw-game-NEXT \
  --files files.txt --notes notes.txt --channel Stable \
  --key /private/key.pem --output signed-game
```

4. On the matching repository, use the exact signed tag. Upload manifest.json, manifest.sig and payload.zip to one draft. Verify their checksums, test the signed bundle against disposable saves, then publish together. A branch push alone has no effect on players. Keep the installer link pinned when publishing game-only updates.
5. For public testing use --channel Testing, a dedicated tag and the Testing repository. Sign again with Stable and its proper tag to promote a verified build. Never use a Testing manifest for Stable.

The signature is binary RSA SHA-256 over the exact JSON bytes. A signed schema 2 manifest binds the repository, channel, tag, sequence, allowed starting sequence, version label, notes, client/server hashes, package name and SHA-256, exact file paths and both before/after hashes. Each new sequence must be higher than its baseline. Use --also-from only when the same hashes apply to every extra sequence. Never reuse an update number within a channel. Publish in increasing order. Keep compatible intermediate steps available. The launcher scans up to 300 recent releases per channel and chooses a shortest complete chain. Provide cumulative releases before old steps leave that range.

Allowed replacements are the two game JARs, listed plugin classes and plugin.properties, matching static JSON/XML tables and a complete set of 31 cache members. The only additions are absent plugin files. Save format 1 uses migration none. Unknown formats, conversions, deletes, arbitrary installer scripts and unlisted files are refused. A change requiring save conversion needs a new launcher with a reviewed, separately tested converter before publication. Never distribute character records, economy state, world settings, client preferences or credentials. The JAR compatibility checks do not replace a gameplay regression test.

Before first publication, verify the installation in a local world using Settings → This PC → Advanced → Offline updates → Load local update, then Install verified update. The packaged key is the default. Clear any old offline key override first. Verify rollback and recovery of newer progress with Worlds → Restore a backup. Unattended updates always use the packaged key. Legacy schema 1 files are only for explicitly selected local updates.

## Launcher updates

Compile a new versioned Java 11 launcher JAR with the same public key and runtime inventory. Update the app version in the manifest, installer, launch UI, scripts and tests together. Run the launcher, upgrade and world tests. Sign using a new tag. Replace NEXT with a launcher version above 0.2.9.

```sh
python3 packaging/sign-launcher.py --jar LivingWorldLauncher.jar \
  --tag lw-NEXT-game-12.9 --notes launcher-notes.txt \
  --key /private/key.pem --output signed-launcher
```

Attach launcher.json, launcher.sig and LivingWorldLauncher.jar from this output to a single Stable release with that tag. Keep matching source, notices and checksums available. Never attach a player's data/launcher.json. The manifest binds the exact tag, key, version, JAR digest and size. The installed Windows launcher verifies the download, stages a separate application with its current runtime, checks the runtime and switches the desktop shortcut. The new version is active on the next shortcut launch. Keep the prior app folder for recovery. A new Java runtime, changed signing key or incompatible installer needs a separate verified installer. Launcher 0.2.7 users run the 0.2.9 installer once to enable this feature.

## Release notes checklist

Include the game and launcher versions, supported baseline, installation and rollback steps, a summary of fixes and features, test results and remaining limitations. Link the [Testing tracker](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues) and identify the issues ready for retest. Keep reports open until the corresponding fixes are verified.

Check a fresh Windows profile with no registered world for each release. An upgrade that retains an existing world skips the initial download.
