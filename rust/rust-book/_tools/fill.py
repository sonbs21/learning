"""fill.py <page>: read dl/work/<page>.vi.md, replace {{CODE n ...}} with verbatim blocks, write into book folder."""
import re, sys, json
from book import CACHE, BOOK, folder
page = sys.argv[1]
work = CACHE / "work"
blocks = json.loads((work / f"{page}.blocks.json").read_text())
vi = (work / f"{page}.vi.md").read_text()
used = set()
FERRIS = {
    "does_not_compile": ("does_not_compile.svg", "Ferris với dấu chấm hỏi", "Code này không biên dịch được!"),
    "panics": ("panics.svg", "Ferris giơ hai tay lên", "Code này bị panic!"),
    "not_desired_behavior": ("not_desired_behavior.svg", "Ferris nhún vai", "Code này không cho ra hành vi mong muốn."),
}
def rep(m):
    n = int(m.group(1)); used.add(n)
    for key, (img, alt, txt) in FERRIS.items():
        if key in m.group(2):
            return f"> ![{alt}](https://rust-book.cs.brown.edu/img/ferris/{img}) *{txt}*\n\n{blocks[n]}"
    return blocks[n]
out = re.sub(r"\{\{CODE (\d+)([^}]*)\}\}", rep, vi)
missing = set(range(len(blocks))) - used
assert not missing, f"code blocks not placed: {sorted(missing)}"
dest = BOOK / folder(page) / f"{page}.md"
dest.parent.mkdir(parents=True, exist_ok=True)
dest.write_text(out)
print(dest)
