#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/test
javac --release 17 -encoding UTF-8 -d build/test src/main/java/br/com/buscacep/*.java src/test/java/br/com/buscacep/TesteViaCep.java
java -cp build/test br.com.buscacep.TesteViaCep "$@"
