#!/bin/bash

# Build server container

docker build -t sopra-server:latest . --platform=linux/amd64 --no-cache
