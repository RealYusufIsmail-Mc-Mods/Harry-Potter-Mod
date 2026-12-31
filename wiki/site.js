const form = document.querySelector('.filter');

if (form) {
  const rows = [...document.querySelectorAll('tr[data-name]')];
  const status = form.querySelector('[role="status"]');

  const apply = () => {
    const name = form.elements.name.value.trim().toLowerCase();
    const type = form.elements.type.value;
    let shown = 0;
    for (const row of rows) {
      row.hidden = !row.dataset.name.includes(name) || (type !== '' && row.dataset.type !== type);
      if (!row.hidden) shown += 1;
    }
    status.textContent = `Showing ${shown} of ${rows.length} ${status.dataset.noun}`;
  };

  form.addEventListener('input', apply);
  form.addEventListener('submit', (event) => event.preventDefault());
  form.hidden = false;
  apply();
}
