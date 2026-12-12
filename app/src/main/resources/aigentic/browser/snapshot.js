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
      elements.length >= 300 ||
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
  // The text as shown, like innerText, but also inside shadow roots and same-origin frames: innerText
  // skips shadow DOM, where Lightning renders most of a page. Input values are never read.
  const SKIP = new Set([
    'SCRIPT',
    'STYLE',
    'NOSCRIPT',
    'TEMPLATE',
    'INPUT',
    'TEXTAREA',
    'SELECT',
    'OPTION',
  ]);
  const parts = [];
  const write = (node) => {
    if (node.nodeType === Node.TEXT_NODE) {
      const parent = node.parentElement;
      const style = parent && getComputedStyle(parent);
      if (style && style.visibility !== 'visible') return;
      parts.push(
        style?.whiteSpace.startsWith('pre')
          ? node.data
          : node.data.replace(/\s+/g, ' '),
      );
      return;
    }
    if (node.nodeType === Node.DOCUMENT_FRAGMENT_NODE) {
      for (const child of node.childNodes) write(child);
      return;
    }
    if (node.nodeType !== Node.ELEMENT_NODE || SKIP.has(node.tagName)) return;
    const style = getComputedStyle(node);
    if (style.display === 'none') return;
    if (node.tagName === 'BR') {
      parts.push('\n');
      return;
    }
    const block =
      !style.display.startsWith('inline') && style.display !== 'contents';
    const cell = style.display === 'table-cell';
    if (block && !cell) parts.push('\n');
    if (node.tagName === 'IFRAME') {
      try {
        if (node.contentDocument?.body) write(node.contentDocument.body);
      } catch {}
    } else if (node.shadowRoot) {
      write(node.shadowRoot);
    } else if (node.tagName === 'SLOT') {
      const assigned = node.assignedNodes();
      for (const child of assigned.length ? assigned : node.childNodes)
        write(child);
    } else {
      for (const child of node.childNodes) write(child);
    }
    if (cell) parts.push('\t');
    else if (block) parts.push('\n');
  };
  if (document.body) write(document.body);
  const text = parts
    .join('')
    .replace(/[ \t]*\n[ \t]*/g, '\n')
    .replace(/[ \t]{2,}/g, ' ')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
  return JSON.stringify({
    url: location.href,
    title: document.title,
    text,
    elements,
    hasLoginForm: everything.some(
      (element) => element.matches('input[type=password]') && visible(element),
    ),
  });
};
