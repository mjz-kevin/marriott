# Obot MCP base image with the toolchain's npm MCP packages pre-installed.
# npx inside Obot's MCP container would otherwise download them on every start
# (harness-mcp-v2 pulls onnxruntime / sharp, minutes over our network) and the
# readiness check times out. Global install + warm npm cache makes `npx -y <pkg>` instant.
FROM ghcr.io/obot-platform/mcp-images/stdio-wrapper:v0.28.0

USER root
ENV NPM_CONFIG_CACHE=/opt/npm-cache \
    NPM_CONFIG_UPDATE_NOTIFIER=false \
    NPM_CONFIG_FUND=false \
    NPM_CONFIG_AUDIT=false
RUN npm install -g harness-mcp-v2 figma-developer-mcp \
 && chmod -R a+rwX /opt/npm-cache
USER mmmcp
