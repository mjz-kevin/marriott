import fs from 'node:fs';
import path from 'node:path';
import https from 'node:https';
import OSS from 'ali-oss';

const STATIC_DIR = path.resolve(process.cwd(), 'public/static');

const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.mjs': 'application/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.gif': 'image/gif',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.webp': 'image/webp',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.ttf': 'font/ttf',
  '.eot': 'application/vnd.ms-fontobject',
  '.pdf': 'application/pdf',
  '.map': 'application/json',
};

function getMimeType(filePath) {
  const ext = path.extname(filePath).toLowerCase();
  return MIME_TYPES[ext] || 'application/octet-stream';
}

function walkDir(dir) {
  const files = [];
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      files.push(...walkDir(fullPath));
    } else {
      files.push(fullPath);
    }
  }
  return files;
}

function getRelativePath(filePath) {
  return path.relative(STATIC_DIR, filePath).replace(/\\/g, '/');
}

async function assumeRole() {
  const TOKEN_PATH = process.env.ALIBABA_CLOUD_OIDC_TOKEN_FILE
    || '/var/run/secrets/ack.alibabacloud.com/rrsa-tokens/token';

  const token = fs.readFileSync(TOKEN_PATH, 'utf8').trim();
  const now = new Date().toISOString().replace(/\.\d{3}/, '').replace(/[^0-9TZ:-]/g, '');
  const params = {
    Action: 'AssumeRoleWithOIDC',
    Format: 'JSON',
    Version: '2015-04-01',
    RoleArn: process.env.ALIBABA_CLOUD_ROLE_ARN,
    OIDCProviderArn: process.env.ALIBABA_CLOUD_OIDC_PROVIDER_ARN,
    OIDCToken: token,
    RoleSessionName: 'static-upload',
    Timestamp: now,
  };
  const qs = Object.entries(params).map(([k, v]) => `${k}=${encodeURIComponent(v)}`).join('&');

  return new Promise((resolve, reject) => {
    https.get(`https://${process.env.ALIBABA_CLOUD_STS_ENDPOINT}/?${qs}`, (res) => {
      let data = '';
      res.on('data', (c) => data += c);
      res.on('end', () => {
        try {
          const json = JSON.parse(data);
          if (!json.Credentials) reject(new Error(`STS error: ${JSON.stringify(json)}`));
          else resolve(json.Credentials);
        } catch (e) { reject(e); }
      });
    }).on('error', reject);
  });
}

async function upload() {
  if (!fs.existsSync(STATIC_DIR)) {
    console.log(`Directory not found: ${STATIC_DIR}. Nothing to upload.`);
    return;
  }

  console.log('Assuming role via RRSA...');
  const creds = await assumeRole();
  console.log('STS credentials obtained');

  const client = new OSS({
    region: process.env.OSS_REGION,
    bucket: process.env.OSS_BUCKET,
    endpoint: process.env.OSS_ENDPOINT,
    accessKeyId: creds.AccessKeyId,
    accessKeySecret: creds.AccessKeySecret,
    stsToken: creds.SecurityToken,
    secure: true,
  });

  const files = walkDir(STATIC_DIR);
  console.log(`Found ${files.length} file(s) in public/static`);

  let success = 0;
  let failure = 0;

  for (const filePath of files) {
    const relativePath = getRelativePath(filePath);
    const ossKey = `static/${relativePath}`;
    const mimeType = getMimeType(filePath);

    try {
      const result = await client.put(ossKey, filePath, {
        mime: mimeType,
        headers: { 'x-oss-object-acl': 'public-read' },
      });
      console.log(`  OK  ${ossKey} (${result.res.status})`);
      success++;
    } catch (err) {
      console.error(`  FAIL ${ossKey}: ${err.message}`);
      failure++;
    }
  }

  console.log('');
  console.log(`Upload complete: ${success} succeeded, ${failure} failed`);
  if (failure > 0) process.exit(1);
}

upload().catch((err) => {
  console.error(`FATAL: ${err.message}`);
  process.exit(1);
});
