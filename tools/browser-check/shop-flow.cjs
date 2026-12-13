const { chromium } = require("playwright");
const fs = require("fs");
const assert = require("node:assert/strict");
(async () => {
  const browser = await chromium.launch({ channel: "chrome", headless: true });
  const context = await browser.newContext();
  const p = await context.newPage();
  const base = process.env.BASE_URL || "http://localhost:8080";
  if (!["localhost", "127.0.0.1"].includes(new URL(base).hostname))
    throw new Error("Chỉ chạy trên localhost.");
  const out = require("node:path").resolve(__dirname, "results");
  fs.mkdirSync(out, { recursive: true });
  const errors = [];
  p.on("pageerror", (e) => errors.push(e.message));
  async function login(email) {
    await context.clearCookies();
    await p.goto(base + "/login");
    await p.locator("#email").fill(email);
    await p.locator("#password").fill("Test@123");
    await Promise.all([
      p.waitForURL((u) => u.pathname !== "/login"),
      p.locator('form[action="/login"] button[type="submit"]').click(),
    ]);
  }
  try {
    await login("khach1@cuncung.vn");
    await p.goto(base + "/products/thuc-an-cho");
    await Promise.all([
      p.waitForURL(/\/cart/),
      p.locator('form[action="/cart/add"] button[type="submit"]').click(),
    ]);
    await p.goto(base + "/checkout");
    await p.locator('[name="receiverName"]').fill("Khách kiểm tra mua hàng");
    await p.locator('[name="receiverPhone"]').fill("0902000001");
    await p.locator('[name="fulfillmentMethod"][value="IN_STORE"]').check();
    await p.locator('[name="pickupAt"]').selectOption({ index: 1 });
    await Promise.all([
      p.waitForURL(/\/customer\/orders\//),
      p.locator('form[action="/checkout"] button[type="submit"]').click(),
    ]);
    const id = p.url().split("/").pop();
    await login("admin@cuncung.vn");
    await p.goto(base + "/admin/orders");
    for (const status of ["CONFIRMED", "COMPLETED"]) {
      await p
        .locator('form[action="/admin/orders/' + id + '/status"]')
        .filter({ has: p.locator('input[value="' + status + '"]') })
        .locator("button")
        .click();
      await p.waitForLoadState("networkidle");
    }
    const collect = p.locator(
      'form[action="/admin/orders/' + id + '/collect"]',
    );
    assert(await collect.isVisible());
    await collect.locator("button").click();
    await p.waitForLoadState("networkidle");
    const refund = p.locator('form[action="/admin/orders/' + id + '/refund"]');
    await refund.locator("..").locator("summary").click();
    await refund
      .locator('[name="reason"]')
      .fill("Hoàn tiền theo yêu cầu kiểm tra tại quầy");
    await refund.locator("button").click();
    await p.waitForLoadState("networkidle");
    const text = await p.locator("tbody").innerText();
    assert(text.includes("Đã hoàn tiền"));
    assert.equal(errors.length, 0);
    const result = {
      orderId: id,
      checkout: true,
      statusTransitions: true,
      paymentCollected: true,
      refunded: true,
      errors,
    };
    fs.writeFileSync(
      out + "/browser-shop-flow.json",
      JSON.stringify(result, null, 2),
    );
    console.log(result);
  } finally {
    await browser.close();
  }
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
