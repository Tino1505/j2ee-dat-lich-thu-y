const { chromium } = require("playwright");
const AxeBuilder = require("@axe-core/playwright").default;
const fs = require("node:fs");
const path = require("node:path");
const out = path.resolve(__dirname, "results");
fs.mkdirSync(path.join(out, "screenshots"), { recursive: true });
const base = process.env.BASE_URL || "http://localhost:8080";
if (!["localhost", "127.0.0.1"].includes(new URL(base).hostname))
  throw new Error("Bộ kiểm tra này chỉ chạy trên máy cục bộ.");
(async () => {
  const browser = await chromium.launch({
    headless: true,
    ...(process.env.CUNCUNG_CHROME
      ? { executablePath: process.env.CUNCUNG_CHROME }
      : { channel: "chrome" }),
  });
  const context = await browser.newContext({
    viewport: { width: 1440, height: 1050 },
    reducedMotion: "reduce",
  });
  const page = await context.newPage();
  const errors = [];
  page.on("pageerror", (e) => errors.push(e.message));
  const results = [];
  for (const path of [
    "/",
    "/services",
    "/login",
    "/register",
    "/booking",
    "/products",
    "/pets",
  ]) {
    const response = await page.goto(base + path, { waitUntil: "networkidle" });
    const axe = await new AxeBuilder({ page })
      .withTags(["wcag2a", "wcag2aa", "wcag21aa"])
      .analyze();
    results.push({
      path,
      status: response.status(),
      violations: axe.violations.map((v) => ({
        id: v.id,
        impact: v.impact,
        items: v.nodes
          .slice(0, 3)
          .map((n) => ({ target: n.target, summary: n.failureSummary })),
      })),
    });
    if (path === "/") {
      await page.screenshot({
        path: out + "/screenshots/home-desktop.png",
        fullPage: true,
      });
      await page.screenshot({ path: out + "/screenshots/home-preview.png" });
    }
    for (const width of [390, 768, 1440]) {
      await page.setViewportSize({ width, height: 900 });
      const overflow = await page.evaluate(
        () => document.documentElement.scrollWidth > innerWidth,
      );
      if (overflow)
        results.push({
          path,
          width,
          overflow,
          items: await page.evaluate(() =>
            [...document.querySelectorAll("body *")]
              .filter((x) => x.getBoundingClientRect().right > innerWidth + 1)
              .slice(0, 5)
              .map((x) => ({
                tag: x.tagName,
                cl: x.className,
                right: x.getBoundingClientRect().right,
              })),
          ),
        });
    }
    if (path === "/") {
      await page.setViewportSize({ width: 390, height: 844 });
      await page.screenshot({
        path: out + "/screenshots/home-mobile.png",
        fullPage: true,
      });
    }
    await page.setViewportSize({ width: 1440, height: 1050 });
  }
  fs.writeFileSync(
    out + "/browser-smoke.json",
    JSON.stringify({ results, errors }, null, 2),
  );
  async function login(email) {
    await context.clearCookies();
    await page.goto(base + "/login");
    await page.locator("#email").fill(email);
    await page.locator("#password").fill("Test@123");
    await Promise.all([
      page.waitForURL((u) => !u.pathname.endsWith("/login")),
      page.locator('form[action="/login"] button[type="submit"]').click(),
    ]);
  }
  for (const [email, paths] of [
    [
      "admin@cuncung.vn",
      [
        "/admin/operations",
        "/admin/users",
        "/admin/users/4/access",
        "/admin/activity",
        "/admin/appointments",
        "/admin/orders",
      ],
    ],
    [
      "bs.minh@cuncung.vn",
      ["/doctor/operations", "/doctor/appointments", "/doctor/schedule"],
    ],
    [
      "khach1@cuncung.vn",
      ["/customer/booking", "/customer/pets", "/customer/appointments"],
    ],
  ]) {
    await login(email);
    for (const path of paths) {
      const response = await page.goto(base + path, {
        waitUntil: "networkidle",
      });
      const axe = await new AxeBuilder({ page })
        .withTags(["wcag2a", "wcag2aa", "wcag21aa"])
        .analyze();
      results.push({
        path,
        status: response.status(),
        violations: axe.violations.map((v) => ({
          id: v.id,
          impact: v.impact,
          items: v.nodes
            .slice(0, 3)
            .map((n) => ({ target: n.target, summary: n.failureSummary })),
        })),
      });
      if (path.endsWith("/operations"))
        await page.screenshot({
          path:
            out +
            "/screenshots/" +
            (email.startsWith("admin") ? "admin" : "doctor") +
            "-operations.png",
          fullPage: true,
        });
      await page.setViewportSize({ width: 390, height: 844 });
      if (
        await page.evaluate(
          () => document.documentElement.scrollWidth > innerWidth,
        )
      )
        results.push({
          path,
          width: 390,
          overflow: true,
          items: await page.evaluate(() =>
            [...document.querySelectorAll("body *")]
              .filter((x) => x.getBoundingClientRect().right > innerWidth + 1)
              .slice(0, 5)
              .map((x) => ({
                cl: x.className,
                right: x.getBoundingClientRect().right,
              })),
          ),
        });
      await page.setViewportSize({ width: 1440, height: 1050 });
    }
  }
  fs.writeFileSync(
    out + "/browser-smoke.json",
    JSON.stringify({ results, errors }, null, 2),
  );
  console.log(
    JSON.stringify(
      {
        pages: results.filter((x) => x.status).length,
        failures: results.filter(
          (x) => (x.status && x.status !== 200) || x.overflow,
        ),
        accessibility: results
          .filter((x) => x.violations?.length)
          .map((x) => ({
            path: x.path,
            issues: x.violations.map((v) => v.id),
          })),
        errors,
      },
      null,
      2,
    ),
  );
  await browser.close();
  if (
    errors.length ||
    results.some(
      (x) =>
        (x.status && x.status !== 200) || x.overflow || x.violations?.length,
    )
  )
    process.exitCode = 1;
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
