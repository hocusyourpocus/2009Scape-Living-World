# Release preparation

This guide is for maintainers. The current launcher supports signed base game downloads and signed incremental game updates. Repository cleanup does not itself publish a build.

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
- [ ] Prepare the release notes and source companion. The Windows installer is not presently code-signed, so disclose that clearly.
- [ ] Prepare a draft release with the matching assets. Publish only when the package is approved for the intended audience.

## Initial launcher release

Use GitHub Releases for installer archives and large source companion archives. Keep the repository's main branch focused on source, documentation and small support files.

The current prepared launcher files use the following names:

- `Living-World-Launcher-V0.2.5-Windows-x64.zip`
- `Living-World-0.2.5-Sources.zip`

These names are recorded for release preparation. They are not published download links or a promise that this version is the final public build.

## Full game download

Use the matching output of `Create-Game-Installer.cmd` in GitHub download mode, with the main project selected as the Stable destination. Its publishing guide identifies the paired downloader ZIP and three base release files.

Attach `base.json`, `base.sig` and `game.zip` to the same published, eligible release. Distribute its matching `Living-World-Download-Setup.zip` along with its source companion. A builder run generates its own verification key. Replacing a base package using another build requires distributing the matching new installer.

You may also prepare the `Living-World-Full-Setup.zip` offline variant separately. Review all contents before sharing. The base-game builder does not publish or create a GitHub release.

## Incremental game updates

An update release requires a signed `manifest.json`, its detached binary signature `manifest.sig`, and the exact payload ZIP named in the manifest. Follow the `RELEASE-PROTOCOL.md` companion supplied with the launcher.

Use the correct channel and repository in the manifest, a monotonically increasing sequence across channels, SHA-256 checksums for the payload and each old/new file, and a protected signing key. Do not publish the private key. Distribute the trusted public key through an independently authenticated channel.

Protocol 1 supports eligible game JAR replacements and explicitly listed plugin files. It does not cover arbitrary migrations, changes to saves or automatic self-updates of the launcher.

Historical ZIP patches in `patches/` are retained for reference. Their existence on a branch does not make them eligible for the launcher's updater.

## Release notes checklist

Include the game and launcher versions, supported baseline, installation and rollback steps, a summary of fixes and features, test results and remaining limitations. Link the [Testing tracker](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues) and identify the issues ready for retest. Keep reports open until the corresponding fixes are verified.

The first public package, signing configuration and clean-machine download remain separate work to complete.
