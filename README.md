docker run -d \
  --name forumdb \
  -p 3306:3306 \
  -v ~/GitRepos/SpringForum/data/mysql-data \
  -e MYSQL_ROOT_PASSWORD=secret \
  -e MYSQL_DATABASE=forum \
  -e MYSQL_USER=username \
  -e MYSQL_PASSWORD=password \
  mysql:8.4

docker run -d \
  --name forumImageDB \
  -p 9000:9000 \
  -p 9001:9001 \
  -v ~/GitRepos/SpringForum/data/minio-data \
  -e MINIO_ROOT_USER=username \
  -e MINIO_ROOT_PASSWORD=password \
  coollabsio/minio:latest server /data --console-address ":9001"
