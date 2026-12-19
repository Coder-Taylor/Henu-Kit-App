import json, sys, os, base64, hashlib, urllib.request, urllib.error

TOKEN = os.environ.get("GITEE_TOKEN", "").strip()
if not TOKEN:
    raise SystemExit("GITEE_TOKEN is required")
OWNER = "taylorchengitee"
REPO = "Android-exam-solving-assistant"
VERSION = "3.7.000"

apk_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)),
    "..", "android-app", "app", "build", "outputs", "apk", "release")
APK_PATH = os.path.join(apk_dir, f"HENU-Kit-{VERSION}.apk")

def api(method, path, body=None, files=None):
    url = f"https://gitee.com/api/v5/repos/{OWNER}/{REPO}/{path}"
    headers = {"Authorization": f"bearer {TOKEN}"}
    if files:
        boundary = "----PythonUpload"
        data = b""
        for key, fpath in files:
            fname = os.path.basename(fpath)
            data += f"--{boundary}\r\n".encode()
            data += f'Content-Disposition: form-data; name="{key}"; filename="{fname}"\r\n'.encode()
            data += b"Content-Type: application/vnd.android.package-archive\r\n\r\n"
            with open(fpath, "rb") as f:
                data += f.read()
            data += b"\r\n"
        data += f"--{boundary}--\r\n".encode()
        headers["Content-Type"] = f"multipart/form-data; boundary={boundary}"
    elif body:
        data = json.dumps(body).encode()
        headers["Content-Type"] = "application/json"
    else:
        data = None
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            b = resp.read().decode()
            return json.loads(b) if b.strip() else {}
    except urllib.error.HTTPError as e:
        b = e.read().decode()
        return json.loads(b) if b.strip() else {"error": str(e.code)}

if not os.path.exists(APK_PATH):
    print(f"[ERROR] APK not found: {APK_PATH}")
    sys.exit(1)

# Read changelog body from version.json (avoid encoding issues in .py source)
proj_dir = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
ver_path = os.path.join(proj_dir, "version.json")
with open(ver_path, "r", encoding="utf-8") as f:
    ver_data = json.load(f)
body = ver_data.get("updateMessage", f"HENU Kit v{VERSION}")

# Never remove a published release when retrying a failed upload.
if ver_data["latestVersionName"] != VERSION:
    raise SystemExit("Local manifest version mismatch")
print(f"[0] Checking for existing release v{VERSION}...")
existing = api("GET", f"releases/tags/v{VERSION}")
if existing and existing.get("id"):
    raise SystemExit(f"Release v{VERSION} already exists")

# Step 1: Create release
print(f"[1/4] Creating release v{VERSION}...")
resp = api("POST", "releases", body={
    "tag_name": f"v{VERSION}",
    "name": f"HENU Kit v{VERSION}",
    "body": body,
    "target_commitish": "main"
})
release_id = resp.get("id", 0)
print(f"  Release ID: {release_id}")
if not release_id:
    print(f"  [ERROR] {resp}")
    sys.exit(1)

# Step 2: Upload APK
print(f"[2/4] Uploading APK ({os.path.getsize(APK_PATH)/1024:.0f} KB)...")
upload = api("POST", f"releases/{release_id}/attach_files", files=[("file", APK_PATH)])
print("  Verifying public download...")
with open(APK_PATH, "rb") as apk:
    expected = hashlib.sha256(apk.read()).digest()
with urllib.request.urlopen(ver_data["apkUrl"], timeout=60) as download:
    if hashlib.sha256(download.read()).digest() != expected:
        raise SystemExit("APK download mismatch. Update manifest unchanged.")
print(f"  SHA-256: {expected.hex()}")
if "--upload-only" in sys.argv:
    print("Verified. Publish version.json via Git.")
    sys.exit(0)

# Step 3: Update version.json
print(f"[3/4] Updating version.json...")
ver_info = api("GET", "contents/version.json")
sha = ver_info.get("sha", "")
if sha:
    raw = json.dumps(ver_data, ensure_ascii=False, indent=2)
    encoded = base64.b64encode(raw.encode("utf-8")).decode()
    result = api("PUT", "contents/version.json", {
        "access_token": TOKEN,
        "content": encoded,
        "sha": sha,
        "message": f"Update version.json to v{VERSION}"
    })
    if not result.get("content", {}).get("sha"):
        raise SystemExit("Failed to update version.json")
    print(f"  version.json: {result['content']['sha']}")
else:
    raise SystemExit("Failed to get SHA")

print(f"\n[4/4] Published!")
print(f"  https://gitee.com/{OWNER}/{REPO}/releases/tag/v{VERSION}")









