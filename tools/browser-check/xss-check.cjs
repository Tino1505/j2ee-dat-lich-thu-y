const { chromium } = require("playwright");
const assert = require("node:assert/strict"),
  fs = require("fs");
(async () => {
  const b = await chromium.launch({ channel: "chrome", headless: true });
  const p = await b.newPage();
  const base = process.env.BASE_URL || "http://localhost:8080";
  if (!["localhost", "127.0.0.1"].includes(new URL(base).hostname))
    throw new Error("Chỉ chạy trên localhost.");
  const out = require("node:path").resolve(__dirname, "results");
  fs.mkdirSync(out, { recursive: true });
  try {
    await p.goto(base + "/login");
    await p.locator("#email").fill("bs.minh@cuncung.vn");
    await p.locator("#password").fill("Test@123");
    await Promise.all([
      p.waitForURL((u) => u.pathname !== "/login"),
      p.locator('form[action="/login"] button[type="submit"]').click(),
    ]);
    const value = '<img src=x onerror="window.customerMarkupExecuted=true">';
    await p.route("**/doctor/appointments/customers/search**", (route) =>
      route.fulfill({
        json: [
          {
            id: 4,
            fullName: value,
            phone: "0902000001",
            email: "test@example.test",
            pets: [],
          },
        ],
      }),
    );
    await p.goto(base + "/doctor/appointments?openBookModal=true", {
      waitUntil: "networkidle",
    });
    await p.locator("#customerLookupInput").fill("kiểm tra");
    await p.locator("#btnLookupCustomer").click();
    await p.locator("#customerLookupResults button").first().waitFor();
    const text = await p.locator("#customerLookupResults").innerText();
    assert(text.includes(value));
    assert.equal(await p.locator("#customerLookupResults img").count(), 0);
    assert.equal(
      await p.evaluate(() => window.customerMarkupExecuted === true),
      false,
    );
    const result = {
      customerMarkupRenderedAsText: true,
      scriptExecuted: false,
    };
    fs.writeFileSync(
      out + "/browser-xss-check.json",
      JSON.stringify(result, null, 2),
    );
    console.log(result);
  } finally {
    await b.close();
  }
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
