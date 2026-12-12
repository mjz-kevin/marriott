FROM artifactory.marriott.com/cnexperience-docker-local/alpine:edge

RUN printf '%s\n' \
    'http://mirrors.aliyun.com/alpine/edge/main' \
    'http://mirrors.aliyun.com/alpine/edge/community' \
    > /etc/apk/repositories \
  && apk add --no-cache ca-certificates nodejs npm postgresql-client \
  && mkdir -p /opt/cms-db-backup \
  && cd /opt/cms-db-backup \
  && npm config set registry https://registry.npmmirror.com \
  && npm config set strict-ssl false \
  && npm init -y --silent \
  && npm install --omit=dev @alicloud/credentials ali-oss \
  && npm cache clean --force \
  && addgroup -S cmsbackup \
  && adduser -S -D -H -u 10001 -G cmsbackup cmsbackup \
  && chown -R cmsbackup:cmsbackup /opt/cms-db-backup

ENV NODE_PATH=/opt/cms-db-backup/node_modules

WORKDIR /opt/cms-db-backup

USER 10001
