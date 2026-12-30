// Runs in the page (Playwright evaluate): finds the login form, also inside shadow DOM (Lightning), and
// marks its fields with data-agent-login (username, password, code), so that the browser fills them in
// with the login from the password manager without the agent ever seeing it. Answers what it found.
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
  const inputs = all(document).filter((element) => element.tagName === 'INPUT');
  for (const input of inputs) input.removeAttribute('data-agent-login');
  const shown = inputs.filter(visible);
  const found = [];
  const code = shown.find((input) =>
    input.matches(
      '#tc, #emc, #smc, [name=tc], [name=emc], [name=smc], [autocomplete=one-time-code]',
    ),
  );
  if (code) {
    code.setAttribute('data-agent-login', 'code');
    found.push('code');
  }
  const password = shown.find((input) => input.type === 'password');
  if (password) {
    password.setAttribute('data-agent-login', 'password');
    found.push('password');
    const before = shown
      .slice(0, shown.indexOf(password))
      .filter((input) =>
        ['text', 'email', ''].includes(input.getAttribute('type') ?? ''),
      );
    const username = before[before.length - 1];
    if (username) {
      username.setAttribute('data-agent-login', 'username');
      found.push('username');
    }
  }
  return found.join(',');
};
