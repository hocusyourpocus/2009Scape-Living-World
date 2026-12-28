#!/bin/bash
# Prepares a private test world. Usage: W=/some/work/dir quests/setup.sh
# Downloads the public V12.9 game, a Java 11 JDK (needs Nashorn, so not 15+) and the Kotlin 1.8.20 compiler jars.
set -e
W=${W:-$HOME/lwq}; mkdir -p "$W/kt" "$W/game"; cd "$W"
if [ ! -f game/server.jar ]; then
  curl -fL -o game.zip https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.9-game-12.9/game.zip
  echo "5fc241031a72db51e96cb0729421c26b9e6743ef0e05cb35afca213aa284eb17  game.zip" | sha256sum -c
  unzip -q game.zip -d game
fi
M=https://repo1.maven.org/maven2/org/jetbrains
for a in kotlin/kotlin-compiler-embeddable/1.8.20 kotlin/kotlin-stdlib/1.8.20 kotlin/kotlin-script-runtime/1.8.20 \
         kotlin/kotlin-daemon-embeddable/1.8.20 kotlin/kotlin-reflect/1.6.10 intellij/deps/trove4j/1.0.20200330 annotations/13.0; do
  n=$(basename "$(dirname $a)")-$(basename $a).jar; [ -f "kt/$n" ] || curl -fL -o "kt/$n" "$M/$a/$n"
done
if [ ! -x jdk/bin/java ]; then # any Java 11 JDK will do
  for d in /usr/lib/jvm/java-11-openjdk-amd64 /usr/lib/jvm/temurin-11-jdk-amd64; do [ -x $d/bin/javac ] && ln -sfn $d jdk; done
  [ -x jdk/bin/java ] || { curl -fsSL -o jdk.tgz https://api.adoptium.net/v3/binary/latest/11/ga/linux/x64/jdk/hotspot/normal/eclipse && mkdir -p jdk && tar xzf jdk.tgz -C jdk --strip-components=1; } || true
fi
if [ ! -x jdk/bin/java ]; then echo "Put a Java 11 JDK at $W/jdk (for example: ln -s /usr/lib/jvm/java-11-openjdk-amd64 $W/jdk)"; fi
[ -d "$W/upstream" ] || git clone -q --filter=blob:none https://gitlab.com/2009scape/2009scape.git "$W/upstream" || echo "Upstream source not available; use javap on game/server.jar instead"
echo "Ready in $W. Run: W=$W quests/reference.sh once, then W=$W quests/t.sh md"
