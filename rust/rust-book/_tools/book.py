"""Shared helpers: page -> folder mapping from SUMMARY.md order."""
import re, urllib.request, pathlib
RAW = "https://raw.githubusercontent.com/cognitive-engineering-lab/rust-book/main/"
CACHE = pathlib.Path("/tmp/claude-1000/rust-book-dl")  # scratch: downloads + work files
BOOK = pathlib.Path("/home/sonbui/Learning/java/learning/rust/rust-book")

def fetch(rel):
    p = CACHE / rel
    if not p.exists():
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_bytes(urllib.request.urlopen(RAW + rel).read())
    return p.read_text()

def pages():
    return re.findall(r"\(([a-z0-9-]+)\.md\)", fetch("src/SUMMARY.md"))

def folder(name):
    if name in ("experiment-intro", "title-page", "foreword") or name.startswith("ch00"):
        return "00-front-matter"
    if name.startswith("appendix"):
        return "appendix"
    m = re.match(r"ch(\d\d)-", name)
    if m:
        intro = next(p for p in pages() if p.startswith(f"ch{m.group(1)}-00-"))
        return intro.replace("-00-", "-", 1)
    return name  # end-of-experiment
