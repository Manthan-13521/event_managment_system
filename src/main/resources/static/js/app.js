(() => {
  const cards = [...document.querySelectorAll('.event-card')];
  const filters = [...document.querySelectorAll('.filter-chip')];
  const grid = document.querySelector('#eventGrid');
  const empty = document.querySelector('#emptyState');
  const count = document.querySelector('#resultCount');
  const search = document.querySelector('#eventSearch');
  const registerModal = document.querySelector('#registerModal');
  const signInModal = document.querySelector('#signInModal');
  const toast = document.querySelector('#toast');
  let selectedFilter = 'All';
  let selectedEvent = null;
  let toastTimer;
  let sortAscending = true;

  function applyFilters() {
    const term = search.value.trim().toLocaleLowerCase();
    let shown = 0;
    cards.forEach(card => {
      const matches = (selectedFilter === 'All' || card.dataset.category === selectedFilter)
        && (!term || card.dataset.title.includes(term) || card.dataset.category.toLocaleLowerCase().includes(term)
          || card.dataset.venue.toLocaleLowerCase().includes(term) || card.dataset.description.toLocaleLowerCase().includes(term));
      card.hidden = !matches;
      if (matches) shown++;
    });
    count.textContent = shown;
    empty.hidden = shown !== 0;
    grid.hidden = shown === 0;
  }

  filters.forEach(button => button.addEventListener('click', () => {
    filters.forEach(item => item.classList.toggle('selected', item === button));
    selectedFilter = button.dataset.filter;
    applyFilters();
  }));
  search.addEventListener('input', applyFilters);
  document.querySelector('#resetFilters').addEventListener('click', () => {
    search.value = '';
    selectedFilter = 'All';
    filters.forEach(button => button.classList.toggle('selected', button.dataset.filter === 'All'));
    applyFilters();
  });
  document.querySelector('#sortToggle').addEventListener('click', event => {
    sortAscending = !sortAscending;
    [...cards].sort((a, b) => a.dataset.date.localeCompare(b.dataset.date) * (sortAscending ? 1 : -1)).forEach(card => grid.append(card));
    event.currentTarget.firstChild.textContent = sortAscending ? 'Soonest first ' : 'Latest first ';
  });

  function showToast(message) {
    document.querySelector('#toastMessage').textContent = message;
    toast.classList.add('visible');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove('visible'), 3400);
  }

  function openRegistration(card) {
    selectedEvent = card;
    document.querySelector('#modalImage').src = card.dataset.image;
    document.querySelector('#modalImage').alt = card.querySelector('h3').textContent;
    document.querySelector('#modalTitle').textContent = card.querySelector('h3').textContent;
    document.querySelector('#modalDescription').textContent = card.dataset.description;
    document.querySelector('#modalCategory').textContent = card.dataset.category;
    document.querySelector('#modalVenue').textContent = card.dataset.venue;
    document.querySelector('#modalTime').textContent = card.dataset.time;
    document.querySelector('#modalDate').textContent = new Date(`${card.dataset.date}T12:00:00`).toLocaleDateString(undefined, { weekday: 'long', month: 'short', day: 'numeric' });
    document.querySelector('#modalSeats').textContent = `${Math.max(0, Number(card.dataset.capacity) - Number(card.dataset.registered))} places left`;
    registerModal.showModal();
  }

  cards.forEach(card => {
    card.querySelector('.event-cover').addEventListener('click', () => openRegistration(card));
    card.querySelector('.join-link').addEventListener('click', () => openRegistration(card));
    const save = card.querySelector('.save-event');
    const key = `gather-saved-${card.dataset.id}`;
    const updateSaved = saved => {
      save.classList.toggle('saved', saved);
      save.textContent = saved ? '♥' : '♡';
      save.setAttribute('aria-label', saved ? 'Remove saved event' : 'Save event');
    };
    updateSaved(localStorage.getItem(key) === 'true');
    save.addEventListener('click', () => {
      const next = localStorage.getItem(key) !== 'true';
      localStorage.setItem(key, String(next));
      updateSaved(next);
      showToast(next ? 'Saved for later. Future you says thanks.' : 'Removed from your saved events.');
    });
  });

  document.querySelector('#registerForm').addEventListener('submit', async event => {
    event.preventDefault();
    if (!selectedEvent) return;
    const submit = event.currentTarget.querySelector('[type="submit"]');
    submit.disabled = true;
    submit.textContent = 'Saving your spot…';
    const form = new FormData(event.currentTarget);
    try {
      const response = await fetch(`/api/events/${selectedEvent.dataset.id}/register`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: form.get('name'), email: form.get('email') })
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.message || 'We couldn’t save that spot. Please try again.');
      selectedEvent.dataset.registered = String(Number(selectedEvent.dataset.registered) + 1);
      selectedEvent.querySelector('.attendee-count > span:last-child').textContent = `${selectedEvent.dataset.registered} going`;
      document.querySelector('#modalSeats').textContent = `${Math.max(0, Number(selectedEvent.dataset.capacity) - Number(selectedEvent.dataset.registered))} places left`;
      registerModal.close();
      event.currentTarget.reset();
      showToast(data.message);
    } catch (error) {
      showToast(error.message || 'Something went wrong. Please try again.');
    } finally {
      submit.disabled = false;
      submit.innerHTML = 'Count me in <span>↗</span>';
    }
  });

  document.querySelectorAll('.modal-close').forEach(button => button.addEventListener('click', () => button.closest('dialog').close()));
  [registerModal, signInModal].forEach(dialog => dialog.addEventListener('click', event => {
    if (event.target === dialog) dialog.close();
  }));
  document.querySelector('#signInBtn').addEventListener('click', () => signInModal.showModal());
  document.querySelector('#exploreBtn').addEventListener('click', () => signInModal.close());
  document.querySelector('.theme-toggle').addEventListener('click', () => {
    document.body.classList.toggle('dark-mode');
    localStorage.setItem('gather-dark-mode', String(document.body.classList.contains('dark-mode')));
  });
  if (localStorage.getItem('gather-dark-mode') === 'true') document.body.classList.add('dark-mode');
  document.querySelector('.menu-toggle').addEventListener('click', () => document.querySelector('.main-nav').classList.toggle('open'));
  document.querySelectorAll('.main-nav a').forEach(link => link.addEventListener('click', () => document.querySelector('.main-nav').classList.remove('open')));
  document.addEventListener('keydown', event => {
    if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'k') {
      event.preventDefault();
      search.focus();
    }
  });
})();
