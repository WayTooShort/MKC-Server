#!/bin/bash

# Run server container with all configurations
# change path/to/local with absolute path to folder containing board.json and game.json
# jens home ip url ws://84.137.214.157:3000

docker run -v /path/to/local:/var/lib/app/config/ \
-p 3000:1992 \
--platform=linux/amd64 \
sopra-server:latest \
-PORT=1992 \
-BOARD_CONFIG=/var/lib/app/config/board.json \
-GAME_CONFIG=/var/lib/app/config/game.json
-BAD_WORDS_URL=https://bw-1.bad-words.de/check