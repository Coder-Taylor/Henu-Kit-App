"""Offline checks for tracked HENU Kit documentation and online manifests."""
import io
import json
import posixpath
import re
import subprocess
import sys
from pathlib import Path
from urllib.parse import unquote

ROOT = Path(__file__).resolve().parents[1]
MANIFESTS = ("version.json", "announcements.json", "changelog.json")
# Only check the inline Markdown link syntax used in this repository.
LINK = re.compile(r"\]\(\s*(?:<([^>]+)>|([^\s()]+(?:\([^\s()]*\)[^\s()]*)*))")
FENCE = re.compile(r"^\s*(`{3,}|~{3,})")
PRIVATE = re.compile(r"-----BEGIN (?:[A-Z0-9 ]+ )?PRIVATE KEY-----|"
                     r"(?i:(?:access_token|GITEE_TOKEN)\s*[=:]\s*['\"]?[a-z0-9_-]{20,})")


def links(text):
    fence = ""
    for number, line in enumerate(text.splitlines(), 1):
        marker = FENCE.match(line)
        if fence:
            if line.strip().startswith(fence) and not line.strip().strip(fence[0]):
                fence = ""
        elif marker:
            fence = marker[1]
        else:
            line = re.sub(r"`[^`]*`", "", line)
            for match in LINK.finditer(line):
                url = match[1] or match[2]
                if re.match(r"^[a-zA-Z][\w+.-]*:|^//", url):
                    continue
                path = unquote(re.split(r"[?#]", url, 1)[0])
                if path:
                    yield number, path


def check_manifest(name, text):
    obj = json.loads(text, parse_constant=invalid_constant)
    if not isinstance(obj, dict):
        return "expected a JSON object"
    if name == "version.json":
        code = obj.get("latestVersionCode")
        if type(code) is not int or code <= 0:
            return "invalid latestVersionCode"
        for key in ("latestVersionName", "apkUrl", "apkSha256"):
            if not isinstance(obj.get(key), str) or not obj[key].strip():
                return f"missing or empty {key}"
        if not re.fullmatch("[0-9A-Fa-f]{64}", obj["apkSha256"]):
            return "invalid apkSha256"
    elif not obj.get("revision") or not isinstance(obj.get("items"), list):
        return "expected revision and items array"


def invalid_constant(value):
    raise ValueError(f"invalid JSON constant {value}")


def is_document(name):
    return (name.endswith(".md") and not name.startswith("ios-app/signer/")
            and (not name.startswith("docs/archive/") or name == "docs/archive/README.md"))


def committed_files():
    """Read one snapshot. Batch only the documents, leaving large assets in Git."""
    commit = subprocess.check_output(["git", "rev-parse", "--verify", "HEAD"], cwd=ROOT).decode().strip()
    print(f"Checking commit {commit[:12]}", flush=True)
    tree = subprocess.check_output(["git", "ls-tree", "-rz", commit], cwd=ROOT)
    tracked, blobs = set(), {}
    for entry in tree.split(b"\0"):
        if not entry:
            continue
        meta, path = entry.split(b"\t", 1)
        name = path.decode("utf-8")
        tracked.add(name)
        if is_document(name) or name in MANIFESTS:
            blobs[name] = meta.split()[-1]
    raw = subprocess.check_output(["git", "cat-file", "--batch"], cwd=ROOT,
                                  input=b"".join(oid + b"\n" for oid in blobs.values()))
    stream = io.BytesIO(raw)
    contents = {}
    for name, oid in blobs.items():
        actual, kind, size = stream.readline().split()
        if actual != oid or kind != b"blob":
            raise ValueError(f"unexpected Git object for {name}")
        contents[name] = stream.read(int(size))
        if stream.read(1) != b"\n":
            raise ValueError(f"incomplete Git object for {name}")
    return tracked, contents


TEMPLATE_INDEXES = ("功能/README.md", "docs/README.md")
TEMPLATE_ROW = re.compile(r"^\| \[([^\]]+模板)\]\(([^)#]+)#([^)]+)\) \| ([^|]+) \|", re.M)
TEMPLATE_FORM = re.compile(
    r"^#{2,3} ([^\n]+模板)\n\n([^\n]+)\n\n```text\n(.+?)\n```$", re.M | re.S
)


def template_catalog(documents, errors):
    """Read forms from their owners. The directory only supplies links and aliases."""
    sections = {}
    for path, text in documents.items():
        for title, guide, body in TEMPLATE_FORM.findall(text):
            key = (path, title)
            if key in sections or not body.strip() or "```" in body:
                errors.append(f"{path}: 重复标题或模板内容错误 {title}")
                continue
            sections[key] = (guide, body)

    catalog, keywords = {}, set()
    for index in TEMPLATE_INDEXES:
        for title, link, anchor, aliases in TEMPLATE_ROW.findall(documents.get(index, "")):
            path = posixpath.normpath(posixpath.join(posixpath.dirname(index), link))
            section = sections.pop((path, title), None)
            if not section or anchor != title.lower().replace(" ", "-"):
                errors.append(f"{index}: 请核对模板标题、章节链接、填写说明与 text 代码块 {title} → {link}#{anchor}")
                continue
            terms = {title, title.removesuffix("模板").strip(), *aliases.split("、")}
            names = {"".join(term.casefold().split()) for term in terms}
            if "" in names or keywords & names:
                errors.append(f"{index}: 关键词为空或与其他模板重复 {title}")
            keywords.update(names)
            catalog[title] = (path, names, *section)
    for path, title in sections:
        errors.append(f"{path}: {title} 未在功能或协作目录登记")
    feature_pages = {p for p in documents if re.fullmatch(r"功能/[^/]+/README[.]md", p)}
    for path in sorted(feature_pages - {row[0] for row in catalog.values()}):
        errors.append(f"{path}: 缺少已登记的功能模板")
    if not catalog:
        errors.append("没有可用的板块模板")
    return catalog


def show_template(catalog, query):
    query = "".join(query.casefold().split())
    for title, (path, terms, guide, body) in catalog.items():
        if query in terms:
            print(f"{title} · {path}")
            print(re.sub(r"\[([^]]+)\]\([^)]+\)", r"\1", guide))
            print(f"\n{body}")
            return 0
    if query:
        print(f"没有找到“{query}”，可选模板如下", file=sys.stderr)
    for title, (path, _, _, _) in catalog.items():
        print(f"{title} · {path}")
    return 2 if query else 0


def show_start(scope):
    rules = ["AGENTS.md"]
    if scope != "shared":
        rules.append(f"{scope}-app/AGENTS.md")
    for name in rules:
        print(f"--- {name} ---")
        print((ROOT / name).read_text(encoding="utf-8-sig"))
    handoff = "docs/shared/当前工作与交接.md"
    print(f"--- {handoff} · 当前摘要 ---")
    print((ROOT / handoff).read_text(encoding="utf-8-sig").partition("## 最近交付")[0])
    print(subprocess.check_output(["git", "-c", "core.quotepath=false", "status",
                                   "-sb", "--untracked-files=no"], cwd=ROOT).decode("utf-8"))
    print("以上未列出未跟踪文件。修改前另查相关路径的 git status 和未合并请求。")
    print(subprocess.check_output(["git", "log", "-3", "--oneline"], cwd=ROOT).decode("utf-8"))


def review_changes():
    # Compare the working tree with HEAD to include staged and unstaged edits.
    raw = subprocess.check_output(["git", "diff", "--name-only", "-z", "--no-renames", "HEAD"], cwd=ROOT)
    paths = set(raw.decode("utf-8").split("\0")) - {""}
    print(f"相对 HEAD 共 {len(paths)} 个已跟踪路径有变化。新文件按路径加入暂存后再检查。")
    for name in sorted(paths):
        print(f"  {name}")
    if paths:
        print("人工核对旧称、状态、文档引用、回归证据和未交付范围，见 CONTRIBUTING.md#文档同步与交接")
    for platform in ("android", "ios"):
        if any(p.startswith(f"{platform}-app/") for p in paths):
            print(f"{platform} · 核对平台规则、开发交接、功能与接口对照、操作说明、测试与兼容性。")
    if any(p.startswith(("功能/", "docs/shared/", "docs/design/", ".gitee/")) or
           p in {"AGENTS.md", "CLAUDE.md", "CONTRIBUTING.md", "DESIGN.md"} for p in paths):
        print("共享变更 · 核对其他客户端、入口与模板，列出需要复核的内容。")
    if paths.intersection(MANIFESTS):
        print("线上文件有变化 · 核对发布授权与发布顺序，不随普通文档变更提交。")
    return subprocess.run(["git", "diff", "--check", "HEAD"], cwd=ROOT).returncode


def main():
    args = sys.argv[1:]
    if len(args) == 2 and args[0] == "--start" and args[1] in ("android", "ios", "shared"):
        show_start(args[1])
        return 0
    lookup = args[:1] == ["--template"] and len(args) <= 2
    if lookup:
        raw = subprocess.check_output(["git", "ls-files", "-z", "--", "*.md"], cwd=ROOT)
        paths = raw.decode("utf-8").split("\0")
        documents = {p: (ROOT / p).read_text(encoding="utf-8-sig") for p in paths
                     if is_document(p) and (ROOT / p).is_file()}
        errors = []
        catalog = template_catalog(documents, errors)
        if errors:
            print("\n".join(errors), file=sys.stderr)
            return 1
        return show_template(catalog, args[1] if len(args) == 2 else "")
    if args not in ([], ["--head"], ["--review"]):
        print("Usage: check_repo.py [--head | --review | --start android|ios|shared | --template [关键词]]", file=sys.stderr)
        return 2
    diff_error = review_changes() if args == ["--review"] else 0
    # Pin one commit so local changes (including staged fixes) cannot mask a
    # broken link or manifest in the snapshot about to be pushed.
    if args == ["--head"]:
        tracked, snapshot = committed_files()
    else:
        raw = subprocess.check_output(["git", "ls-files", "-z"], cwd=ROOT)
        tracked = set(raw.decode("utf-8").split("\0")) - {""}
        snapshot = None
    targets = set(tracked)
    for name in tracked:
        targets.update(parent.as_posix() for parent in Path(name).parents)
    errors = []
    documents = {}
    count = 0
    for name in sorted(tracked | set(MANIFESTS)):
        if name.lower().endswith((".apk", ".ipa", ".jks", ".keystore", ".p12", ".pfx", ".mobileprovision")):
            errors.append(f"{name} must not be committed to the source branch")
        if name not in MANIFESTS and not is_document(name):
            continue
        if name not in tracked or (snapshot is None and not (ROOT / name).is_file()):
            errors.append(f"{name} missing or untracked")
            continue
        try:
            data = snapshot[name] if snapshot is not None else (ROOT / name).read_bytes()
            text = data.decode("utf-8-sig")
            if PRIVATE.search(text):
                errors.append(f"{name} may contain a credential")
            if name in MANIFESTS:
                problem = check_manifest(name, text)
                if problem:
                    errors.append(f"{name} {problem}")
                continue
        except (ValueError, OSError) as exc:
            errors.append(f"{name} {exc}")
            continue
        documents[name] = text.replace("\r\n", "\n")
        for number, path in links(text):
            count += 1
            target = posixpath.normpath(posixpath.join(posixpath.dirname(name), path))
            # The exact Git spelling matters even on a case-insensitive checkout.
            if target not in targets or (snapshot is None and not (ROOT / target).exists()):
                errors.append(f"{name}:{number} missing or untracked link target {target}")
    catalog = template_catalog(documents, errors)
    for problem in errors:
        print(problem, file=sys.stderr)
    print(f"{len(documents)} documents, {len(catalog)} templates, {count} local links, {len(MANIFESTS)} manifests, {len(errors)} errors")
    return int(bool(errors or diff_error))


if __name__ == "__main__":
    sys.exit(main())
