# Virus scan results

The files attached to Living World releases were scanned on 28 December 2026 (UTC). Results for [Game 12.13](#game-1213), [12.12](#game-1212), [12.11](#game-1211) and [12.10](#game-1210) come first, followed by the six earlier releases.

- **Game 12.13:** no VirusTotal engine flagged the game update, launcher file, fast-forward tool or source files. 8 of 70 engines flagged the 0.2.11 setup EXE, including Microsoft.
- **Game 12.12:** no VirusTotal engine flagged any of the six files. Microsoft Defender on a Windows PC found nothing.
- **Optional fast-forward EXE for 12.12:** 2 of 69 VirusTotal engines flagged it, including Microsoft. Microsoft Defender on a Windows PC found nothing. See [the details](#fast-forward-exe-for-1212).
- **Game 12.11:** no VirusTotal engine flagged any of the six files. Microsoft Defender on a Windows PC found nothing.
- **Game 12.10:** 6 of 57 VirusTotal engines flagged the 0.2.10 setup EXE. None flagged the game update.
- **Earlier releases, ClamAV:** no detections in any of the 44 files.
- **Earlier releases, VirusTotal:** 5 to 8 engines flagged each of the four setup EXEs. One engine flagged the Testing 1 update. None flagged the game downloads. **We believe the setup EXE detections are false positives.** See [the reasons](#why-we-believe-these-are-false-positives) and [VirusTotal results](#virustotal-results).

No scan can guarantee that a file is safe. Use the steps below to check your own download.

## Check your download

1. Get the SHA-256 of the file you downloaded. Change the file name if yours is different.

   ```powershell
   Get-FileHash -Algorithm SHA256 -LiteralPath .\Living-World-Setup-0.2.9-x64.exe
   ```

2. Compare it with the value in the tables below. If they differ, delete the file and download it again from the release page.
3. Right-click the file in Windows and choose **Scan with Microsoft Defender**.

The setup EXEs are unsigned, so Windows may show an unknown publisher warning. Your antivirus may also warn you about them or block them. If you are not comfortable running the file, please don't turn off your antivirus to install it. Please [report any detection](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/issues/new/choose) with the product name, the detection name and the file's SHA-256.

## VirusTotal results

Each link opens the public report. Counts cover the engines that gave a verdict. Engines that timed out, failed or don't support the file type are left out. Reports can change when files are scanned again.

### Game 12.13

These files are in the [12.13 release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.13), which includes Launcher 0.2.11.

| File | What it is | Flagged by | SHA-256 |
| --- | --- | --- | --- |
| [payload.zip](https://www.virustotal.com/gui/file/2f1b77b042b13611ebe05e6a654f85659925aee74a43c734bf949e9b9e08e0df) | The game update | 0 of 49 | `2f1b77b042b13611ebe05e6a654f85659925aee74a43c734bf949e9b9e08e0df` |
| [LivingWorldLauncher.jar](https://www.virustotal.com/gui/file/45c47bff504578f5051c0dfadbfb9e2884e982c02034c68fe2904edd759efc78) | The launcher update | 0 of 65 | `45c47bff504578f5051c0dfadbfb9e2884e982c02034c68fe2904edd759efc78` |
| [Living-World-Setup-0.2.11-x64.exe](https://www.virustotal.com/gui/file/bf7051358567876a937bb66d0d94bde144af4af9081ea0d70858d5e4a8bc595b) | Setup for new players | 8 of 70 | `bf7051358567876a937bb66d0d94bde144af4af9081ea0d70858d5e4a8bc595b` |
| [Living-World-Fast-Forward-12.13.cmd](https://www.virustotal.com/gui/file/5e6cd7cdb8c11cffcc210f7fac87a6ddde47a21ffbac066f30f3ce9fc62f4b3e) | Optional fast-forward tool | 0 of 62 | `5e6cd7cdb8c11cffcc210f7fac87a6ddde47a21ffbac066f30f3ce9fc62f4b3e` |
| [Living-World-12.13-Game-Sources.zip](https://www.virustotal.com/gui/file/872b46828713d2c4acd7b09c3596310472551082e1d50558dac70d74fbe60a97) | Source files for the game | 0 of 65 | `872b46828713d2c4acd7b09c3596310472551082e1d50558dac70d74fbe60a97` |
| [Living-World-0.2.11-Sources.zip](https://www.virustotal.com/gui/file/d6f9fd1bd8ac46bd278354c5f651b7909f9f43d41693c730346c9239e722d179) | Source files for the launcher | 0 of 44 | `d6f9fd1bd8ac46bd278354c5f651b7909f9f43d41693c730346c9239e722d179` |

The setup EXE was flagged by Elastic (malicious (high confidence)), CrowdStrike (win/malicious_confidence_60% (D)), Symantec (ML.Attribute.HighConfidence), Trapmine (malicious.high.ml.score), Gridinsoft (Trojan.Heur!.02212123), Microsoft (Trojan:Win32/Wacatac.C!ml), APEX (Malicious) and Tamiza (ML:Win64/Generic.T5). We believe these are false positives. They are generic or machine-learning verdicts on an unsigned installer, and all of these engines except CrowdStrike also flagged earlier Living World setup EXEs. Your antivirus may still warn about it or block it. If it does, don't turn off your antivirus.

The small signature, details and checksum files in the release were not scanned.

### Game 12.12

These are all the files in the [12.12 release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.12). It has no setup EXE.

| File | What it is | Flagged by | SHA-256 |
| --- | --- | --- | --- |
| [payload.zip](https://www.virustotal.com/gui/file/44d4f2b57fac1f5eb95daf364a3f0b06cefd76b45bdec8fc6d19b2e3eb09873c) | The game update | 0 of 51 | `44d4f2b57fac1f5eb95daf364a3f0b06cefd76b45bdec8fc6d19b2e3eb09873c` |
| [Living-World-Fast-Forward-12.12.cmd](https://www.virustotal.com/gui/file/06ccfd450c7e01b4a9fffe5b6c3577bb38dc80b479e81cf335d40ce932316428) | Optional fast-forward tool | 0 of 60 | `06ccfd450c7e01b4a9fffe5b6c3577bb38dc80b479e81cf335d40ce932316428` |
| [Living-World-12.12-Game-Sources.zip](https://www.virustotal.com/gui/file/110d46515db5da236d0d95be7849657c243e9f04568e560cee73b86701e4166e) | Source files | 0 of 61 | `110d46515db5da236d0d95be7849657c243e9f04568e560cee73b86701e4166e` |
| [manifest.json](https://www.virustotal.com/gui/file/f1744bbaa3ad5ba47c55d4d033d49d9c2b939ea015677903adb096556a885ec4) | Update details | 0 of 60 | `f1744bbaa3ad5ba47c55d4d033d49d9c2b939ea015677903adb096556a885ec4` |
| [manifest.sig](https://www.virustotal.com/gui/file/cccac3c22961d75f13bd658df37a053a1f6d8bf5b687ea6ec7efcb499486ba08) | Signature | 0 of 61 | `cccac3c22961d75f13bd658df37a053a1f6d8bf5b687ea6ec7efcb499486ba08` |
| [SHA256SUMS.txt](https://www.virustotal.com/gui/file/ee861835e94fc566b9139d765a14a744daa75bf1c6f93826ef887fd66a709f1b) | Checksums | 0 of 61 | `ee861835e94fc566b9139d765a14a744daa75bf1c6f93826ef887fd66a709f1b` |

Microsoft Defender on a Windows PC also found nothing in these files before they were published.

### Fast-forward EXE for 12.12

This is [tools/Living-World-Fast-Forward.exe](../tools/fast-forward/README.md) in this repository. It is not attached to a release.

| File | Flagged by | Detections | SHA-256 |
| --- | --- | --- | --- |
| [Living-World-Fast-Forward.exe](https://www.virustotal.com/gui/file/210cfed8ecf8a06bb596da81d99de83c55f2e50a45ddedef27f08747b95df8ce) | 2 of 69 | APEX (Malicious), Microsoft (Trojan:Win32/Wacatac.C!ml) | `210cfed8ecf8a06bb596da81d99de83c55f2e50a45ddedef27f08747b95df8ce` |

We believe these are false positives. The EXE is new and unsigned, and Microsoft's name ends in `!ml`, which marks a machine-learning match. The [source and build steps](../tools/fast-forward/README.md#rebuild-and-test) produce this exact file. Microsoft Defender on a Windows PC found nothing in it on 28 December 2026, but Defender on your PC may still warn about it or block it. If it does, don't turn off your antivirus.

### Game 12.11

These are all the files in the [12.11 release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.11). It has no setup EXE.

| File | What it is | Flagged by | SHA-256 |
| --- | --- | --- | --- |
| [payload.zip](https://www.virustotal.com/gui/file/54f81aa991269d3ba1973db314094b601ef0807b46c8aa17c098357b57e11e79) | The game update | 0 of 51 | `54f81aa991269d3ba1973db314094b601ef0807b46c8aa17c098357b57e11e79` |
| [Living-World-Fast-Forward-12.11.cmd](https://www.virustotal.com/gui/file/fecbb990ae2c42e5957e94b8f7acb59766ca22853f7e5657b89afe288af7bace) | Optional fast-forward tool | 0 of 62 | `fecbb990ae2c42e5957e94b8f7acb59766ca22853f7e5657b89afe288af7bace` |
| [Living-World-12.11-Game-Sources.zip](https://www.virustotal.com/gui/file/31e5f0c45021be7c7fec81e5469947b1b674e7e00523d544821baac33efeb98f) | Source files | 0 of 65 | `31e5f0c45021be7c7fec81e5469947b1b674e7e00523d544821baac33efeb98f` |
| [manifest.json](https://www.virustotal.com/gui/file/c48d57aec8011b8112a66460db3cc02a9892a3efbfbe848318afb30822b736c0) | Update details | 0 of 60 | `c48d57aec8011b8112a66460db3cc02a9892a3efbfbe848318afb30822b736c0` |
| [manifest.sig](https://www.virustotal.com/gui/file/9aa1a1c9c1d0033bd9fe746ad0cd90045ffb324a641a3a9fb632d1df1af5491a) | Signature | 0 of 61 | `9aa1a1c9c1d0033bd9fe746ad0cd90045ffb324a641a3a9fb632d1df1af5491a` |
| [SHA256SUMS.txt](https://www.virustotal.com/gui/file/5af7e3cb41d1e1a24f9a4a6ff4c6b5bfbbf915f12c355529640ed40a5a7a147f) | Checksums | 0 of 58 | `5af7e3cb41d1e1a24f9a4a6ff4c6b5bfbbf915f12c355529640ed40a5a7a147f` |

Microsoft Defender on a Windows PC also found nothing in these files before they were published.

### Game 12.10

These are the setup EXE and game update from the [12.10 release](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-game-12.10).

| File | Flagged by | Detections |
| --- | --- | --- |
| [Living-World-Setup-0.2.10-x64.exe](https://www.virustotal.com/gui/file/88dc960d01394ba6634dd5baaf9ee57ba0b9d327d37aeca6b43de96f3bb69366) | 6 of 57 | Bkav (W32.Malware.8413AC7A), Elastic (malicious (high confidence)), APEX (Malicious), Trapmine (malicious.high.ml.score), Gridinsoft (Trojan.Heur!.02212123), Microsoft (Trojan:Win32/Wacatac.C!ml) |
| [payload.zip (12.10 update)](https://www.virustotal.com/gui/file/6a77385228202ac9a3dfa721f28e8a5d360cb271917f7fbdea6fbd0bc310a5d5) | 0 of 51 | None |

We believe the setup EXE detections are false positives. They are generic or machine-learning verdicts on an unsigned installer, and all six engines also flagged the 0.2.9 setup EXE.

### Earlier releases

| File | Flagged by | Detections |
| --- | --- | --- |
| [Living-World-Setup-0.2.9-x64.exe](https://www.virustotal.com/gui/file/ce07ebb43dcc4b95515735f5a5ade7d7a25606933272f2986ffa6c9f42577bfe) | 7 of 70 | Bkav (W32.Malware.ECA8ED94), Elastic (malicious (high confidence)), Symantec (ML.Attribute.HighConfidence), APEX (Malicious), Trapmine (malicious.high.ml.score), Gridinsoft (Trojan.Heur!.02212123), Microsoft (Trojan:Win32/Wacatac.C!ml) |
| [Living-World-Setup-0.2.8-r2-x64.exe](https://www.virustotal.com/gui/file/4b23a1f06292521abbaa77bcddbf1617767671c7304f3a3b9f526fc1d001f50a) | 5 of 70 | Bkav (W32.Malware.86793929), Elastic (malicious (high confidence)), APEX (Malicious), Trapmine (malicious.high.ml.score), Gridinsoft (Trojan.Heur!.02212123) |
| [Living-World-Setup-0.2.8-x64.exe](https://www.virustotal.com/gui/file/726aa1673cbe9e5a8993c3f6a0a34048be84097ca93f53a1f0a64cb26081d4de) | 5 of 69 | Bkav (W32.Malware.B739E699), Elastic (malicious (high confidence)), APEX (Malicious), Trapmine (malicious.high.ml.score), Gridinsoft (Trojan.Heur!.02212123) |
| [Living-World-Setup-0.2.7-x64.exe](https://www.virustotal.com/gui/file/64e452ca523148f739199de0079b1d715be2f86280411902702c11fdf789949c) | 8 of 70 | Bkav (W32.Malware.B5C8994B), Elastic (malicious (high confidence)), Symantec (ML.Attribute.HighConfidence), APEX (Malicious), Trapmine (malicious.high.ml.score), Gridinsoft (Trojan.Heur!.02212123), Microsoft (Trojan:Win32/Wacatac.B!ml), Tamiza (ML:Win64/Generic.T5) |
| [game.zip (V12.9)](https://www.virustotal.com/gui/file/5fc241031a72db51e96cb0729421c26b9e6743ef0e05cb35afca213aa284eb17) | 0 of 50 | None |
| [game.zip (V12.8)](https://www.virustotal.com/gui/file/a3052b28c8e89906ae13c9153f39c3f00c71af1e24d6671f741180876a68b777) | 0 of 53 | None |
| [payload.zip (V12.9 update)](https://www.virustotal.com/gui/file/9d46ddf8b579e247ff727fd71e891854f91419f470c5103b8e17c12de838c4cf) | 0 of 55 | None |
| [payload.zip (Testing 1)](https://www.virustotal.com/gui/file/6b506fb9a1711611944a68a541320767eaa8d3a3a99456dab82acdb46c360d5d) | 1 of 55 | Varist (Java/Heuristic-70!HC) |

### Why we believe these are false positives

This covers the four setup EXEs in the earlier releases. It is our judgement and Microsoft has not confirmed it. It is based on these checks:

- The detections are mostly generic or machine-learning verdicts on an unsigned installer with an uncommon format.
- Compiling the 0.2.9 setup program from the source archive in that release, and repacking the files taken from the EXE, gave a byte-for-byte identical EXE. The three older EXEs did not reproduce exactly. Their compiled code differs, possibly because of a different compiler version. This has not been confirmed.
- [LivingWorldLauncher.jar for 0.2.9](https://www.virustotal.com/gui/file/4bf38bcff057f298994cc302c0dfa03a2071e82ce5faec46f0c58f4564bf484f) was scanned separately and flagged by none of 66 engines. The same file is inside the 0.2.9 EXE.
- `java.exe` and `javaw.exe` inside the 0.2.9 EXE were flagged by none, and carry the Eclipse Foundation's signature.

**Reported to Microsoft.** The 0.2.9 setup EXE was submitted to Microsoft as incorrectly detected (`Trojan:Win32/Wacatac.C!ml`) on 28 December 2026 (UTC). We are waiting for a reply and will update this page with the outcome.

The cause of the Testing 1 detection has not been traced, so the reasons above do not cover it.

## How the ClamAV scan was done

| | |
| --- | --- |
| Scanner | ClamAV 1.5.5 |
| Signatures | Daily database 28218, built 21 December 2026. 3,628,217 signatures loaded |
| Files | 44 release files. 37 are unique because some releases share files |

- Every file was downloaded from its GitHub release and matched the SHA-256 published by GitHub.
- ZIP and JAR contents were scanned too. Size limits were raised, and the scanner was set to report encrypted files or anything over a limit. It reported none.
- The four setup EXEs pack their contents in a custom format. Each was unpacked, all 344 files inside were checked against the installer's own SHA-256 list, and those files were scanned separately.
- As a check that the scanner was working, it detected the harmless EICAR test file inside a JAR inside a ZIP.

## ClamAV results by release

### [Launcher 0.2.9 · Game V12.9](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.9-game-12.9)

| File | SHA-256 | Result |
| --- | --- | --- |
| base.json | `d87f85c8d2b71a60a436631186fee7880a31423cf3b66821e369e92a62c03856` | No detection |
| base.sig | `38f1b2a404673cefdfb4d43738593f6a0da5274a145a0188e23df62a48b5b8ef` | No detection |
| COMMANDS.md | `c148ab47e5a73209dadbcdaec063bf5385bf9c3e03876838ad78337fd6145bca` | No detection |
| game.zip | `5fc241031a72db51e96cb0729421c26b9e6743ef0e05cb35afca213aa284eb17` | No detection |
| launcher.json | `d6ed565cec6adecbcc33f2da3606c6635951e1801c0fdb0015b8860affce1017` | No detection |
| launcher.sig | `11c94d72ae878d0fce0d81c31042dbc085a30d48faa7ef75524bd674207427da` | No detection |
| Living-World-0.2.9-Sources.zip | `dfbbd2653c32e2a6ca98c8cb4b07ea97eaf98f351be11229f594e25207cb8397` | No detection |
| Living-World-Setup-0.2.9-x64.exe | `ce07ebb43dcc4b95515735f5a5ade7d7a25606933272f2986ffa6c9f42577bfe` | No detection |
| LivingWorldLauncher.jar | `4bf38bcff057f298994cc302c0dfa03a2071e82ce5faec46f0c58f4564bf484f` | No detection |
| manifest.json | `ff3ea63dc28a4a3e1a06e1954b8e642d09ae7f943f9adfe769673fc954d6a5a5` | No detection |
| manifest.sig | `92c760b612e5d9c37dab51014e53a22e70029b8a84180443bd7bf74f44746e96` | No detection |
| payload.zip | `9d46ddf8b579e247ff727fd71e891854f91419f470c5103b8e17c12de838c4cf` | No detection |
| SHA256SUMS.txt | `1e68066537ce42105cb3d20b842021aa5680b80b18cd490cee9b3a9328005eaf` | No detection |

### [Launcher 0.2.8 revision 2 · Game V12.8](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-r2-game-12.8)

| File | SHA-256 | Result |
| --- | --- | --- |
| base.json | `3b8e50a426210324ba02f3539a60fb46036f4cf263823e11e2d78e8eea4a59e4` | No detection |
| base.sig | `456c16e44e88b625f2219e6de014c84b3901e3581d6230dad09bef55438fd896` | No detection |
| game.zip | `a3052b28c8e89906ae13c9153f39c3f00c71af1e24d6671f741180876a68b777` | No detection |
| launcher.json | `acbdce1e7d69b3c8479d667afdc3f6bd506c5e353e51fc9b422e8f2d803ad7c0` | No detection |
| launcher.sig | `fb55c206ab407dddfc2bda7b0d4a2e43286b0d3e901574aa3502e197e2f5e7f4` | No detection |
| Living-World-0.2.8-r2-Sources.zip | `3945390ea5211585f42b1101097e2da2ac88313d1f6b59190e3b8c5491cd95d9` | No detection |
| Living-World-Setup-0.2.8-r2-x64.exe | `4b23a1f06292521abbaa77bcddbf1617767671c7304f3a3b9f526fc1d001f50a` | No detection |
| LivingWorldLauncher.jar | `89ed78c983271388480edaef000f4e7fb0f1be44f8b519ac15ce1fbef3609f55` | No detection |
| SHA256SUMS.txt | `df9340aad3212a5725da3552710b7efbc08e4b96206d80a7c6f64d8adbab91b0` | No detection |

### [Launcher 0.2.8 · Game V12.8](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.8-game-12.8)

| File | SHA-256 | Result |
| --- | --- | --- |
| base.json | `3b8e50a426210324ba02f3539a60fb46036f4cf263823e11e2d78e8eea4a59e4` | No detection |
| base.sig | `456c16e44e88b625f2219e6de014c84b3901e3581d6230dad09bef55438fd896` | No detection |
| game.zip | `a3052b28c8e89906ae13c9153f39c3f00c71af1e24d6671f741180876a68b777` | No detection |
| launcher.json | `4ff5d549f381a89fa9af41e33238d95c7c822d09c8ab34584a1131aec76382be` | No detection |
| launcher.sig | `68423b3343f5450f88857acebd91c1f2702c6b91786797038493e4e74a9fa2a0` | No detection |
| Living-World-0.2.8-Sources.zip | `a2b730ef80ca6d83fc8d925eb6d697e3019f52290715f591976aed24b8f730f2` | No detection |
| Living-World-Setup-0.2.8-x64.exe | `726aa1673cbe9e5a8993c3f6a0a34048be84097ca93f53a1f0a64cb26081d4de` | No detection |
| LivingWorldLauncher.jar | `c6785cf35d830c0832009db405c04bde16d8c41c9a684f208df06de62a874f81` | No detection |
| SHA256SUMS.txt | `25eebef752a4129cfce19cf0bd69e9184769636dc8030c321122e6680a0e5ebe` | No detection |

### [Launcher 0.2.7 · Game V12.8](https://github.com/hocusyourpocus/2009Scape-Living-World/releases/tag/lw-0.2.7-game-12.8)

| File | SHA-256 | Result |
| --- | --- | --- |
| base.json | `3b8e50a426210324ba02f3539a60fb46036f4cf263823e11e2d78e8eea4a59e4` | No detection |
| base.sig | `456c16e44e88b625f2219e6de014c84b3901e3581d6230dad09bef55438fd896` | No detection |
| game.zip | `a3052b28c8e89906ae13c9153f39c3f00c71af1e24d6671f741180876a68b777` | No detection |
| Living-World-0.2.7-Sources.zip | `f53d15e23e94b2daa29e3f1917077dd1e54694c1e1786eade5066bfe8508bfa7` | No detection |
| Living-World-Setup-0.2.7-x64.exe | `64e452ca523148f739199de0079b1d715be2f86280411902702c11fdf789949c` | No detection |
| SHA256SUMS.txt | `a7a0413ab7a57357305cd61c26e013680abfe4634ce0696dbdc2c89c627c39d2` | No detection |

### [V12.9 Testing 2](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/releases/tag/lw-12.9-v4-r3-testing-2)

| File | SHA-256 | Result |
| --- | --- | --- |
| manifest.json | `10c662122e2be4aedbf3a0dd2fe220752e7909d350eebbcd35497531da01e0fd` | No detection |
| manifest.sig | `d0b8257a6cdfe0d631a043c2567fa21859dc08fb2d7c14376f7bea6aa0e06dff` | No detection |
| payload.zip | `9d46ddf8b579e247ff727fd71e891854f91419f470c5103b8e17c12de838c4cf` | No detection |
| SHA256SUMS.txt | `9ab24f8fe99a6f0e61d59797f245bc9930a44965a3d27437437c9afdb18e2de0` | No detection |

### [V12.8 Testing 1](https://github.com/hocusyourpocus/2009Scape-Living-World-Testing/releases/tag/lw-12.8-bots-testing-1)

| File | SHA-256 | Result |
| --- | --- | --- |
| manifest.json | `8d64b26d8018cef36c83f3784a675107fdee18ca3530809e474d2270002fa51b` | No detection |
| manifest.sig | `bd51c71495063eb3f82d16e163cb31298989c8a7c413048cef20b2b73bfae9a1` | No detection |
| payload.zip | `6b506fb9a1711611944a68a541320767eaa8d3a3a99456dab82acdb46c360d5d` | No detection |
