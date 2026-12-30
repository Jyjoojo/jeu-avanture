#!/bin/sh
# Régénère les images. Usage : sh generer.sh chemin/vers/plantuml.jar
cd "$(dirname "$0")" || exit 1
java -Djava.awt.headless=true -jar "$1" -charset UTF-8 -tpng -o ../img "src/*.puml"
java -Djava.awt.headless=true -jar "$1" -charset UTF-8 -tsvg -o ../img "src/*.puml"
