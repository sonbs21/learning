// Quiz component: <div class="q" data-why="explanation"><div class="opts"><button data-ok>..</button>..</div><div class="fb"></div></div>
document.querySelectorAll('.q').forEach(q => {
  const fb = q.querySelector('.fb');
  q.querySelectorAll('.opts button').forEach(b => b.addEventListener('click', () => {
    const ok = b.hasAttribute('data-ok');
    q.querySelectorAll('.opts button').forEach(x => x.classList.remove('right', 'wrong'));
    b.classList.add(ok ? 'right' : 'wrong');
    fb.className = 'fb ' + (ok ? 'ok' : 'no');
    fb.textContent = ok ? '✓ ' + q.dataset.why : '✗ Chưa đúng — đọc lại câu, thử phương án khác.';
  }));
});
