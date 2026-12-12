// Runs in every page before its own scripts (Playwright addInitScript): a link or script that would
// open a new tab, such as a details link of a Salesforce site, opens in the same tab instead. The agent
// reads one tab, and the adapter closes every other one. Where the tab may go is still up to the route
// of the adapter, which keeps it on the allowed host.
() => {
  window.open = (url) => {
    if (url) window.location.assign(String(url));
    return window;
  };
  document.addEventListener(
    'click',
    (event) => {
      for (const target of event.composedPath()) {
        if (
          target instanceof HTMLAnchorElement ||
          target instanceof HTMLAreaElement
        ) {
          if (target.target && target.target !== '_self')
            target.target = '_self';
          return;
        }
      }
    },
    true,
  );
};
