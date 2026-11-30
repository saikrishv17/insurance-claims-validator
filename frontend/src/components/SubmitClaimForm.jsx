import { useEffect, useState } from "react";
import { api } from "../api.js";
import ClaimDetail from "./ClaimDetail.jsx";

const EMPTY = { policyNumber: "", claimantName: "", serviceDate: "", amount: "", description: "" };

export default function SubmitClaimForm() {
  const [policies, setPolicies] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [errors, setErrors] = useState({});
  const [message, setMessage] = useState(null);
  const [result, setResult] = useState(null);

  useEffect(() => {
    api.listPolicies().then(setPolicies, () => setPolicies([]));
  }, []);

  const update = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  async function handleSubmit(e) {
    e.preventDefault();
    setErrors({});
    setMessage(null);
    try {
      setResult(await api.submitClaim({ ...form, amount: form.amount === "" ? null : Number(form.amount) }));
      setForm(EMPTY);
    } catch (err) {
      setErrors(err.fieldErrors ?? {});
      setMessage(err.message);
    }
  }

  return (
    <div className="split">
      <form className="card form" onSubmit={handleSubmit} noValidate>
        <h2>Submit a claim</h2>
        <label>
          Policy
          <select value={form.policyNumber} onChange={update("policyNumber")}>
            <option value="">Select a policy</option>
            {policies.map((p) => (
              <option key={p.policyNumber} value={p.policyNumber}>
                {p.policyNumber} ({p.holderName})
              </option>
            ))}
          </select>
          <FieldError message={errors.policyNumber} />
        </label>
        <label>
          Claimant name
          <input value={form.claimantName} onChange={update("claimantName")} />
          <FieldError message={errors.claimantName} />
        </label>
        <label>
          Service date
          <input type="date" value={form.serviceDate} onChange={update("serviceDate")} />
          <FieldError message={errors.serviceDate} />
        </label>
        <label>
          Amount (USD)
          <input type="number" min="0.01" step="0.01" value={form.amount} onChange={update("amount")} />
          <FieldError message={errors.amount} />
        </label>
        <label>
          Description
          <textarea value={form.description} maxLength={1000} onChange={update("description")} />
        </label>
        <button type="submit">Submit claim</button>
        {message && <p className="error">{message}</p>}
      </form>
      {result && <ClaimDetail claim={result} onUpdated={setResult} />}
    </div>
  );
}

function FieldError({ message }) {
  return message ? <span className="field-error">{message}</span> : null;
}
