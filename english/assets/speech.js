// Speech component (Web Speech API).
// <button class="say" data-text="...">  → reads text aloud (en-US).
// Speech.check(targetText, outEl)      → listens via mic, marks which target words were heard.
const Speech = (() => {
  const norm = s => s.toLowerCase().replace(/[^a-z0-9'# ]/g, ' ').split(/\s+/).filter(Boolean);
  function say(text, rate = 0.9) {
    if (!('speechSynthesis' in window)) return alert('Trình duyệt không hỗ trợ đọc to.');
    speechSynthesis.cancel();
    const u = new SpeechSynthesisUtterance(text);
    u.lang = 'en-US'; u.rate = rate;
    const v = speechSynthesis.getVoices().find(v => v.lang === 'en-US');
    if (v) u.voice = v;
    speechSynthesis.speak(u);
  }
  function check(target, out) {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) { out.textContent = 'Trình duyệt này không nhận giọng nói — hãy dùng Chrome, hoặc tự ghi âm bằng điện thoại và nghe lại.'; return; }
    const r = new SR(); r.lang = 'en-US'; r.interimResults = false;
    out.textContent = '🎙 Đang nghe… hãy nói.';
    r.onresult = e => {
      const heard = e.results[0][0].transcript;
      const got = new Set(norm(heard));
      const words = norm(target);
      const hits = words.filter(w => got.has(w)).length;
      out.innerHTML = 'Máy nghe được: <em>“' + heard.replace(/</g, '&lt;') + '”</em><br>' +
        words.map(w => `<span class="${got.has(w) ? 'hit' : 'miss'}">${w}</span>`).join(' ') +
        `<br>${hits}/${words.length} từ khớp. Từ gạch đỏ: nghe mẫu rồi nói lại chậm, rõ phần đuôi từ.`;
    };
    r.onerror = e => { out.textContent = 'Lỗi micro: ' + e.error + '. Kiểm tra quyền truy cập micro.'; };
    r.start();
  }
  document.addEventListener('click', e => {
    const b = e.target.closest('.say');
    if (b) say(b.dataset.text || document.getElementById(b.dataset.from).textContent);
  });
  return { say, check };
})();
