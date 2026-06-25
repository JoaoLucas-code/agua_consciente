/* =====================================================
   ÁGUA CONSCIENTE — Main JS
   ===================================================== */

document.addEventListener('DOMContentLoaded', function () {

  // ===== SIDEBAR ACTIVE LINK =====
  const currentPath = window.location.pathname;
  document.querySelectorAll('.sidebar .nav-link').forEach(link => {
    const href = link.getAttribute('href');
    if (href && (currentPath === href || (href !== '/' && currentPath.startsWith(href)))) {
      link.classList.add('active');
    }
  });

  // ===== MOBILE SIDEBAR TOGGLE =====
  const sidebarToggle = document.getElementById('sidebarToggle');
  const sidebar = document.getElementById('mainSidebar');
  const overlay = document.getElementById('sidebarOverlay');

  if (sidebarToggle && sidebar) {
    sidebarToggle.addEventListener('click', () => {
      sidebar.classList.toggle('open');
      overlay && overlay.classList.toggle('active');
    });
  }

  if (overlay) {
    overlay.addEventListener('click', () => {
      sidebar && sidebar.classList.remove('open');
      overlay.classList.remove('active');
    });
  }

  // ===== AUTO-DISMISS ALERTS =====
  document.querySelectorAll('.alert:not(.alert-permanent)').forEach(alert => {
    setTimeout(() => {
      if (alert && alert.parentNode) {
        alert.style.transition = 'opacity .4s';
        alert.style.opacity = '0';
        setTimeout(() => alert.remove(), 400);
      }
    }, 5000);
  });

  // ===== TOOLTIPS (Bootstrap) =====
  const tooltipEls = document.querySelectorAll('[data-bs-toggle="tooltip"]');
  if (typeof bootstrap !== 'undefined') {
    tooltipEls.forEach(el => new bootstrap.Tooltip(el));
  }

  // ===== CONFIRM DELETE =====
  document.querySelectorAll('.btn-confirm-delete').forEach(btn => {
    btn.addEventListener('click', function (e) {
      const msg = this.dataset.confirm || 'Tem certeza que deseja excluir?';
      if (!confirm(msg)) e.preventDefault();
    });
  });

  // ===== CHAT: auto-scroll to bottom =====
  const chatMessages = document.getElementById('chatMessages');
  if (chatMessages) {
    chatMessages.scrollTop = chatMessages.scrollHeight;
  }

  // ===== CHAR COUNTER for textarea =====
  document.querySelectorAll('textarea[maxlength]').forEach(textarea => {
    const max = parseInt(textarea.getAttribute('maxlength'));
    const counter = document.createElement('small');
    counter.className = 'text-muted char-counter';
    counter.textContent = `0/${max}`;
    textarea.parentNode.appendChild(counter);

    textarea.addEventListener('input', () => {
      const len = textarea.value.length;
      counter.textContent = `${len}/${max}`;
      counter.className = len > max * 0.9 ? 'text-danger char-counter' : 'text-muted char-counter';
    });
  });

  // ===== LOADING BUTTON =====
  document.querySelectorAll('form.form-loading').forEach(form => {
    form.addEventListener('submit', function () {
      const btn = this.querySelector('[type="submit"]');
      if (btn) {
        btn.disabled = true;
        btn.innerHTML = '<span class="loading-spinner me-2"></span>Aguarde...';
      }
    });
  });

  // ===== NUMBER FORMATTING =====
  document.querySelectorAll('.format-number').forEach(el => {
    const n = parseFloat(el.textContent);
    if (!isNaN(n)) el.textContent = n.toLocaleString('pt-BR');
  });

});

// ===== TOAST NOTIFICATION =====
function showToast(message, type = 'success', duration = 4000) {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.style.cssText = 'position:fixed;top:80px;right:20px;z-index:9999;display:flex;flex-direction:column;gap:8px;';
    document.body.appendChild(container);
  }

  const icons = { success: 'fa-check-circle', danger: 'fa-exclamation-circle', warning: 'fa-exclamation-triangle', info: 'fa-info-circle' };
  const toast = document.createElement('div');
  toast.className = `alert alert-${type} fade-in`;
  toast.style.cssText = 'min-width:280px;max-width:380px;box-shadow:0 8px 24px rgba(0,0,0,.15);';
  toast.innerHTML = `<i class="fas ${icons[type] || icons.info} me-2"></i>${message}`;
  container.appendChild(toast);

  setTimeout(() => {
    toast.style.transition = 'opacity .3s';
    toast.style.opacity = '0';
    setTimeout(() => toast.remove(), 300);
  }, duration);
}
