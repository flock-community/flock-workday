// Runs in the browser service (browserless /function): opens a public page and gives its text,
// after the scripts of the page have rendered it. context: { url }
export default async function ({ page, context }) {
  const response = await page.goto(context.url, {
    waitUntil: 'networkidle2',
    timeout: 30000,
  });
  const text = await page.evaluate(() =>
    document.body ? document.body.innerText : '',
  );
  const result = {
    status: response ? response.status() : 0,
    url: page.url(),
    title: await page.title(),
    text,
  };
  return { data: JSON.stringify(result), type: 'application/json' };
}
