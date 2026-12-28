#!/bin/bash
# t.sh key[,key]: rebuild, test, show the end of the transcript on failure
cd /home/user/w/quests; ./build.sh 2>&1 | head -${E:-30}; [ -d out-test/lwqtest ] || exit 1
LIM=${LIM:-110} ./run.sh $1 | grep -v PulseRunner; for k in $(grep -a "LWQ FAIL" ../runs/${RUN:-latest}/log.txt | awk '{print $3}'); do tail -${L:-25} ../runs/${RUN:-latest}/transcripts/$k.txt; done
