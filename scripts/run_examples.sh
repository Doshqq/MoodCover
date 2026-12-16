cd /Users/doshq/homework-4-mood-cover && ./gradlew installDist -q 2>&1 | tail -3 && BIN=build/install/mood-cover/bin/mood-cover && \
$BIN wrapped --seed 0 --threads 8 --output /tmp/ex-ribbons.png 2>&1 | grep wrapped: && \
$BIN wrapped --seed 43 --threads 8 --output /tmp/ex-rings.png 2>&1 | grep wrapped: && \
$BIN wrapped --seed 5 --threads 8 --output /tmp/ex-portal.png 2>&1 | grep wrapped: && \
$BIN wrapped --seed 20 --threads 8 --output /tmp/ex-waves.png 2>&1 | grep wrapped: && \
$BIN wrapped --seed 30 --threads 8 --output /tmp/ex-blobs.png 2>&1 | grep wrapped: && \
$BIN wrapped --seed 15 --threads 8 --output /tmp/ex-whispers.png 2>&1 | grep wrapped: && \
for n in ribbons rings portal waves blobs whispers; do sips -z 1280 720 /tmp/ex-$n.png --out examples/wrapped-$n.png >/dev/null; done && echo DONE
