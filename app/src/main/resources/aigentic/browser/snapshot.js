// Runs in the page (Playwright evaluate): what the browser agent sees of it. The visible elements it
// can click or type in are numbered with data-agent-element, also inside shadow DOM (Lightning). Inputs
// are named by their label, never by their value, so a filled-in username or password never goes to
// the agent.
() => {
  const visible = (element) => {
    const box = element.getBoundingClientRect();
    const style = getComputedStyle(element);
    return (
      box.width > 0 &&
      box.height > 0 &&
      style.visibility !== 'hidden' &&
      style.display !== 'none'
    );
  };
  // Every element in page order, through open shadow roots and same-origin frames
  const all = (root, found = []) => {
    for (const element of root.querySelectorAll('*')) {
      found.push(element);
      if (element.shadowRoot) all(element.shadowRoot, found);
      if (element.tagName === 'IFRAME') {
        try {
          if (element.contentDocument) all(element.contentDocument, found);
        } catch {}
      }
    }
    return found;
  };
  const clean = (text) => (text || '').replace(/\s+/g, ' ').trim().slice(0, 80);
  const everything = all(document);
  for (const element of everything)
    element.removeAttribute('data-agent-element');
  const selector =
    'a[href], button, input:not([type=hidden]), select, textarea, [role=button], [role=link], [onclick]';
  const elements = [];
  for (const element of everything) {
    if (
      elements.length >= 150 ||
      !element.matches(selector) ||
      !visible(element)
    )
      continue;
    const number = elements.length + 1;
    element.setAttribute('data-agent-element', String(number));
    const tag = element.tagName.toLowerCase();
    const type = (element.getAttribute('type') || 'text').toLowerCase();
    const field =
      (tag === 'input' && !['submit', 'button'].includes(type)) ||
      tag === 'textarea' ||
      tag === 'select';
    const label = field
      ? element.getAttribute('aria-label') ||
        element.placeholder ||
        element.name ||
        element.id
      : element.getAttribute('aria-label') ||
        element.innerText ||
        element.value ||
        element.title;
    const kind =
      tag === 'a'
        ? 'link'
        : tag === 'input'
          ? `input ${type}`
          : field
            ? tag
            : 'button';
    elements.push({ number, kind, label: clean(label) });
  }
  const frames = everything
    .filter((element) => element.tagName === 'IFRAME')
    .map((frame) => {
      try {
        return frame.contentDocument?.body?.innerText || '';
      } catch {
        return '';
      }
    })
    .filter((text) => text.trim())
    .join('\n');
  const body = document.body ? document.body.innerText : '';
  return JSON.stringify({
    url: location.href,
    title: document.title,
    text: frames ? `${body}\n${frames}` : body,
    elements,
    hasLoginForm: everything.some(
      (element) => element.matches('input[type=password]') && visible(element),
    ),
  });
};
