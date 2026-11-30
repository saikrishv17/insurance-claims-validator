import { useEffect, useState } from "react";
import { api } from "../api.js";
import { date, money } from "../format.js";
import ClaimDetail from "./ClaimDetail.jsx";
import StatusBadge from "./StatusBadge.jsx";

const FILTERS = ["", "NEEDS_REVIEW", "APPROVED", "REJECTED"];

export default function ClaimsPage() {
  const [status, setStatus] = useState("");
  const [claims, setClaims] = useState([]);
  const [selected, setSelected] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    api.listClaims(status).then(setClaims, (e) => setError(e.message));
  }, [status]);

  function handleUpdated(updated) {
    setSelected(updated);
    setClaims((list) =>
      list
        .map((c) => (c.id === updated.id ? updated : c))
        .filter((c) => !status || c.status === status),
    );
  }

  return (
    <div className="split">
      <section className="card">
        <div className="toolbar">
          <h2>Claims</h2>
          <select aria-label="Filter by status" value={status} onChange={(e) => setStatus(e.target.value)}>
            {FILTERS.map((s) => (
              <option key={s} value={s}>
                {s ? s.replace("_", " ").toLowerCase() : "all statuses"}
              </option>
            ))}
          </select>
        </div>
        {error && <p className="error">{error}</p>}
        {claims.length === 0 ? (
          <p className="muted">No claims yet.</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>Policy</th>
                <th>Claimant</th>
                <th>Service date</th>
                <th className="num">Amount</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {claims.map((c) => (
                <tr
                  key={c.id}
                  className={selected?.id === c.id ? "selected" : ""}
                  onClick={() => setSelected(c)}
                >
                  <td>{c.id}</td>
                  <td>{c.policyNumber}</td>
                  <td>{c.claimantName}</td>
                  <td>{date(c.serviceDate)}</td>
                  <td className="num">{money(c.amount)}</td>
                  <td>
                    <StatusBadge status={c.status} />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
      {selected && <ClaimDetail claim={selected} onUpdated={handleUpdated} />}
    </div>
  );
}
