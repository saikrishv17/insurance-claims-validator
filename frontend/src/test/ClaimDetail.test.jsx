import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import ClaimDetail from "../components/ClaimDetail.jsx";

const claim = {
  id: 7,
  policyNumber: "POL-1001",
  claimantName: "Maria Lopez",
  serviceDate: "2026-05-10",
  amount: 7500,
  description: "MRI scan",
  status: "NEEDS_REVIEW",
  reviewerNote: null,
  findings: [{ rule: "HIGH_AMOUNT", severity: "WARNING", message: "Claims of $5000.00 or more need manual review" }],
};

function mockFetch(status, body) {
  const fn = vi.fn().mockResolvedValue({ ok: status < 400, status, json: () => Promise.resolve(body) });
  vi.stubGlobal("fetch", fn);
  return fn;
}

afterEach(() => vi.unstubAllGlobals());

describe("ClaimDetail", () => {
  it("shows claim fields and findings", () => {
    render(<ClaimDetail claim={claim} onUpdated={() => {}} />);
    expect(screen.getByText("$7,500.00")).toBeInTheDocument();
    expect(screen.getByText("HIGH_AMOUNT")).toBeInTheDocument();
    expect(screen.getByText("Needs review")).toBeInTheDocument();
  });

  it("sends the review decision with the note", async () => {
    const fetch = mockFetch(200, { ...claim, status: "APPROVED", reviewerNote: "ok" });
    const onUpdated = vi.fn();
    render(<ClaimDetail claim={claim} onUpdated={onUpdated} />);

    await userEvent.type(screen.getByPlaceholderText(/reviewer note/i), "ok");
    await userEvent.click(screen.getByRole("button", { name: "Approve" }));

    expect(fetch).toHaveBeenCalledWith("/api/claims/7/review", expect.objectContaining({ method: "POST" }));
    expect(JSON.parse(fetch.mock.calls[0][1].body)).toEqual({ decision: "APPROVED", note: "ok" });
    expect(onUpdated).toHaveBeenCalledWith(expect.objectContaining({ status: "APPROVED" }));
  });

  it("hides review controls once decided", () => {
    render(<ClaimDetail claim={{ ...claim, status: "APPROVED", findings: [] }} onUpdated={() => {}} />);
    expect(screen.queryByRole("button", { name: "Approve" })).not.toBeInTheDocument();
    expect(screen.getByText("All checks passed.")).toBeInTheDocument();
  });

  it("shows server errors", async () => {
    mockFetch(409, { status: 409, message: "Amount exceeds remaining coverage of $100.00" });
    render(<ClaimDetail claim={claim} onUpdated={() => {}} />);
    await userEvent.click(screen.getByRole("button", { name: "Approve" }));
    expect(await screen.findByText(/exceeds remaining coverage/)).toBeInTheDocument();
  });
});
