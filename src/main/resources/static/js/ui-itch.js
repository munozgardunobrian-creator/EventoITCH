document.addEventListener('DOMContentLoaded', () => {
    // 1. Efecto ripple al dar clic en botones
    document.addEventListener('click', (e) => {
        const btn = e.target.closest('.btn');
        if (!btn) return;

        const circle = document.createElement('span');
        const diameter = Math.max(btn.clientWidth, btn.clientHeight);
        const radius = diameter / 2;
        const rect = btn.getBoundingClientRect();

        circle.style.width = circle.style.height = `${diameter}px`;
        circle.style.left = `${e.clientX - rect.left - radius}px`;
        circle.style.top = `${e.clientY - rect.top - radius}px`;
        circle.classList.add('itch-ripple');

        const old = btn.querySelector('.itch-ripple');
        if (old) old.remove();
        btn.appendChild(circle);
    });

    // 2. Transición suave al cambiar de página en enlaces internos
    document.addEventListener('click', (e) => {
        const link = e.target.closest('a[href]');
        if (!link) return;

        const href = link.getAttribute('href');
        if (!href || href.startsWith('#') || href.startsWith('javascript:')
            || link.hasAttribute('download') || link.target === '_blank'
            || link.getAttribute('onclick')) {
            return;
        }

        e.preventDefault();
        document.body.classList.add('page-leaving');
        setTimeout(() => { window.location.href = link.href; }, 170);
    });
});