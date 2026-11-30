import { describe, expect, it } from "vitest";
import { date, money, statusLabel } from "../format.js";

describe("format", () => {
  it("formats money as USD", () => {
    expect(money(1234.5)).toBe("$1,234.50");
    expect(money(null)).toBe("");
  });

  it("formats ISO dates as MM/DD/YYYY", () => {
    expect(date("2026-05-01")).toBe("05/01/2026");
    expect(date("2026-05-01T10:30:00")).toBe("05/01/2026");
  });

  it("labels statuses", () => {
    expect(statusLabel("NEEDS_REVIEW")).toBe("Needs review");
    expect(statusLabel("APPROVED")).toBe("Approved");
  });
});
