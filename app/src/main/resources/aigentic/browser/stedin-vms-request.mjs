// Runs in the browser service (browserless /function): logs into the Stedin VMS, a Salesforce
// community, and gives the text of a request page once Lightning has rendered it.
// context: { loginUrl, url, username, password, otp? }
// The answer has a status: OK (with title and text), LOGIN_FAILED, VERIFICATION_REQUIRED or
// VERIFICATION_FAILED (with a message). The password never goes into the answer.
export default async function ({ page, context }) {
  const answer = async (status, extra) => ({
    data: JSON.stringify({ status, url: page.url(), ...(extra || {}) }),
    type: 'application/json',
  });
  const pageText = () =>
    page.evaluate(() => (document.body ? document.body.innerText : ''));
  const submitAndWait = (action) =>
    Promise.all([
      page
        .waitForNavigation({ waitUntil: 'networkidle2', timeout: 30000 })
        .catch(() => null),
      action(),
    ]);

  await page.goto(context.loginUrl, {
    waitUntil: 'networkidle2',
    timeout: 30000,
  });
  await page.waitForSelector('input[name="username"]', { timeout: 15000 });
  await page.type('input[name="username"]', context.username);
  await page.type('input[name="pw"]', context.password);
  await submitAndWait(() => page.click('#Login'));

  if (await page.$('input[name="pw"]')) {
    const error = await page.evaluate(() => {
      const element = document.querySelector('#error, .loginError, .error');
      return element ? element.innerText : '';
    });
    return answer('LOGIN_FAILED', {
      message: error || 'the username or the password was not accepted',
    });
  }

  // Salesforce asks to verify the identity when it does not know the device: with a code from an
  // authenticator app, or one it sends by email or text message
  const verificationInput =
    'input#tc, input#emc, input#smc, input[name="tc"], input[name="emc"], input[name="smc"]';
  const onVerification = async () =>
    /verification|identity/i.test(new URL(page.url()).pathname) ||
    (await page.$(verificationInput)) !== null;
  if (await onVerification()) {
    const asks = (await pageText()).slice(0, 400);
    const input =
      (await page.$(verificationInput)) ||
      (await page.$(
        'input[type="text"]:not([name="username"]), input[type="tel"], input[type="number"]',
      ));
    if (!context.otp || !input) {
      return answer('VERIFICATION_REQUIRED', { message: asks });
    }
    await input.type(context.otp);
    await submitAndWait(() => page.keyboard.press('Enter'));
    if (await onVerification()) {
      return answer('VERIFICATION_FAILED', {
        message: (await pageText()).slice(0, 400),
      });
    }
  }

  await page.goto(context.url, { waitUntil: 'networkidle2', timeout: 45000 });
  if (/\/login/i.test(new URL(page.url()).pathname)) {
    return answer('LOGIN_FAILED', {
      message: 'the VMS sent the agent back to the login page',
    });
  }
  await page
    .waitForNetworkIdle({ idleTime: 1500, timeout: 20000 })
    .catch(() => null);
  return answer('OK', { title: await page.title(), text: await pageText() });
}
