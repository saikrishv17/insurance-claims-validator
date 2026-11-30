import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import SubmitClaimForm from "../components/SubmitClaimForm.jsx";

const policies = [{ policyNumber: "POL-1001", holderName: "Maria Lopez" }];

function respond(status, body) {
  return Promise.resolve({ ok: status < 400, status, json: () => Promise.resolve(body) });
}

afterEach(() => vi.unstubAllGlobals());

describe("SubmitClaimForm", () => {
  it("shows field errors returned by the API", async () => {
    const fetch = vi.fn((url, opts) =>
      opts?.method === "POST"
        ? respond(400, { message: "Validation failed", fieldErrors: { claimantName: "must not be blank" } })
        : respond(200, policies),
    );
    vi.stubGlobal("fetch", fetch);

    render(<SubmitClaimForm />);
    await screen.findByRole("option", { name: /POL-1001/ });
    await userEvent.click(screen.getByRole("button", { name: "Submit claim" }));

    expect(await screen.findByText("must not be blank")).toBeInTheDocument();
    expect(screen.getByText("Validation failed")).toBeInTheDocument();
  });

  it("shows the validated claim after submitting", async () => {
    const created = {
      id: 1, policyNumber: "POL-1001", claimantName: "Maria Lopez", serviceDate: "2026-05-01",
      amount: 120, status: "APPROVED", findings: [],
    };
    const fetch = vi.fn((url, opts) => (opts?.method === "POST" ? respond(201, created) : respond(200, policies)));
    vi.stubGlobal("fetch", fetch);

    render(<SubmitClaimForm />);
    await screen.findByRole("option", { name: /POL-1001/ });
    await userEvent.selectOptions(screen.getByLabelText("Policy"), "POL-1001");
    await userEvent.type(screen.getByLabelText("Claimant name"), "Maria Lopez");
    await userEvent.type(screen.getByLabelText("Amount (USD)"), "120");
    await userEvent.click(screen.getByRole("button", { name: "Submit claim" }));

    expect(await screen.findByText("Claim #1")).toBeInTheDocument();
    const sent = JSON.parse(fetch.mock.calls.find(([, o]) => o?.method === "POST")[1].body);
    expect(sent).toMatchObject({ policyNumber: "POL-1001", claimantName: "Maria Lopez", amount: 120 });
  });
});
