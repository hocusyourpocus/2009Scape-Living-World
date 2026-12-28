#!/bin/bash
# kc.sh outdir classpath-extra sources...  (Kotlin 1.8.20, target 11)
unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
o=$1; x=$2; shift 2
exec /home/user/w/jdk/lib/jvm/bin/java -Xmx3g -Xss8m -cp "$(ls /root/kt/*.jar | tr '\n' ':')" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 11 -nowarn -cp "/home/user/w/game/server.jar$x" -d "$o" "$@"
