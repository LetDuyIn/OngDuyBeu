/* ==========================================================================
   Ông Duy bếu - JS Quản trị v2 (thuần, gọn, progressive enhancement)
   Tất cả chức năng cốt lõi vẫn hoạt động khi tắt JS; JS làm trải nghiệm mượt hơn.
   ========================================================================== */
(function () {
    'use strict';

    var STORAGE_THEME = 'odb_admin_theme';
    var STORAGE_SIDEBAR = 'odb_admin_sidebar';
    var ctx = (document.body && document.body.getAttribute('data-ctx')) || '';

    function readStorage(key) {
        try { return window.localStorage.getItem(key); } catch (e) { return null; }
    }
    function writeStorage(key, val) {
        try { window.localStorage.setItem(key, val); } catch (e) { /* bỏ qua khi trình duyệt chặn */ }
    }

    // ---------- 1. Chế độ Sáng / Tối ----------
    var themeBtn = document.getElementById('theme-toggle');
    if (themeBtn) {
        themeBtn.addEventListener('click', function () {
            var current = document.documentElement.getAttribute('data-theme') === 'dark' ? 'dark' : 'light';
            var next = current === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', next);
            themeBtn.setAttribute('aria-pressed', String(next === 'dark'));
            writeStorage(STORAGE_THEME, next);
        });
    }

    // ---------- 2. Sidebar: thu gọn (desktop) / ngăn kéo (<= 1024px) ----------
    var shell = document.getElementById('app-shell');
    var sidebarToggle = document.getElementById('sidebar-toggle');
    var sidebarBackdrop = document.getElementById('sidebar-backdrop');
    var narrowMq = window.matchMedia('(max-width: 1024px)');

    function syncSidebar() {
        if (!shell || !sidebarToggle) { return; }
        var narrow = narrowMq.matches;
        var expanded = narrow
            ? shell.classList.contains('is-drawer-open')
            : !shell.classList.contains('is-collapsed');
        sidebarToggle.setAttribute('aria-expanded', String(expanded));
    }
    if (shell && !narrowMq.matches && readStorage(STORAGE_SIDEBAR) === 'collapsed') {
        shell.classList.add('is-collapsed');
    }
    if (sidebarToggle && shell) {
        sidebarToggle.addEventListener('click', function () {
            if (narrowMq.matches) {
                shell.classList.toggle('is-drawer-open');
            } else {
                var collapsed = shell.classList.toggle('is-collapsed');
                writeStorage(STORAGE_SIDEBAR, collapsed ? 'collapsed' : 'expanded');
            }
            syncSidebar();
        });
        if (sidebarBackdrop) {
            sidebarBackdrop.addEventListener('click', function () {
                shell.classList.remove('is-drawer-open');
                syncSidebar();
            });
        }
        if (narrowMq.addEventListener) {
            narrowMq.addEventListener('change', function () {
                shell.classList.remove('is-drawer-open');
                syncSidebar();
            });
        }
        syncSidebar();
    }

    // ---------- 3. Đóng các menu <details> (.action-menu, .user-menu) khi click ngoài hoặc ESC ----------
    function closeAllDetails(except) {
        var openMenus = document.querySelectorAll('details.action-menu[open], details.user-menu[open]');
        for (var i = 0; i < openMenus.length; i++) {
            if (openMenus[i] !== except) {
                openMenus[i].removeAttribute('open');
            }
        }
    }
    document.addEventListener('click', function (e) {
        var parentDetails = e.target && e.target.closest ? e.target.closest('details.action-menu, details.user-menu') : null;
        if (!parentDetails) {
            closeAllDetails(null);
        }
    });
    document.addEventListener('toggle', function (e) {
        var el = e.target;
        if (el && el.tagName === 'DETAILS' && el.open &&
            (el.classList.contains('action-menu') || el.classList.contains('user-menu'))) {
            closeAllDetails(el);
        }
    }, true);

    // ---------- 4. Tự động lọc khi đổi dropdown (.js-auto-submit) ----------
    document.addEventListener('change', function (e) {
        var target = e.target;
        if (target && target.classList && target.classList.contains('js-auto-submit') && target.form) {
            target.form.submit();
        }
    });

    // ---------- 5. Toast: đóng thủ công & tự ẩn ----------
    document.querySelectorAll('.toast').forEach(function (toast) {
        var hasUndo = !!toast.querySelector('.toast__undo');
        var delay = hasUndo ? 9000 : 5000;
        var timer = window.setTimeout(function () { toast.remove(); }, delay);
        toast.addEventListener('mouseenter', function () { window.clearTimeout(timer); });
        toast.addEventListener('focusin', function () { window.clearTimeout(timer); });
    });
    document.addEventListener('click', function (e) {
        var closeBtn = e.target && e.target.closest ? e.target.closest('.toast__close, .alert__close') : null;
        if (closeBtn) {
            var box = closeBtn.closest('.toast, .alert');
            if (box) { box.remove(); }
        }
    });

    // ---------- 6. Hộp thoại xác nhận chuẩn (data-confirm) ----------
    function trapFocusModal(backdrop, modal, onClose) {
        var lastFocus = document.activeElement;
        function close() {
            backdrop.remove();
            document.removeEventListener('keydown', onKey);
            if (lastFocus && typeof lastFocus.focus === 'function') { lastFocus.focus(); }
            if (onClose) { onClose(); }
        }
        function onKey(e) {
            if (e.key === 'Escape') {
                e.preventDefault();
                close();
                return;
            }
            if (e.key === 'Tab') {
                var focusables = modal.querySelectorAll('button:not([disabled]), input:not([disabled]), a[href]');
                if (!focusables.length) { return; }
                var first = focusables[0];
                var last = focusables[focusables.length - 1];
                if (e.shiftKey && document.activeElement === first) {
                    e.preventDefault(); last.focus();
                } else if (!e.shiftKey && document.activeElement === last) {
                    e.preventDefault(); first.focus();
                }
            }
        }
        backdrop.addEventListener('click', function (e) {
            if (e.target === backdrop) { close(); }
        });
        document.addEventListener('keydown', onKey);
        return close;
    }

    function openConfirm(title, message, okLabel, isDanger, onOk) {
        var backdrop = document.createElement('div');
        backdrop.className = 'modal-backdrop';
        backdrop.innerHTML =
            '<div class="modal" role="alertdialog" aria-modal="true" aria-labelledby="cfm-title" aria-describedby="cfm-desc">' +
            '<div class="modal__head"><h2 class="modal__title" id="cfm-title"></h2></div>' +
            '<p class="modal__text" id="cfm-desc"></p>' +
            '<div class="modal__actions">' +
            '<button type="button" class="btn btn--secondary" data-act="cancel">Hủy</button>' +
            '<button type="button" class="btn" data-act="ok"></button>' +
            '</div></div>';

        var modal = backdrop.querySelector('.modal');
        backdrop.querySelector('#cfm-title').textContent = title || 'Xác nhận thao tác';
        backdrop.querySelector('#cfm-desc').textContent = message;
        var okBtn = backdrop.querySelector('[data-act="ok"]');
        okBtn.textContent = okLabel || 'Đồng ý';
        okBtn.classList.add(isDanger ? 'btn--danger' : 'btn--primary');

        var close = trapFocusModal(backdrop, modal);
        backdrop.querySelector('[data-act="cancel"]').addEventListener('click', close);
        okBtn.addEventListener('click', function () { close(); onOk(); });
        document.body.appendChild(backdrop);
        backdrop.querySelector('[data-act="cancel"]').focus();
    }

    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form || form.dataset.confirmed === '1') { return; }
        var submitter = e.submitter || null;
        var msg = form.getAttribute('data-confirm') || (submitter && submitter.getAttribute('data-confirm'));
        if (!msg) { return; }
        e.preventDefault();
        closeAllDetails(null);
        var title = form.getAttribute('data-confirm-title') || 'Xác nhận thao tác';
        var okLabel = form.getAttribute('data-confirm-ok') || 'Đồng ý';
        var danger = form.getAttribute('data-confirm-danger') !== 'false';
        openConfirm(title, msg, okLabel, danger, function () {
            form.dataset.confirmed = '1';
            if (form.requestSubmit && submitter) {
                form.requestSubmit(submitter);
            } else {
                form.submit();
            }
        });
    });

    // ---------- 7. Hộp thoại Xóa vĩnh viễn tài khoản (yêu cầu gõ đúng username) ----------
    document.addEventListener('click', function (e) {
        var trigger = e.target && e.target.closest ? e.target.closest('[data-hard-delete]') : null;
        if (!trigger) { return; }
        e.preventDefault();
        closeAllDetails(null);

        var username = trigger.getAttribute('data-username') || '';
        var fullName = trigger.getAttribute('data-fullname') || username;
        var actionUrl = trigger.getAttribute('data-action-url') || '';
        var userId = trigger.getAttribute('data-user-id') || '';
        var csrfToken = trigger.getAttribute('data-csrf') || '';

        var backdrop = document.createElement('div');
        backdrop.className = 'modal-backdrop';
        backdrop.innerHTML =
            '<div class="modal" role="dialog" aria-modal="true" aria-labelledby="hd-title">' +
            '<div class="modal__head"><h2 class="modal__title" id="hd-title">Xóa vĩnh viễn tài khoản</h2></div>' +
            '<p class="modal__text" id="hd-desc"></p>' +
            '<form method="post">' +
            '<input type="hidden" name="action" value="delete">' +
            '<input type="hidden" name="id">' +
            '<input type="hidden" name="csrfToken">' +
            '<div class="form-group mb-0">' +
            '<label class="form-label" for="hd-input">Nhập chính xác tên đăng nhập <strong class="mono" id="hd-expected"></strong> để xác nhận:</label>' +
            '<input class="form-control mono" id="hd-input" name="confirmUsername" type="text" autocomplete="off" required>' +
            '</div>' +
            '<div class="modal__actions">' +
            '<button type="button" class="btn btn--secondary" data-act="cancel">Hủy</button>' +
            '<button type="submit" class="btn btn--danger" data-act="submit" disabled>Xóa vĩnh viễn</button>' +
            '</div></form></div>';

        var modal = backdrop.querySelector('.modal');
        var form = backdrop.querySelector('form');
        form.setAttribute('action', actionUrl);
        form.querySelector('input[name="id"]').value = userId;
        form.querySelector('input[name="csrfToken"]').value = csrfToken;
        backdrop.querySelector('#hd-desc').textContent =
            'Hành động này sẽ xóa vĩnh viễn tài khoản "' + fullName + '" (@' + username + ') và KHÔNG thể hoàn tác. Tài khoản đã có đơn hàng sẽ không thể xóa.';
        backdrop.querySelector('#hd-expected').textContent = username;

        var input = backdrop.querySelector('#hd-input');
        var submitBtn = backdrop.querySelector('[data-act="submit"]');
        input.addEventListener('input', function () {
            submitBtn.disabled = input.value.trim() !== username;
        });

        var close = trapFocusModal(backdrop, modal);
        backdrop.querySelector('[data-act="cancel"]').addEventListener('click', close);
        document.body.appendChild(backdrop);
        input.focus();
    });

    // ---------- 8. Ngăn kéo Sửa nhanh món ăn (Drawer) ----------
    var drawerBackdrop = document.getElementById('quick-edit-drawer');
    if (drawerBackdrop) {
        var drawerCloseBtns = drawerBackdrop.querySelectorAll('[data-drawer-close]');
        function closeDrawer() {
            drawerBackdrop.hidden = true;
        }
        drawerCloseBtns.forEach(function (btn) { btn.addEventListener('click', closeDrawer); });
        drawerBackdrop.addEventListener('click', function (e) {
            if (e.target === drawerBackdrop) { closeDrawer(); }
        });
        document.addEventListener('click', function (e) {
            var btn = e.target && e.target.closest ? e.target.closest('[data-quick-edit]') : null;
            if (!btn) { return; }
            e.preventDefault();
            closeAllDetails(null);
            drawerBackdrop.querySelector('[name="id"]').value = btn.getAttribute('data-id') || '';
            var idDisplay = drawerBackdrop.querySelector('#qe-id-display');
            if (idDisplay) { idDisplay.value = btn.getAttribute('data-id') || ''; }
            drawerBackdrop.querySelector('[name="name"]').value = btn.getAttribute('data-name') || '';
            drawerBackdrop.querySelector('[name="price"]').value = btn.getAttribute('data-price') || '';
            drawerBackdrop.querySelector('[name="categories"]').value = btn.getAttribute('data-categories') || '';
            drawerBackdrop.querySelector('[name="imgUrl"]').value = btn.getAttribute('data-img') || '';
            drawerBackdrop.querySelector('[name="available"]').checked = btn.getAttribute('data-available') === 'true';
            drawerBackdrop.hidden = false;
            var nameInput = drawerBackdrop.querySelector('[name="name"]');
            if (nameInput) { nameInput.focus(); }
        });
        document.addEventListener('keydown', function (e) {
            if (e.key === 'Escape' && !drawerBackdrop.hidden) { closeDrawer(); }
        });
    }

    // ---------- 9. Tạo mật khẩu ngẫu nhiên (trang đổi mật khẩu tài khoản) ----------
    document.addEventListener('click', function (e) {
        var btn = e.target && e.target.closest ? e.target.closest('[data-gen-password]') : null;
        if (!btn) { return; }
        var chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789!@#$%';
        var out = '';
        if (window.crypto && window.crypto.getRandomValues) {
            var arr = new Uint32Array(12);
            window.crypto.getRandomValues(arr);
            for (var i = 0; i < arr.length; i++) { out += chars.charAt(arr[i] % chars.length); }
        } else {
            for (var j = 0; j < 12; j++) { out += chars.charAt(Math.floor(Math.random() * chars.length)); }
        }
        var p1 = document.getElementById('new-password');
        var p2 = document.getElementById('confirm-password');
        var preview = document.getElementById('generated-password-preview');
        if (p1) { p1.value = out; p1.type = 'text'; }
        if (p2) { p2.value = out; p2.type = 'text'; }
        if (preview) {
            preview.hidden = false;
            var codeEl = preview.querySelector('code');
            if (codeEl) { codeEl.textContent = out; }
        }
    });

    // ---------- 10. Tìm nhanh toàn cục (Ctrl+K) ----------
    var cmdkBackdrop = document.getElementById('cmdk-backdrop');
    var cmdkInput = document.getElementById('cmdk-input');
    var cmdkResults = document.getElementById('cmdk-results');
    var cmdkTrigger = document.getElementById('cmdk-trigger');
    var cmdkTimer = null;
    var cmdkIndex = -1;

    function openCmdk() {
        if (!cmdkBackdrop || !cmdkInput) { return; }
        closeAllDetails(null);
        cmdkBackdrop.hidden = false;
        cmdkInput.value = '';
        cmdkIndex = -1;
        renderCmdkHint();
        cmdkInput.focus();
    }
    function closeCmdk() {
        if (cmdkBackdrop) { cmdkBackdrop.hidden = true; }
    }
    function renderCmdkHint() {
        if (!cmdkResults) { return; }
        cmdkResults.innerHTML = '<div class="cmdk__empty">Gõ tên món ăn, mã đơn (vd: T001), tên hoặc username để nhảy nhanh...</div>';
    }
    function renderCmdkItems(items) {
        if (!cmdkResults) { return; }
        cmdkResults.innerHTML = '';
        cmdkIndex = -1;
        if (!items || !items.length) {
            var empty = document.createElement('div');
            empty.className = 'cmdk__empty';
            empty.textContent = 'Không tìm thấy kết quả phù hợp.';
            cmdkResults.appendChild(empty);
            return;
        }
        items.forEach(function (it) {
            var a = document.createElement('a');
            a.className = 'cmdk__item';
            a.href = it.url;
            var info = document.createElement('div');
            info.className = 'cell-media__info';
            var t = document.createElement('span');
            t.className = 'cell-media__title';
            t.textContent = it.title;
            var s = document.createElement('span');
            s.className = 'cell-media__sub';
            s.textContent = it.sub || '';
            info.appendChild(t);
            info.appendChild(s);
            var g = document.createElement('span');
            g.className = 'cmdk__group';
            g.textContent = it.group;
            a.appendChild(info);
            a.appendChild(g);
            cmdkResults.appendChild(a);
        });
    }

    if (cmdkTrigger) { cmdkTrigger.addEventListener('click', openCmdk); }
    if (cmdkBackdrop && cmdkInput) {
        cmdkBackdrop.addEventListener('click', function (e) {
            if (e.target === cmdkBackdrop) { closeCmdk(); }
        });
        cmdkInput.addEventListener('input', function () {
            window.clearTimeout(cmdkTimer);
            var q = cmdkInput.value.trim();
            if (!q) { renderCmdkHint(); return; }
            cmdkTimer = window.setTimeout(function () {
                fetch(ctx + '/admin/quick-search?q=' + encodeURIComponent(q), {
                    credentials: 'same-origin',
                    headers: { 'Accept': 'application/json' }
                })
                    .then(function (r) {
                        if (r.status === 401) {
                            window.location.reload();
                            return { items: [] };
                        }
                        return r.ok ? r.json() : { items: [] };
                    })
                    .then(function (data) { renderCmdkItems(data.items); })
                    .catch(function () { renderCmdkItems([]); });
            }, 180);
        });
        cmdkInput.addEventListener('keydown', function (e) {
            var links = cmdkResults ? cmdkResults.querySelectorAll('.cmdk__item') : [];
            if (e.key === 'Escape') { e.preventDefault(); closeCmdk(); }
            else if (e.key === 'ArrowDown' && links.length) {
                e.preventDefault();
                cmdkIndex = (cmdkIndex + 1) % links.length;
                links.forEach(function (el, idx) { el.classList.toggle('is-selected', idx === cmdkIndex); });
            } else if (e.key === 'ArrowUp' && links.length) {
                e.preventDefault();
                cmdkIndex = (cmdkIndex - 1 + links.length) % links.length;
                links.forEach(function (el, idx) { el.classList.toggle('is-selected', idx === cmdkIndex); });
            } else if (e.key === 'Enter' && cmdkIndex >= 0 && links[cmdkIndex]) {
                e.preventDefault();
                window.location.href = links[cmdkIndex].href;
            }
        });
    }

    document.addEventListener('keydown', function (e) {
        if ((e.ctrlKey || e.metaKey) && e.key && e.key.toLowerCase() === 'k') {
            e.preventDefault();
            if (cmdkBackdrop && cmdkBackdrop.hidden) { openCmdk(); } else { closeCmdk(); }
        } else if (e.key === 'Escape') {
            closeAllDetails(null);
            if (shell && shell.classList.contains('is-drawer-open')) {
                shell.classList.remove('is-drawer-open');
                syncSidebar();
            }
        }
    });
})();
