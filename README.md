docker run -d \
  --name forumdb \
  -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=secret \
  -e MYSQL_DATABASE=forum \
  -e MYSQL_USER=username \
  -e MYSQL_PASSWORD=password \
  mysql:8.4

