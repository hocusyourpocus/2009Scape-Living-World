#!/bin/bash
# kc.sh outdir extra-classpath sources...  (Kotlin 1.8.20, Java 11 bytecode)
W=${W:-$HOME/lwq}; o=$1; x=$2; shift 2; unset JAVA_TOOL_OPTIONS _JAVA_OPTIONS
exec "$W/jdk/bin/java" -Xmx3g -Xss8m -cp "$(ls "$W"/kt/*.jar | tr '\n' ':')" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-stdlib -no-reflect -jvm-target 11 -nowarn -cp "$W/game/server.jar$x" -d "$o" "$@"
