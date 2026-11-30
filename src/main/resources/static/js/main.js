/**
 * HR Synergy — Core UI Logic
 * Lucide icon loader, responsive drawer, modal confirmations, live clock, client filtering, omni-search, and mobile nav.
 */
document.addEventListener('DOMContentLoaded', function () {
  // 1. Initialize Lucide Icons
  if (typeof lucide !== 'undefined') {
    lucide.createIcons();
  }

  // 2. Mobile Sidebar Drawer Toggle (Portal Shell)
  const mobileToggleBtn = document.getElementById('mobile-sidebar-toggle');
  const appSidebar = document.querySelector('.app-sidebar');
  const sidebarBackdrop = document.querySelector('.sidebar-backdrop');

  if (mobileToggleBtn && appSidebar) {
    mobileToggleBtn.addEventListener('click', function () {
      appSidebar.classList.toggle('open');
      if (sidebarBackdrop) sidebarBackdrop.classList.toggle('open');
    });
  }

  if (sidebarBackdrop && appSidebar) {
    sidebarBackdrop.addEventListener('click', function () {
      appSidebar.classList.remove('open');
      sidebarBackdrop.classList.remove('open');
    });
  }

  // 3. Public Website Mobile Navigation Toggle
  const publicMobileToggle = document.getElementById('public-mobile-toggle');
  const publicMobileMenu = document.getElementById('public-mobile-menu');
  if (publicMobileToggle && publicMobileMenu) {
    publicMobileToggle.addEventListener('click', function (e) {
      e.stopPropagation();
      publicMobileMenu.classList.toggle('open');
    });

    document.addEventListener('click', function (e) {
      if (!publicMobileMenu.contains(e.target) && e.target !== publicMobileToggle) {
        publicMobileMenu.classList.remove('open');
      }
    });
  }

  // 4. Live Clock for Attendance Widget (Single Source of Truth)
  const liveClockEl = document.getElementById('live-clock-time');
  const liveAmPmEl = document.getElementById('live-clock-ampm');
  if (liveClockEl) {
    function updateClock() {
      const now = new Date();
      let hours = now.getHours();
      const minutes = String(now.getMinutes()).padStart(2, '0');
      const seconds = String(now.getSeconds()).padStart(2, '0');
      const ampm = hours >= 12 ? 'PM' : 'AM';
      hours = hours % 12 || 12;
      const formattedHours = String(hours).padStart(2, '0');
      liveClockEl.textContent = `${formattedHours}:${minutes}:${seconds}`;
      if (liveAmPmEl) liveAmPmEl.textContent = ampm;
    }
    updateClock();
    setInterval(updateClock, 1000);
  }

  // 5. Global Table Search Filter Helper
  function filterTableRows(tableSelector, searchTerm) {
    const table = document.querySelector(tableSelector);
    if (!table) return;
    const rows = table.querySelectorAll('tbody tr');
    rows.forEach(function (row) {
      // Ignore empty-state row
      if (row.querySelector('.empty-state-ui') || row.cells.length === 1) return;
      const text = row.textContent.toLowerCase();
      row.style.display = text.includes(searchTerm) ? '' : 'none';
    });
  }

  const clientSearchInput = document.getElementById('client-table-search');
  if (clientSearchInput) {
    clientSearchInput.addEventListener('input', function (e) {
      const term = e.target.value.toLowerCase().trim();
      filterTableRows('.searchable-table', term);
      filterTableRows('.data-table-ui', term);
    });
  }

  // 6. Global Omni-Search (⌘K / Ctrl+K)
  const omniSearch = document.getElementById('global-omni-search');

  // Keyboard shortcut listener: Cmd+K / Ctrl+K
  document.addEventListener('keydown', function (e) {
    if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
      e.preventDefault();
      if (omniSearch) {
        omniSearch.focus();
        omniSearch.select();
      } else if (clientSearchInput) {
        clientSearchInput.focus();
        clientSearchInput.select();
      }
    } else if (e.key === 'Escape') {
      if (omniSearch && document.activeElement === omniSearch) {
        omniSearch.blur();
      }
      if (appSidebar && appSidebar.classList.contains('open')) {
        appSidebar.classList.remove('open');
        if (sidebarBackdrop) sidebarBackdrop.classList.remove('open');
      }
    }
  });

  if (omniSearch) {
    omniSearch.addEventListener('input', function (e) {
      const term = e.target.value.toLowerCase().trim();
      // If a data table is on the current screen, filter it in real-time
      filterTableRows('.data-table-ui', term);
      filterTableRows('.searchable-table', term);
    });

    // Enter key navigation shortcuts for rapid command navigation
    omniSearch.addEventListener('keydown', function (e) {
      if (e.key === 'Enter') {
        const query = omniSearch.value.toLowerCase().trim();
        const isAdmin = window.location.pathname.startsWith('/admin');
        const isJobseeker = window.location.pathname.startsWith('/jobseeker');

        if (isAdmin) {
          if (query.includes('emp') || query.includes('staff')) window.location.href = '/admin/employees';
          else if (query.includes('leave') || query.includes('time off')) window.location.href = '/admin/leaves';
          else if (query.includes('att') || query.includes('clock') || query.includes('shift')) window.location.href = '/admin/attendance';
          else if (query.includes('job') || query.includes('open') || query.includes('post')) window.location.href = '/admin/viewjob';
          else if (query.includes('app') || query.includes('candidate')) window.location.href = '/admin/appliedjobs';
          else if (query.includes('notice') || query.includes('bulletin')) window.location.href = '/admin/notices';
          else if (query.includes('enq') || query.includes('inquir')) window.location.href = '/admin/enquiries';
          else if (query.includes('feed') || query.includes('suggest')) window.location.href = '/admin/viewfeedback';
          else if (query.includes('griev') || query.includes('complaint')) window.location.href = '/admin/viewcomplaint';
          else if (query.includes('sec') || query.includes('pass')) window.location.href = '/admin/changeadminpwd';
        } else if (!isJobseeker) {
          if (query.includes('att') || query.includes('clock') || query.includes('punch')) window.location.href = '/user/attendance';
          else if (query.includes('leave') || query.includes('time off')) window.location.href = '/user/leaves';
          else if (query.includes('job') || query.includes('career')) window.location.href = '/user/viewjobs';
          else if (query.includes('app')) window.location.href = '/user/myapplications';
          else if (query.includes('prof') || query.includes('dossier')) window.location.href = '/user/viewprofile';
          else if (query.includes('event') || query.includes('bulletin')) window.location.href = '/user/events';
          else if (query.includes('feed') || query.includes('griev')) window.location.href = '/user/giveresponse';
          else if (query.includes('sec') || query.includes('pass')) window.location.href = '/user/changepwd';
        }
      }
    });
  }

  // 7. Password Match Validator (Client-side instant feedback)
  const pwdForms = document.querySelectorAll('form[action$="/changepwd"], form[action$="/changeadminpwd"]');
  pwdForms.forEach(function (form) {
    const newPwd = form.querySelector('input[name="newpassword"]');
    const confPwd = form.querySelector('input[name="confirmpassword"]');
    if (newPwd && confPwd) {
      function validateMatch() {
        if (confPwd.value && newPwd.value !== confPwd.value) {
          confPwd.setCustomValidity('Passwords do not match');
        } else {
          confPwd.setCustomValidity('');
        }
      }
      newPwd.addEventListener('input', validateMatch);
      confPwd.addEventListener('input', validateMatch);
    }
  });

  // 8. Destructive Action Confirmation Handler
  document.querySelectorAll('[data-confirm]').forEach(function (el) {
    el.addEventListener('click', function (e) {
      const message = el.getAttribute('data-confirm') || 'Are you sure you want to proceed?';
      if (!confirm(message)) {
        e.preventDefault();
      }
    });
  });

  // 9. Dynamic Active Navigation Item Highlighter (Matches Current Browser URL)
  const currentPath = window.location.pathname;
  const navLinks = document.querySelectorAll('.app-sidebar .sidebar-nav-item');
  if (navLinks.length > 0 && currentPath) {
    // Route aliases mapping to sidebar nav target
    const routeAliases = {
      '/admin/postjob': '/admin/viewjob',
      '/admin/editjob': '/admin/viewjob',
      '/admin/employees/add': '/admin/employees',
      '/admin/employees/edit': '/admin/employees',
      '/admin/notices/add': '/admin/notices',
      '/user/applyjob': '/user/viewjobs',
      '/user/apply': '/user/viewjobs',
      '/jobseeker/jobs': '/user/viewjobs',
      '/jobseeker/applications': '/user/myapplications'
    };

    let targetPath = currentPath;
    for (const [prefix, aliasTarget] of Object.entries(routeAliases)) {
      if (currentPath.startsWith(prefix)) {
        targetPath = aliasTarget;
        break;
      }
    }

    let bestMatch = null;
    let longestMatchLen = 0;

    navLinks.forEach(function (link) {
      const href = link.getAttribute('href');
      if (!href || href === '#' || href.includes('logout')) return;

      const cleanHref = href.split('?')[0].split('#')[0];
      
      // Exact match against targetPath or currentPath has highest priority
      if (targetPath === cleanHref || currentPath === cleanHref) {
        bestMatch = link;
        longestMatchLen = 9999;
      } 
      // Sub-route match (e.g. /admin/employees/add matches /admin/employees)
      else if (
        cleanHref !== '/admin/admindashboard' && 
        cleanHref !== '/user/userdash' && 
        cleanHref !== '/jobseeker/dashboard' &&
        targetPath.startsWith(cleanHref) &&
        cleanHref.length > longestMatchLen
      ) {
        bestMatch = link;
        longestMatchLen = cleanHref.length;
      }
    });

    if (bestMatch) {
      navLinks.forEach(function (l) { l.classList.remove('active'); });
      bestMatch.classList.add('active');
    }
  }
});

/**
 * Demo Credentials Filler Helper for Presentation
 */
function fillDemoAdmin() {
  const userField = document.getElementById('adminid') || document.getElementById('emailaddress');
  const passField = document.getElementById('password');
  if (userField) userField.value = 'admin';
  if (passField) passField.value = 'admin123';
}

function fillDemoEmployee() {
  const userField = document.getElementById('emailaddress');
  const passField = document.getElementById('password');
  if (userField) userField.value = 'john.doe@hrsynergy.com';
  if (passField) passField.value = 'admin123';
}

function fillDemoJobseeker() {
  const userField = document.getElementById('emailaddress');
  const passField = document.getElementById('password');
  if (userField) userField.value = 'maya.lin@example.com';
  if (passField) passField.value = 'admin123';
}
