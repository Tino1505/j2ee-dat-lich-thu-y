const { chromium } = require("playwright");
const fs = require("fs");
const assert = require("node:assert/strict");
(async () => {
  const b = await chromium.launch({ channel: "chrome", headless: true });
  const context = await b.newContext({ reducedMotion: "reduce" });
  const p = await context.newPage();
  const base = process.env.BASE_URL || "http://localhost:8080";
  if (!["localhost", "127.0.0.1"].includes(new URL(base).hostname))
    throw new Error("Chỉ chạy trên localhost.");
  const out = require("node:path").resolve(__dirname, "results");
  fs.mkdirSync(out, { recursive: true });
  try {
    await p.goto(base + "/login");
    await p.locator("#email").fill("admin@cuncung.vn");
    await p.locator("#password").fill("Test@123");
    await Promise.all([
      p.waitForURL(/\/admin\/dashboard/),
      p.locator('form[action="/login"] button[type="submit"]').click(),
    ]);
    await p.goto(base + "/admin/users");
    let row = p
      .locator("tbody tr")
      .filter({ hasText: "browser.check@example.test" });
    await row.locator('form[action$="/verify-phone"] button').click();
    await p.waitForLoadState("networkidle");
    row = p
      .locator("tbody tr")
      .filter({ hasText: "browser.check@example.test" });
    const link = await row.locator('a[href$="/access"]').getAttribute("href");
    await p.goto(base + link);
    const password = "PetCare-" + Date.now() + "!";
    await p.locator("#accessPassword").fill(password);
    await p.locator("#accessConfirmation").fill(password);
    await p
      .locator("#accessReason")
      .fill("Đã đối chiếu chủ hồ sơ và liên hệ trực tiếp tại quầy");
    await p.locator('form[action$="/access"] button').click();
    await p.waitForLoadState("networkidle");
    assert(new URL(p.url()).pathname === "/admin/users");
    await context.clearCookies();
    await p.goto(base + "/login");
    await p.locator("#email").fill("browser.check@example.test");
    await p.locator("#password").fill(password);
    await Promise.all([
      p.waitForURL((u) => u.pathname !== "/login"),
      p.locator('form[action="/login"] button[type="submit"]').click(),
    ]);
    const response = await p.goto(base + "/customer/appointments");
    assert.equal(response.status(), 200);
    assert((await p.locator("main").innerText()).includes("Mochi"));
    const result = {
      contactVerifiedAtDesk: true,
      accessRestored: true,
      guestCanLogin: true,
      originalAppointmentVisible: true,
    };
    fs.writeFileSync(
      out + "/browser-account-flow.json",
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
