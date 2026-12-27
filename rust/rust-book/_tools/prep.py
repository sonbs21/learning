"""prep.py <page>: expand mdBook includes, then split into skeleton (prose) + code blocks.
Writes dl/work/<page>.skel.md and dl/work/<page>.blocks.json."""
import re, sys, json, posixpath
from book import fetch, CACHE

def include(path, spec, rustdoc):
    text = fetch(posixpath.normpath("src/" + path))
    lines = text.split("\n")
    if spec and re.fullmatch(r"\d*:?\d*", spec):
        a, _, b = spec.partition(":")
        lines = lines[(int(a) - 1 if a else 0):(int(b) if b else None)] if ":" in spec else lines[int(a) - 1:int(a)]
    elif spec:
        out, on = [], False
        for l in lines:
            if re.search(rf"ANCHOR_END: {re.escape(spec)}\b", l): on = False; continue
            if re.search(rf"ANCHOR: {re.escape(spec)}\b", l): on = True; continue
            if on: out.append(l)
        lines = out
    lines = [l for l in lines if not re.search(r"ANCHOR(_END)?:", l)]
    return "\n".join(lines).rstrip("\n")

def expand(md):
    return re.sub(r"\{\{#(rustdoc_include|include) ([^}:]+)(?::([^}]*))?\}\}",
                  lambda m: include(m.group(2).strip(), (m.group(3) or "").strip(), m.group(1) == "rustdoc_include"), md)

def main(page):
    md = fetch(f"src/{page}.md")
    md = expand(md)
    md = re.sub(r"<!--\s*ignore\s*-->", "", md)
    md = re.sub(r"<!--.*?-->\n?", "", md, flags=re.S)
    def anchor(m):
        slug = re.sub(r"[^\w\s-]", "", m.group(2).lower()).strip().replace(" ", "-")
        return f'<a id="{slug}"></a>\n\n{m.group(1)} {m.group(2)}'
    md = re.sub(r"^(#{2,4}) (.+)$", anchor, md, flags=re.M)
    refs = dict(re.findall(r"^\[([^\]]+)\]:\s*(\S+)\s*$", md, flags=re.M))
    md = re.sub(r"^\[[^\]]+\]:\s*\S+\s*$\n?", "", md, flags=re.M)
    md = re.sub(r"\[([^\]]+)\]\[([^\]]*)\]", lambda m: f"[{m.group(1)}]({refs.get(m.group(2) or m.group(1), m.group(2))})", md)
    md = re.sub(r"\]\(([a-z0-9-]+)\.html(#[^)]*)?\)", lambda m: f"]({m.group(1)}.md{m.group(2) or ''})", md)
    md = re.sub(r"\{\{#quiz [^}]*\}\}", f"> *Ghi chú của người dịch: trang gốc có một bài quiz tương tác ở đây. Hãy làm quiz trên [trang gốc](https://rust-book.cs.brown.edu/{page}.html).*", md)
    def listing(m):
        a = dict(re.findall(r'([\w-]+)="([^"]*)"', m.group(1)))
        parts = [f"**Listing {a['number']}**"] if "number" in a else []
        if "file-name" in a: parts.append(f"*Tên file: {a['file-name']}*")
        if "caption" in a: parts.append(a["caption"])
        return " — ".join(parts)
    md = re.sub(r"<Listing([^>]*)>", listing, md)
    md = re.sub(r"\n?</Listing>\n?", "\n", md)
    md = re.sub(r'<span class="filename">Filename: ([^<]*)</span>', r"*Tên file: \1*", md)
    blocks = []
    def code(m):
        info = m.group(1)
        body = m.group(2)
        if info.startswith("aquascope") or ",ignore" in info or ",does_not_compile" in info or "rust," in info:
            lang = "rust"
            if info.startswith("aquascope"):
                body = "\n".join(l[1:] if l.startswith("#") else l for l in body.split("\n"))
                body = re.sub(r"`\[[^\]]*\]`", "", body)
        else:
            lang = info
        blocks.append(f"```{lang}\n{body}\n```")
        tag = ""
        if "does_not_compile" in info: tag = " does_not_compile"
        elif "panics" in info: tag = " panics"
        elif "not_desired_behavior" in info: tag = " not_desired_behavior"
        return f"{{{{CODE {len(blocks) - 1}{tag} {info}}}}}"
    md = re.sub(r"^```([^\n]*)\n(.*?)\n```", code, md, flags=re.S | re.M)
    md = re.sub(r"\n{3,}", "\n\n", md)
    work = CACHE / "work"; work.mkdir(exist_ok=True)
    (work / f"{page}.skel.md").write_text(md)
    (work / f"{page}.blocks.json").write_text(json.dumps(blocks, ensure_ascii=False, indent=0))
    print(md)

main(sys.argv[1])
