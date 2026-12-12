#!/usr/bin/env python3
"""Fetch a public ghcr.io image through an HTTP proxy and load it into Docker.

Docker Desktop's engine does not use the host proxy here, so we fetch the
manifest and blobs ourselves (stdlib only), verify every blob's sha256 against
the manifest, write an OCI image layout tarball and `docker load` it.

  python3 ghcr_fetch.py ghcr.io/obot-platform/mcp-images/stdio-wrapper:v0.28.0 [--platform linux/arm64]
"""

import argparse
import hashlib
import io
import json
import os
import subprocess
import sys
import tarfile
import tempfile
import time
import urllib.request

ACCEPT_INDEX = ", ".join([
    "application/vnd.oci.image.index.v1+json",
    "application/vnd.docker.distribution.manifest.list.v2+json",
    "application/vnd.oci.image.manifest.v1+json",
    "application/vnd.docker.distribution.manifest.v2+json",
])


def opener(proxy):
    handlers = [urllib.request.ProxyHandler({"http": proxy, "https": proxy})] if proxy else []
    return urllib.request.build_opener(*handlers)


def get(op, url, headers, retries=6):
    for i in range(retries):
        try:
            req = urllib.request.Request(url, headers=headers)
            with op.open(req, timeout=120) as r:
                return r.read(), dict(r.headers)
        except Exception as e:  # flaky proxy: retry with backoff
            if i == retries - 1:
                raise
            print(f"  retry {i + 1}: {type(e).__name__}: {str(e)[:120]}", file=sys.stderr)
            time.sleep(2 * (i + 1))


def fetch_blob(op, url, auth_fn, path, size, retries=60):
    """Stream a blob to `path` with HTTP Range resume; survives proxy disconnects."""
    part = path + ".part"
    for i in range(retries):
        have = os.path.getsize(part) if os.path.exists(part) else 0
        if have >= size:
            break
        try:
            req = urllib.request.Request(url, headers={**auth_fn(), "Range": f"bytes={have}-"})
            with op.open(req, timeout=60) as r:
                mode = "ab" if r.status == 206 else "wb"  # server ignored Range -> restart
                with open(part, mode) as f:
                    while chunk := r.read(1 << 20):
                        f.write(chunk)
                        have = f.tell()
                        print(f"\r    {have / 1e6:7.1f} / {size / 1e6:.1f} MB", end="", file=sys.stderr, flush=True)
        except Exception as e:
            print(f"\n  resume {i + 1} at {have} B: {type(e).__name__}: {str(e)[:100]}", file=sys.stderr)
            time.sleep(min(2 * (i + 1), 15))
    print(file=sys.stderr)
    os.replace(part, path)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("ref")
    ap.add_argument("--platform", default="linux/arm64")
    ap.add_argument("--proxy", default=os.environ.get("https_proxy", "http://127.0.0.1:1082"))
    ap.add_argument("--docker", default="docker")
    a = ap.parse_args()

    host, rest = a.ref.split("/", 1)
    repo, tag = rest.rsplit(":", 1)
    os_, arch = a.platform.split("/")
    op = opener(a.proxy)

    def new_auth():
        t = json.loads(get(op, f"https://{host}/token?scope=repository:{repo}:pull", {})[0])["token"]
        return {"Authorization": f"Bearer {t}"}

    auth = new_auth()

    body, hdr = get(op, f"https://{host}/v2/{repo}/manifests/{tag}", {**auth, "Accept": ACCEPT_INDEX})
    top_digest = "sha256:" + hashlib.sha256(body).hexdigest()
    top = json.loads(body)
    print(f"index digest: {top_digest}")

    blobs = {top_digest: body}
    if "manifests" in top:  # multi-arch index -> pick platform
        m = next(x for x in top["manifests"]
                 if x.get("platform", {}).get("os") == os_ and x.get("platform", {}).get("architecture") == arch)
        mbody, _ = get(op, f"https://{host}/v2/{repo}/manifests/{m['digest']}", {**auth, "Accept": ACCEPT_INDEX})
        assert "sha256:" + hashlib.sha256(mbody).hexdigest() == m["digest"], "manifest digest mismatch"
        man, man_digest, man_type = json.loads(mbody), m["digest"], m["mediaType"]
        blobs[man_digest] = mbody
    else:
        man, man_digest, man_type = top, top_digest, top.get("mediaType", "application/vnd.oci.image.manifest.v1+json")
    print(f"{a.platform} manifest: {man_digest}")

    with tempfile.TemporaryDirectory() as d:
        bdir = os.path.join(d, "blobs", "sha256")
        os.makedirs(bdir)
        for dig, data in blobs.items():
            open(os.path.join(bdir, dig.split(":")[1]), "wb").write(data)
        cache = os.path.join(os.path.dirname(os.path.abspath(__file__)), ".images", "blobs")
        os.makedirs(cache, exist_ok=True)
        for item in [man["config"], *man["layers"]]:
            dig = item["digest"]
            cpath = os.path.join(cache, dig.split(":")[1])
            if not os.path.exists(cpath):
                fetch_blob(op, f"https://{host}/v2/{repo}/blobs/{dig}", new_auth, cpath, item["size"])
            data = open(cpath, "rb").read()
            got = "sha256:" + hashlib.sha256(data).hexdigest()
            if got != dig:
                os.remove(cpath)
                sys.exit(f"blob digest mismatch for {dig}: got {got} (cache removed, rerun)")
            open(os.path.join(bdir, dig.split(":")[1]), "wb").write(data)
            print(f"  ok {dig[:19]}  {len(data):>10} B")

        open(os.path.join(d, "oci-layout"), "w").write('{"imageLayoutVersion":"1.0.0"}')
        index = {"schemaVersion": 2, "mediaType": "application/vnd.oci.image.index.v1+json",
                 "manifests": [{"mediaType": man_type, "digest": man_digest, "size": len(blobs[man_digest]),
                                "annotations": {"io.containerd.image.name": a.ref,
                                                "org.opencontainers.image.ref.name": tag}}]}
        open(os.path.join(d, "index.json"), "w").write(json.dumps(index))

        buf = io.BytesIO()
        with tarfile.open(fileobj=buf, mode="w") as t:
            for name in os.listdir(d):
                t.add(os.path.join(d, name), arcname=name)
        buf.seek(0)
        r = subprocess.run([a.docker, "load"], input=buf.read(), capture_output=True)
        print(r.stdout.decode().strip() or r.stderr.decode().strip())
        sys.exit(r.returncode)


if __name__ == "__main__":
    main()
