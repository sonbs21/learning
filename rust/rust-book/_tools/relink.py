"""relink.py: move flat files into folders and rewrite in-book links to relative paths. Idempotent."""
import re, os
from book import BOOK, pages, folder
known = set(pages())
for f in list(BOOK.glob("*.md")):
    if f.stem in known:
        d = BOOK / folder(f.stem); d.mkdir(exist_ok=True); f.rename(d / f.name)
for f in BOOK.rglob("*.md"):
    src = f.read_text()
    def rep(m):
        name = m.group(1)
        if name not in known: return m.group(0)
        rel = os.path.relpath(BOOK / folder(name) / f"{name}.md", f.parent)
        return f"]({rel}{m.group(2) or ''})"
    new = re.sub(r"\]\((?:\.\./[^/)]+/)?([a-z0-9-]+)\.md(#[^)]*)?\)", rep, src)
    if new != src: f.write_text(new)
print(sorted(str(p.relative_to(BOOK)) for p in BOOK.rglob("*.md")))
