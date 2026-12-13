const { chromium } = require("playwright");
const fs = require("fs");
(async () => {
  const b = await chromium.launch({
    headless: true,
    ...(process.env.CUNCUNG_CHROME
      ? { executablePath: process.env.CUNCUNG_CHROME }
      : { channel: "chrome" }),
  });
  const context = await b.newContext({ reducedMotion: "reduce" });
  const p = await context.newPage();
  const base = process.env.BASE_URL || "http://localhost:8080";
  if (!["localhost", "127.0.0.1"].includes(new URL(base).hostname))
    throw new Error("Chỉ chạy luồng thử trên localhost.");
  const out = require("node:path").resolve(__dirname, "results");
  fs.mkdirSync(out + "/screenshots", { recursive: true });
  const result = {};
  const errors = [];
  p.on("pageerror", (e) => errors.push(e.message));
  try {
    await p.goto(
      base + "/booking?serviceId=1&doctorId=1&bookingDate=2026-12-19",
      { waitUntil: "networkidle" },
    );
    await p.locator("#guestFullName").fill("Khách kiểm tra giao diện");
    await p.locator("#guestPhone").fill("0909887766");
    await p.locator("#guestEmail").fill("browser.check@example.test");
    await p.locator("#petName").fill("Mochi");
    await p.locator("#petSpecies").selectOption("DOG");
    await p.locator(".js-slot-btn:not([disabled])").first().click();
    await Promise.all([
      p.waitForURL(/\/booking\/success\//),
      p.locator("#confirmBookingBtn").click(),
    ]);
    result.guestBooking = {
      url: p.url(),
      success: await p.locator("main").innerText(),
    };
    await context.clearCookies();
    async function login(email) {
      await p.goto(base + "/login");
      await p.locator("#email").fill(email);
      await p.locator("#password").fill("Test@123");
      await Promise.all([
        p.waitForURL((u) => u.pathname !== "/login"),
        p.locator('form[action="/login"] button[type="submit"]').click(),
      ]);
    }
    await login("bs.minh@cuncung.vn");
    await p.goto(base + "/doctor/appointments/1", { waitUntil: "networkidle" });
    for (let i = 0; i < 2; i++) {
      await Promise.all([
        p.waitForURL(/\/doctor\/appointments\/1$/),
        p.locator('form[action$="/advance"] button').click(),
      ]);
      await p.waitForLoadState("networkidle");
    }
    await p
      .locator('textarea[name="symptoms"]')
      .fill("Kiểm tra sức khỏe định kỳ");
    await p.locator('textarea[name="diagnosis"]').fill("Đã kiểm tra thể trạng");
    await p
      .locator('textarea[name="treatment"]')
      .fill("Theo dõi sức khỏe và dinh dưỡng theo hướng dẫn.");
    await Promise.all([
      p.waitForURL(/\/doctor\/appointments\/1$/),
      p
        .locator('form[action$="/medical-record"] button[type="submit"]')
        .click(),
    ]);
    await p.waitForLoadState("networkidle");
    result.draftSaved =
      (await p.locator('form[action$="/finalize"]').count()) === 1;
    await Promise.all([
      p.waitForURL(/\/doctor\/appointments\/1$/),
      p.locator('form[action$="/finalize"] button').click(),
    ]);
    await p.waitForLoadState("networkidle");
    result.recordFinalized =
      (await p.locator('form[action$="/amend"]').count()) === 1;
    await context.clearCookies();
    await login("admin@cuncung.vn");
    await p.goto(base + "/admin/appointments/1", { waitUntil: "networkidle" });
    await Promise.all([
      p.waitForURL(/\/admin\/operations/),
      p.locator('form[action$="/collect"] button').click(),
    ]);
    await p.waitForLoadState("networkidle");
    result.paymentCollected = (await p.locator("main").innerText()).includes(
      "Đã thu tiền",
    );
    await p.goto(base + "/admin/activity", { waitUntil: "networkidle" });
    result.auditVisible = (await p.locator("main").innerText()).includes(
      "Ghi nhận thu tiền",
    );
    await p.screenshot({
      path: out + "/screenshots/activity.png",
      fullPage: true,
    });
    require("node:assert/strict").ok(
      result.draftSaved &&
        result.recordFinalized &&
        result.paymentCollected &&
        result.auditVisible &&
        errors.length === 0,
    );
    result.errors = errors;
    fs.writeFileSync(
      out + "/browser-flow.json",
      JSON.stringify(result, null, 2),
    );
    console.log(JSON.stringify(result, null, 2));
  } finally {
    await b.close();
  }
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
