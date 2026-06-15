// ── Quantity Control ──────────────────────────────────────
document.querySelectorAll('.qty-btn').forEach(btn => {
    btn.addEventListener('click', function () {
        const input = this.closest('.qty-control').querySelector('.qty-input');
        let val = parseInt(input.value) || 1;
        if (this.dataset.action === 'inc') val++;
        if (this.dataset.action === 'dec') val = Math.max(1, val - 1);
        input.value = val;
    });
});

// ── Payment Method Selection ──────────────────────────────
document.querySelectorAll('.payment-method-card').forEach(card => {
    card.addEventListener('click', function () {
        document.querySelectorAll('.payment-method-card').forEach(c => c.classList.remove('selected'));
        this.classList.add('selected');
        this.querySelector('input[type="radio"]').checked = true;
    });
});

// ── Auto-dismiss Alerts ───────────────────────────────────
setTimeout(() => {
    document.querySelectorAll('.alert-auto-dismiss').forEach(el => {
        el.style.transition = 'opacity 0.5s';
        el.style.opacity = '0';
        setTimeout(() => el.remove(), 500);
    });
}, 4000);

// ── Confirm Delete ────────────────────────────────────────
document.querySelectorAll('[data-confirm]').forEach(el => {
    el.addEventListener('click', function (e) {
        if (!confirm(this.dataset.confirm || 'Are you sure?')) {
            e.preventDefault();
        }
    });
});

// ── Book Card Click (navigate) ────────────────────────────
document.querySelectorAll('.book-card[data-href]').forEach(card => {
    card.addEventListener('click', function () {
        window.location.href = this.dataset.href;
    });
});
