(() => {
  const cards = [...document.querySelectorAll('.event-card')];
  const filters = [...document.querySelectorAll('.filter-chip')];
  const grid = document.querySelector('#eventGrid');
  const empty = document.querySelector('#emptyState');
  const count = document.querySelector('#resultCount');
  const search = document.querySelector('#eventSearch');
  const registerModal = document.querySelector('#registerModal');
  const hostModal = document.querySelector('#hostEventModal');
  const celebrationModal = document.querySelector('#celebrationModal');
  const deleteModal = document.querySelector('#deleteEventModal');
  const signInModal = document.querySelector('#signInModal');
  const toast = document.querySelector('#toast');
  let selectedFilter = 'All';
  let selectedEvent = null;
  let partyEvent = null;
  let reloadAfterParty = false;
  let pendingDelete = null;
  let toastTimer;
  let sortAscending = true;
  const formatPrice = value => Number(value) === 0
    ? 'FREE'
    : new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value));

  cards.forEach(card => {
    card.querySelector('.price-tag').textContent = formatPrice(card.dataset.price);
    card.querySelector('.join-link').innerHTML = Number(card.dataset.price) === 0 ? 'Reserve free <span>↗</span>' : 'Get a pass <span>↗</span>';
  });

  const heroArt = document.querySelector('.hero-art');
  if (heroArt && window.matchMedia('(pointer: fine)').matches && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    heroArt.addEventListener('pointermove', event => {
      const bounds = heroArt.getBoundingClientRect();
      heroArt.style.setProperty('--spot-x', `${Math.round((event.clientX - bounds.left) / bounds.width * 100)}%`);
      heroArt.style.setProperty('--spot-y', `${Math.round((event.clientY - bounds.top) / bounds.height * 100)}%`);
    });
    heroArt.addEventListener('pointerleave', () => {
      heroArt.style.setProperty('--spot-x', '50%');
      heroArt.style.setProperty('--spot-y', '42%');
    });
  }

  function applyFilters() {
    const term = search.value.trim().toLocaleLowerCase();
    let shown = 0;
    cards.forEach(card => {
      const isSaved = localStorage.getItem(`gather-saved-${card.dataset.id}`) === 'true';
      const categoryMatches = selectedFilter === 'All' || (selectedFilter === 'Saved' ? isSaved : card.dataset.category === selectedFilter);
      const matches = categoryMatches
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

  function updateSavedCount() {
    const saved = cards.filter(card => localStorage.getItem(`gather-saved-${card.dataset.id}`) === 'true').length;
    document.querySelector('#savedCount').textContent = saved;
  }

  document.querySelector('#surpriseBtn').addEventListener('click', () => {
    const options = cards.filter(card => !card.hidden);
    if (!options.length) {
      showToast('Nothing in this view yet. Try another filter first.');
      return;
    }
    const chosen = options[Math.floor(Math.random() * options.length)];
    cards.forEach(card => card.classList.remove('picked'));
    chosen.classList.add('picked');
    chosen.scrollIntoView({ behavior: 'smooth', block: 'center' });
    openRegistration(chosen);
  });

  const countdown = document.querySelector('#nextEventCountdown');
  if (countdown) {
    const startAt = new Date(countdown.dataset.eventAt).getTime();
    const updateCountdown = () => {
      const remaining = Math.max(0, startAt - Date.now());
      const days = Math.floor(remaining / 86400000);
      const hours = Math.floor((remaining % 86400000) / 3600000);
      const minutes = Math.floor((remaining % 3600000) / 60000);
      document.querySelector('#countdownDays').textContent = String(days).padStart(2, '0');
      document.querySelector('#countdownHours').textContent = String(hours).padStart(2, '0');
      document.querySelector('#countdownMinutes').textContent = String(minutes).padStart(2, '0');
    };
    updateCountdown();
    setInterval(updateCountdown, 30000);
  }

  function showToast(message) {
    document.querySelector('#toastMessage').textContent = message;
    toast.classList.add('visible');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove('visible'), 3400);
  }

  function openRegistration(card) {
    selectedEvent = card;
    const modalImage = document.querySelector('#modalImage');
    modalImage.alt = card.querySelector('h3').textContent;
    modalImage.parentElement.classList.toggle('no-image', !card.dataset.image || card.dataset.image === 'null');
    if (card.dataset.image && card.dataset.image !== 'null') modalImage.src = card.dataset.image;
    document.querySelector('#modalTitle').textContent = card.querySelector('h3').textContent;
    document.querySelector('#modalDescription').textContent = card.dataset.description;
    document.querySelector('#modalCategory').textContent = card.dataset.category;
    document.querySelector('#modalVenue').textContent = card.dataset.venue;
    document.querySelector('#modalTime').textContent = card.dataset.time;
    document.querySelector('#modalDate').textContent = new Date(`${card.dataset.date}T12:00:00`).toLocaleDateString(undefined, { weekday: 'long', month: 'short', day: 'numeric' });
    document.querySelector('#modalSeats').textContent = `${Math.max(0, Number(card.dataset.capacity) - Number(card.dataset.registered))} places left`;
    document.querySelector('#modalGoing').textContent = Number(card.dataset.registered).toLocaleString('en-IN');
    document.querySelector('#modalPrice').textContent = formatPrice(card.dataset.price);
    document.querySelector('.mock-pay-note').hidden = Number(card.dataset.price) === 0;
    document.querySelector('#checkoutNotice').textContent = Number(card.dataset.price) === 0
      ? 'Free demo reservation. No payment details are collected.'
      : 'Demo checkout only. No payment details are collected and no money is charged.';
    document.querySelector('.submit-btn').innerHTML = Number(card.dataset.price) === 0
      ? 'Reserve your free spot <span>↗</span>'
      : `Pay ${formatPrice(card.dataset.price)} · demo <span>↗</span>`;
    registerModal.showModal();
  }

  function updateStudio() {
    const list = document.querySelector('#hostedEvents');
    const hosted = cards.filter(card => localStorage.getItem(`gather-event-key-${card.dataset.id}`));
    document.querySelector('#studioCount').textContent = hosted.length;
    document.querySelector('#studioEmpty').hidden = hosted.length > 0;
    list.replaceChildren();
    hosted.forEach(card => {
      const row = document.createElement('article');
      row.className = 'studio-card';
      const meta = document.createElement('div');
      meta.className = 'studio-card-meta';
      const title = document.createElement('h3');
      title.textContent = card.querySelector('h3').textContent;
      const detail = document.createElement('p');
      detail.textContent = `${card.dataset.category} · ${new Date(`${card.dataset.date}T12:00:00`).toLocaleDateString(undefined, { month: 'short', day: 'numeric' })} · ${card.dataset.registered} registered`;
      meta.append(title, detail);
      const actions = document.createElement('div');
      actions.className = 'studio-card-actions';
      const edit = document.createElement('button');
      edit.type = 'button';
      edit.className = 'studio-action';
      edit.textContent = 'Edit details';
      edit.addEventListener('click', () => openHostForm(card));
      const remove = document.createElement('button');
      remove.type = 'button';
      remove.className = 'studio-action remove-action';
      remove.textContent = 'Remove';
      remove.addEventListener('click', () => {
        pendingDelete = { card, key: localStorage.getItem(`gather-event-key-${card.dataset.id}`) };
        deleteModal.showModal();
      });
      actions.append(edit, remove);
      row.append(meta, actions);
      list.append(row);
    });
  }

  function openHostForm(card = null) {
    const form = document.querySelector('#hostEventForm');
    form.reset();
    const currentDate = new Date();
    const today = new Date(currentDate.getTime() - currentDate.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
    form.elements.eventDate.min = today;
    form.elements.eventId.value = card?.dataset.id || '';
    document.querySelector('#hostFormTitle').textContent = card ? 'Tune up your event.' : 'Put it on the calendar.';
    const submit = form.querySelector('[type="submit"]');
    submit.innerHTML = card ? 'Save event changes <span>↗</span>' : 'Add to the calendar <span>↗</span>';
    if (card) {
      form.elements.title.value = card.querySelector('h3').textContent;
      form.elements.description.value = card.dataset.description;
      form.elements.category.value = card.dataset.category;
      form.elements.venue.value = card.dataset.venue;
      form.elements.eventDate.value = card.dataset.date;
      form.elements.startTime.value = card.dataset.startIso.slice(11, 16);
      form.elements.capacity.value = Math.max(Number(card.dataset.capacity), Number(card.dataset.registered));
      form.elements.price.value = Number(card.dataset.price || 0);
      if (card.dataset.image && card.dataset.image !== 'null') form.elements.imageUrl.value = card.dataset.image;
    }
    hostModal.showModal();
  }

  function showCelebration({ title, message, event, reload = false, stamp = '✳' }) {
    partyEvent = event || null;
    reloadAfterParty = reload;
    document.querySelector('#celebrationTitle').textContent = title;
    document.querySelector('#celebrationCopy').textContent = message;
    document.querySelector('#celebrationStamp').textContent = stamp;
    document.querySelector('#celebrationEyebrow').textContent = reload ? 'YOUR EVENT IS OUT IN THE WORLD' : 'THAT’S A PLAN';
    const eventSummary = document.querySelector('#celebrationEvent');
    eventSummary.replaceChildren();
    if (event) {
      const eventName = document.createElement('strong');
      eventName.textContent = event.title;
      const eventMeta = document.createElement('span');
      eventMeta.textContent = `${event.date ? new Date(`${event.date}T12:00:00`).toLocaleDateString(undefined, { weekday: 'long', month: 'short', day: 'numeric' }) : ''}${event.venue ? ` · ${event.venue}` : ''}${event.price != null ? ` · Pass ${formatPrice(event.price)}` : ''}`;
      eventSummary.append(eventName, eventMeta);
    }
    document.querySelector('#saveCalendarBtn').hidden = !event?.startIso;
    const confetti = document.querySelector('#confettiField');
    confetti.replaceChildren();
    const colors = ['#ff775f', '#ffd76f', '#7cbf9d', '#8588ca', '#f3a8c3'];
    for (let index = 0; index < 30; index++) {
      const piece = document.createElement('i');
      piece.style.setProperty('--x', `${Math.random() * 100}%`);
      piece.style.setProperty('--delay', `${Math.random() * 0.65}s`);
      piece.style.setProperty('--turn', `${Math.random() * 360}deg`);
      piece.style.setProperty('--color', colors[index % colors.length]);
      confetti.append(piece);
    }
    celebrationModal.showModal();
  }

  function calendarFile(event) {
    if (!event?.startIso) return;
    const start = new Date(event.startIso);
    const end = new Date(start.getTime() + 60 * 60 * 1000);
    const stamp = date => date.toISOString().replace(/[-:]/g, '').replace(/\.\d{3}/, '');
    const escape = text => String(text || '').replace(/\\/g, '\\\\').replace(/,/g, '\\,').replace(/;/g, '\\;').replace(/\n/g, '\\n');
    const calendar = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//Gather Campus//Events//EN', 'BEGIN:VEVENT',
      `UID:gather-${Date.now()}@campus`, `DTSTAMP:${stamp(new Date())}`, `DTSTART:${stamp(start)}`, `DTEND:${stamp(end)}`,
      `SUMMARY:${escape(event.title)}`, `LOCATION:${escape(event.venue)}`, 'END:VEVENT', 'END:VCALENDAR'].join('\r\n');
    const link = document.createElement('a');
    link.href = URL.createObjectURL(new Blob([calendar], { type: 'text/calendar;charset=utf-8' }));
    link.download = `${event.title.toLowerCase().replace(/[^a-z0-9]+/g, '-') || 'gather-event'}.ics`;
    link.click();
    URL.revokeObjectURL(link.href);
    showToast('Added to your calendar downloads.');
  }

  cards.forEach(card => {
    card.querySelector('.event-cover').addEventListener('click', () => openRegistration(card));
    card.querySelector('.join-link').addEventListener('click', () => openRegistration(card));
    if (window.matchMedia('(pointer: fine)').matches && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      let frame = 0;
      card.addEventListener('pointermove', event => {
        if (frame) cancelAnimationFrame(frame);
        frame = requestAnimationFrame(() => {
          const bounds = card.getBoundingClientRect();
          const x = (event.clientX - bounds.left) / bounds.width;
          const y = (event.clientY - bounds.top) / bounds.height;
          card.style.setProperty('--pointer-x', `${Math.round(x * 100)}%`);
          card.style.setProperty('--pointer-y', `${Math.round(y * 100)}%`);
          card.style.setProperty('--tilt-x', `${((.5 - y) * 5).toFixed(2)}deg`);
          card.style.setProperty('--tilt-y', `${((x - .5) * 6).toFixed(2)}deg`);
        });
      });
      card.addEventListener('pointerleave', () => {
        if (frame) cancelAnimationFrame(frame);
        frame = 0;
        card.style.setProperty('--tilt-x', '0deg');
        card.style.setProperty('--tilt-y', '0deg');
      });
    }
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
      updateSavedCount();
      if (selectedFilter === 'Saved') applyFilters();
      showToast(next ? 'Saved for later. Future you says thanks.' : 'Removed from your saved events.');
    });
  });
  updateSavedCount();
  updateStudio();

  document.querySelector('#openHostBtn').addEventListener('click', () => openHostForm());
  document.querySelector('#studioHostBtn').addEventListener('click', () => openHostForm());
  document.querySelector('#studioBtn').addEventListener('click', () => {
    const studio = document.querySelector('#studio');
    studio.hidden = false;
    studio.scrollIntoView({ behavior: 'smooth', block: 'start' });
    updateStudio();
  });

  document.querySelector('#hostEventForm').addEventListener('submit', async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const submit = form.querySelector('[type="submit"]');
    const formData = new FormData(form);
    const eventId = formData.get('eventId');
    const fields = Object.fromEntries(['title', 'description', 'category', 'venue', 'eventDate', 'startTime', 'imageUrl'].map(name => [name, formData.get(name)]));
    fields.capacity = Number(formData.get('capacity'));
    fields.price = Number(formData.get('price'));
    fields.imageUrl = fields.imageUrl || null;
    submit.disabled = true;
    submit.textContent = eventId ? 'Saving your changes…' : 'Making it official…';
    try {
      const key = eventId ? localStorage.getItem(`gather-event-key-${eventId}`) : null;
      const response = await fetch(eventId ? `/api/events/${eventId}` : '/api/events', {
        method: eventId ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json', ...(key ? { 'X-Event-Key': key } : {}) },
        body: JSON.stringify(fields)
      });
      const result = await response.json();
      if (!response.ok) throw new Error(result.message || 'We couldn’t save that event. Please check the details.');
      if (!eventId) localStorage.setItem(`gather-event-key-${result.id}`, result.managementKey);
      hostModal.close();
      form.reset();
      showCelebration({
        title: eventId ? 'A little update, all set.' : 'Your event is out in the world!',
        message: eventId ? 'Your event details are refreshed and ready.' : 'The date is real. The plan is happening. We love this for you.',
        event: { title: fields.title, date: fields.eventDate, startIso: `${fields.eventDate}T${fields.startTime}`, venue: fields.venue, price: fields.price },
        reload: true,
        stamp: eventId ? '✦' : '✳'
      });
    } catch (error) {
      showToast(error.message || 'Something went wrong. Please try again.');
    } finally {
      submit.disabled = false;
      submit.innerHTML = 'Add to the calendar <span>↗</span>';
    }
  });

  document.querySelector('#confirmDelete').addEventListener('click', async () => {
    if (!pendingDelete) return;
    const { card, key } = pendingDelete;
    try {
      const response = await fetch(`/api/events/${card.dataset.id}`, { method: 'DELETE', headers: { 'X-Event-Key': key } });
      const result = response.ok ? await response.json() : await response.json().catch(() => ({}));
      if (!response.ok) throw new Error(result.message || 'This event could not be removed.');
      localStorage.removeItem(`gather-event-key-${card.dataset.id}`);
      deleteModal.close();
      showToast(result.message);
      setTimeout(() => window.location.reload(), 700);
    } catch (error) {
      showToast(error.message || 'Something went wrong. Please try again.');
    } finally {
      pendingDelete = null;
    }
  });
  document.querySelector('#cancelDelete').addEventListener('click', () => { pendingDelete = null; deleteModal.close(); });

  document.querySelector('#saveCalendarBtn').addEventListener('click', () => calendarFile(partyEvent));
  document.querySelector('#shareEventBtn').addEventListener('click', async () => {
    const text = partyEvent ? `I’m going to ${partyEvent.title}${partyEvent.venue ? ` at ${partyEvent.venue}` : ''}. Come along!` : 'I found something fun on Gather.';
    try {
      if (navigator.share) await navigator.share({ title: partyEvent?.title || 'Gather', text, url: window.location.href });
      else { await navigator.clipboard.writeText(text); showToast('Invite copied. Send it to your favorite people.'); }
    } catch (error) {
      if (error.name !== 'AbortError') showToast('Could not open sharing on this device.');
    }
  });
  document.querySelector('#celebrationDone').addEventListener('click', () => {
    celebrationModal.close();
  });
  celebrationModal.addEventListener('close', () => {
    if (reloadAfterParty) {
      reloadAfterParty = false;
      window.location.reload();
    }
  });

  document.querySelector('#registerForm').addEventListener('submit', async event => {
    event.preventDefault();
    if (!selectedEvent) return;
    const registerForm = event.currentTarget;
    const submit = registerForm.querySelector('[type="submit"]');
    const isDemoPaidPass = Number(selectedEvent.dataset.price) > 0;
    submit.disabled = true;
    submit.textContent = isDemoPaidPass ? 'Approving demo pass…' : 'Saving your spot…';
    const form = new FormData(registerForm);
    try {
      if (isDemoPaidPass) await new Promise(resolve => setTimeout(resolve, 850));
      const response = await fetch(`/api/events/${selectedEvent.dataset.id}/register`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: form.get('name'), email: form.get('email') })
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.message || 'We couldn’t save that spot. Please try again.');
      selectedEvent.dataset.registered = String(Number(selectedEvent.dataset.registered) + 1);
      selectedEvent.querySelector('.attendee-count > span:last-child').textContent = `${selectedEvent.dataset.registered} going`;
      document.querySelector('#modalSeats').textContent = `${Math.max(0, Number(selectedEvent.dataset.capacity) - Number(selectedEvent.dataset.registered))} places left`;
      document.querySelector('#modalGoing').textContent = Number(selectedEvent.dataset.registered).toLocaleString('en-IN');
      const participantTotal = document.querySelector('#participantTotal');
      participantTotal.textContent = (Number(participantTotal.textContent.replace(/,/g, '')) + 1).toLocaleString('en-IN');
      registerModal.close();
      registerForm.reset();
      showCelebration({
        title: isDemoPaidPass ? 'Demo pass approved!' : 'You’re on the list!',
        message: isDemoPaidPass ? `${formatPrice(selectedEvent.dataset.price)} simulated · no real payment was charged.` : 'One good decision. Excellent taste.',
        event: { title: selectedEvent.querySelector('h3').textContent, date: selectedEvent.dataset.date, startIso: selectedEvent.dataset.startIso, venue: selectedEvent.dataset.venue, price: selectedEvent.dataset.price },
        stamp: '✳'
      });
    } catch (error) {
      showToast(error.message || 'Something went wrong. Please try again.');
    } finally {
      submit.disabled = false;
      submit.innerHTML = selectedEvent && Number(selectedEvent.dataset.price) > 0
        ? `Pay ${formatPrice(selectedEvent.dataset.price)} · demo <span>↗</span>`
        : 'Reserve your free spot <span>↗</span>';
    }
  });

  document.querySelectorAll('.modal-close').forEach(button => button.addEventListener('click', () => button.closest('dialog').close()));
  [registerModal, hostModal, celebrationModal, deleteModal, signInModal].forEach(dialog => dialog.addEventListener('click', event => {
    if (event.target === dialog) dialog.close();
  }));
  document.querySelector('#signInBtn').addEventListener('click', () => signInModal.showModal());
  const signInForm = document.querySelector('#signInForm');
  const loginPane = document.querySelector('#loginPane');
  const studentPane = document.querySelector('#studentPane');
  const signInMessage = document.querySelector('#signInMessage');
  const signInLabel = document.querySelector('#signInLabel');
  function setStudentSession(signedIn, rollNo = '') {
    loginPane.hidden = signedIn;
    studentPane.hidden = !signedIn;
    signInLabel.textContent = signedIn ? 'My student hub' : 'Student sign in';
    document.querySelector('#activeRollNo').textContent = rollNo || 'Student';
  }
  fetch('/api/demo/session', { cache: 'no-store' }).then(response => response.ok ? response.json() : null).then(session => {
    if (session) setStudentSession(session.signedIn, session.rollNo);
  }).catch(() => {});
  signInForm.addEventListener('submit', async event => {
    event.preventDefault();
    const form = event.currentTarget;
    const submit = form.querySelector('[type="submit"]');
    const values = new FormData(form);
    submit.disabled = true;
    submit.textContent = 'Checking your details…';
    signInMessage.textContent = '';
    signInMessage.classList.remove('is-error');
    try {
      const response = await fetch('/api/demo/signin', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ rollNo: values.get('rollNo'), password: values.get('password') })
      });
      const data = await response.json();
      if (!response.ok) throw new Error(data.message || 'We couldn’t sign you in. Please try again.');
      form.reset();
      setStudentSession(true, data.rollNo);
      showToast(data.message || 'Welcome to your campus hub!');
    } catch (error) {
      signInMessage.textContent = error.message || 'Something went wrong. Please try again.';
      signInMessage.classList.add('is-error');
    } finally {
      submit.disabled = false;
      submit.innerHTML = 'Sign in to Gather <span>↗</span>';
    }
  });
  document.querySelector('#signOutBtn').addEventListener('click', async () => {
    const button = document.querySelector('#signOutBtn');
    button.disabled = true;
    try {
      const response = await fetch('/api/demo/signout', { method: 'POST' });
      if (!response.ok) throw new Error('We couldn’t end your session. Please try again.');
      setStudentSession(false);
      signInMessage.textContent = '';
      showToast('You’re signed out. See you around campus!');
    } catch (error) {
      showToast(error.message || 'Something went wrong. Please try again.');
    } finally {
      button.disabled = false;
    }
  });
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
