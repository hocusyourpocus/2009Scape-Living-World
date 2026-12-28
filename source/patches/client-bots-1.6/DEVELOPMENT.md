# Client 1.6 developer notes

## Repeating the portable tests

Tests in this folder are optional. The installer itself needs Windows PowerShell 5.1 and the supported local game pair. Development requires a Java 11 JDK.

Close the test game and use a disposable folder. In PowerShell run the following from Source/Client16. Supply your own paths and correct edition.

    .\tests\Run-ClientTests.ps1 -Game "D:\LW-Test\game" -Jdk "D:\tools\jdk11" -Edition V4R2

Select V3, V4R1 or V4R2. The script copies both JARs into a unique temporary directory, works offline, verifies the headless panel and receipt of server messages, compares appearance state changes and exercises the actual outgoing F6 command buffer. V4 also checks minimap rendering. It writes PNGs in the reported directory. Retain or remove that disposable directory as appropriate. It contains test software and no game saves. Run only against game copies you trust.

## Source and extended laboratory

The src directory contains every new client class and the branch-specific server display adapter. Patch16.java applies narrowly scoped class changes using the JDK 11 ASM classes. The commands in clients.py show the required compiler and VM exports. The file at the root of the archive named Patch.ps1 is the actual bound installer. The development copy in this folder is a template into which factory.py writes supported pairs and expected manifest hashes.

The Python files record the full originating workspace recipe. For a local replay, use Python 3.11 or later, set the JDK path in base.py, put this folder at work/i16/release3/kit and supply the developer inputs used by the preceding releases. The normal installer does not run Python. The archived game, game plugin binaries, cache, existing V4 packages, players and historical full project workspaces are deliberately excluded. The extended tests need their matching development dependencies.

* base.py checks the R2, integrated 1.5 and predecessor input hashes and rebuilds isolated sources from the prior V3, R1 and R2 test projects. See catalogs.json and sources.json for the verified inputs.
* clients.py recompiles the source and verifies the V4 class sets. factory.py uses the sibling GP builder, work/i16/release3/candidate.jar, nogp.jar and previous v12 delta module to create the installer trials. It checks that branch-specific V4 changes cannot silently displace the new shared handler. Run it with no extra arguments for the real trial. Its dev option creates deliberately incomplete diagnostic data that must never be distributed.
* testinstall.py trial.zip matrix covers all six software pairs, accidental cross-pairing, tamper refusal and forced interruption. It also retains disposable installed pairs for the other tests.
* qualification.py runs the native client diagnostics and installed server startup plus restart in the prior isolated RuntimeLab. Native renderer and timing fixtures come from the preceding 1.5 test workspace. The R2 test requires its stock XPDropPlugin classes in fixtures/XPDropPlugin. The only plugin used is a read-only class fixture, with its digest in the report.
* RuntimeLab uses no remote services or real players. Inspect the additional native and gameplay evidence in the rest of the package for authoritative game-side transaction and social behavior tests. Most extended inputs are prior development assets and are unnecessary for installing, testing F6, or restoring a test copy.