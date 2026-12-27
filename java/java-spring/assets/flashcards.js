// Reusable flashcard widget for retrieval practice (tự nhớ lại rồi mới xem đáp án).
// Usage: <div class="cards" data-cards="deck-id"></div>
//        <script type="application/json" id="deck-id">[{ "q": "...", "a": "<html>", "src": "0030-transactional.html", "label": "bài 30" }]</script>
//        <script src="../assets/flashcards.js"></script>
// Self-ratings are kept in localStorage under "flashcards:<deck-id>" (per browser, optional).
(function () {
  const css = `
  .card { border: 1px solid var(--rule); border-radius: 8px; padding: .8rem 1rem; margin: 1rem 0; }
  .card.hidden { display: none; }
  .card p.card-q { margin: 0 0 .6rem; }
  .card .card-a { display: none; border-top: 1px dashed var(--rule); margin-top: .6rem; padding-top: .6rem; }
  .card.open .card-a { display: block; }
  .card button { font: inherit; font-size: .9rem; color: var(--fg); background: var(--bg);
    border: 1px solid var(--rule); border-radius: 6px; padding: .35rem .7rem; margin: .4rem .4rem 0 0; cursor: pointer; }
  .card button:hover { border-color: var(--accent); }
  .card button.on { border-color: var(--accent); background: var(--accent-soft); font-weight: 600; }
  .card .card-src { font-size: .85rem; color: var(--muted); }
  .card[data-rate="nho"] { border-left: 4px solid var(--ok); }
  .card[data-rate="lomo"] { border-left: 4px solid var(--accent); }
  .card[data-rate="quen"] { border-left: 4px solid var(--bad); }
  .cards-bar { position: sticky; top: 0; background: var(--bg); padding: .5rem 0; border-bottom: 1px solid var(--rule); z-index: 1; }
  .cards-bar button { font: inherit; font-size: .85rem; margin: .2rem .4rem .2rem 0; padding: .25rem .6rem; cursor: pointer;
    color: var(--fg); background: var(--bg); border: 1px solid var(--rule); border-radius: 6px; }
  .cards-bar span { font-size: .9rem; color: var(--muted); margin-left: .3rem; }`;
  const style = document.createElement("style");
  style.textContent = css;
  document.head.appendChild(style);

  const RATES = [["nho", "Nhớ rõ"], ["lomo", "Lơ mơ"], ["quen", "Quên"]];

  function load(key) {
    try { return JSON.parse(localStorage.getItem(key)) || {}; } catch (e) { return {}; }
  }
  function save(key, value) {
    try { localStorage.setItem(key, JSON.stringify(value)); } catch (e) { /* bộ nhớ trình duyệt bị chặn: vẫn dùng được, chỉ không nhớ */ }
  }

  document.querySelectorAll(".cards[data-cards]").forEach((root) => {
    const id = root.dataset.cards;
    const key = "flashcards:" + id;
    const data = JSON.parse(document.getElementById(id).textContent);
    const rates = load(key);
    const cards = [];

    const bar = document.createElement("div");
    bar.className = "cards-bar";
    const all = document.createElement("button");
    all.type = "button"; all.textContent = "Hiện tất cả";
    const weak = document.createElement("button");
    weak.type = "button"; weak.textContent = "Chỉ ôn câu Lơ mơ / Quên / chưa chấm";
    const reset = document.createElement("button");
    reset.type = "button"; reset.textContent = "Xoá kết quả tự chấm";
    const tally = document.createElement("span");
    bar.append(all, weak, reset, tally);
    root.appendChild(bar);

    function refresh() {
      const n = { nho: 0, lomo: 0, quen: 0 };
      Object.values(rates).forEach((r) => { if (n[r] !== undefined) n[r]++; });
      tally.textContent = `Nhớ rõ ${n.nho} · Lơ mơ ${n.lomo} · Quên ${n.quen} · Chưa chấm ${data.length - n.nho - n.lomo - n.quen} / ${data.length}`;
    }

    data.forEach((item, i) => {
      const card = document.createElement("div");
      card.className = "card";
      if (rates[i]) card.dataset.rate = rates[i];
      const q = document.createElement("p");
      q.className = "card-q";
      q.innerHTML = `<strong>${i + 1}.</strong> ${item.q}`;
      const show = document.createElement("button");
      show.type = "button"; show.textContent = "Tôi đã tự trả lời. Hiện đáp án";
      show.addEventListener("click", () => card.classList.toggle("open"));
      const a = document.createElement("div");
      a.className = "card-a";
      a.innerHTML = item.a + (item.src ? `<p class="card-src">Học lại: <a href="${item.src}">${item.label || item.src}</a></p>` : "");
      RATES.forEach(([code, text]) => {
        const b = document.createElement("button");
        b.type = "button"; b.textContent = text;
        if (rates[i] === code) b.classList.add("on");
        b.addEventListener("click", () => {
          rates[i] = code; card.dataset.rate = code; save(key, rates);
          a.querySelectorAll("button").forEach((x) => x.classList.toggle("on", x === b));
          refresh();
        });
        a.appendChild(b);
      });
      card.append(q, show, a);
      root.appendChild(card);
      cards.push(card);
    });

    all.addEventListener("click", () => cards.forEach((c) => c.classList.remove("hidden")));
    weak.addEventListener("click", () => cards.forEach((c, i) => c.classList.toggle("hidden", rates[i] === "nho")));
    reset.addEventListener("click", () => {
      Object.keys(rates).forEach((k) => delete rates[k]); save(key, rates);
      cards.forEach((c) => { delete c.dataset.rate; c.classList.remove("hidden", "open");
        c.querySelectorAll(".on").forEach((x) => x.classList.remove("on")); });
      refresh();
    });
    refresh();
  });
})();
