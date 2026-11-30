import { useState } from "react";
import { api } from "../api.js";
import { date, money } from "../format.js";
import StatusBadge from "./StatusBadge.jsx";

export default function ClaimDetail({ claim, onUpdated }) {
  const [note, setNote] = useState("");
  const [error, setError] = useState(null);
  const [busy, setBusy] = useState(false);

  async function decide(decision) {
    setBusy(true);
    setError(null);
    try {
      onUpdated(await api.reviewClaim(claim.id, decision, note));
      setNote("");
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="card">
      <h2>
        Claim #{claim.id} <StatusBadge status={claim.status} />
      </h2>
      <dl className="details">
        <dt>Policy</dt>
        <dd>{claim.policyNumber}</dd>
        <dt>Claimant</dt>
        <dd>{claim.claimantName}</dd>
        <dt>Service date</dt>
        <dd>{date(claim.serviceDate)}</dd>
        <dt>Amount</dt>
        <dd>{money(claim.amount)}</dd>
        {claim.description && (
          <>
            <dt>Description</dt>
            <dd>{claim.description}</dd>
          </>
        )}
        {claim.reviewerNote && (
          <>
            <dt>Reviewer note</dt>
            <dd>{claim.reviewerNote}</dd>
          </>
        )}
      </dl>

      <h3>Validation findings</h3>
      {claim.findings.length === 0 ? (
        <p className="muted">All checks passed.</p>
      ) : (
        <ul className="findings">
          {claim.findings.map((f) => (
            <li key={f.rule} className={`finding finding-${f.severity.toLowerCase()}`}>
              <strong>{f.rule}</strong> {f.message}
            </li>
          ))}
        </ul>
      )}

      {claim.status === "NEEDS_REVIEW" && (
        <div className="review">
          <textarea
            placeholder="Reviewer note (optional)"
            value={note}
            maxLength={500}
            onChange={(e) => setNote(e.target.value)}
          />
          <div className="actions">
            <button disabled={busy} onClick={() => decide("APPROVED")}>
              Approve
            </button>
            <button disabled={busy} className="danger" onClick={() => decide("REJECTED")}>
              Reject
            </button>
          </div>
          {error && <p className="error">{error}</p>}
        </div>
      )}
    </section>
  );
}
