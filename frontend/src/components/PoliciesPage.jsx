import { useEffect, useState } from "react";
import { api } from "../api.js";
import { date, money } from "../format.js";

const EMPTY = { policyNumber: "", holderName: "", startDate: "", endDate: "", coverageLimit: "" };

export default function PoliciesPage() {
  const [policies, setPolicies] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState(null);

  const load = () => api.listPolicies().then(setPolicies, (e) => setError(e.message));
  useEffect(() => {
    load();
  }, []);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  async function handleSubmit(e) {
    e.preventDefault();
    setError(null);
    try {
      await api.createPolicy({ ...form, coverageLimit: Number(form.coverageLimit) || null });
      setForm(EMPTY);
      load();
    } catch (err) {
      const fields = Object.entries(err.fieldErrors ?? {}).map(([k, v]) => `${k}: ${v}`);
      setError([err.message, ...fields].join(" · "));
    }
  }

  return (
    <div className="split">
      <section className="card">
        <h2>Policies</h2>
        <table>
          <thead>
            <tr>
              <th>Policy</th>
              <th>Holder</th>
              <th>Coverage period</th>
              <th className="num">Limit</th>
              <th className="num">Remaining</th>
              <th>Active</th>
            </tr>
          </thead>
          <tbody>
            {policies.map((p) => (
              <tr key={p.policyNumber}>
                <td>{p.policyNumber}</td>
                <td>{p.holderName}</td>
                <td>
                  {date(p.startDate)} – {date(p.endDate)}
                </td>
                <td className="num">{money(p.coverageLimit)}</td>
                <td className="num">{money(p.remainingCoverage)}</td>
                <td>{p.active ? "Yes" : "No"}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <form className="card form" onSubmit={handleSubmit}>
        <h2>New policy</h2>
        <label>
          Policy number
          <input value={form.policyNumber} onChange={update("policyNumber")} />
        </label>
        <label>
          Holder name
          <input value={form.holderName} onChange={update("holderName")} />
        </label>
        <label>
          Start date
          <input type="date" value={form.startDate} onChange={update("startDate")} />
        </label>
        <label>
          End date
          <input type="date" value={form.endDate} onChange={update("endDate")} />
        </label>
        <label>
          Coverage limit (USD)
          <input type="number" min="0.01" step="0.01" value={form.coverageLimit} onChange={update("coverageLimit")} />
        </label>
        <button type="submit">Create policy</button>
        {error && <p className="error">{error}</p>}
      </form>
    </div>
  );
}
