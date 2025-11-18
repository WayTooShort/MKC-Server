#!/usr/bin/ps

# jens home ip url ws://84.137.214.157:3000

docker run -v D:\CodingProjects\Programming\SoPra\group-04\server\mkc_server\src\test\test-configs:/var/lib/app/config -p 3000:1992 --rm sopra-server:latest

docker build -t sopra-server:latest .

docker run -e HOST=host.docker.internal -e PORT=3000 -e NAME=Team-04 gitlab.uni-ulm.de:5050/softwaregrundprojekt/2023-2024/gruppenprojekt/group-04/ki/changes:26e6f917