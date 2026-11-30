import { useState } from "react";
import ClaimsPage from "./components/ClaimsPage.jsx";
import PoliciesPage from "./components/PoliciesPage.jsx";
import SubmitClaimForm from "./components/SubmitClaimForm.jsx";

const TABS = {
  claims: { label: "Claims", Page: ClaimsPage },
  submit: { label: "Submit claim", Page: SubmitClaimForm },
  policies: { label: "Policies", Page: PoliciesPage },
};

export default function App() {
  const [tab, setTab] = useState("claims");
  const { Page } = TABS[tab];

  return (
    <>
      <header>
        <h1>Claims Validator</h1>
        <nav>
          {Object.entries(TABS).map(([key, { label }]) => (
            <button key={key} className={key === tab ? "tab active" : "tab"} onClick={() => setTab(key)}>
              {label}
            </button>
          ))}
        </nav>
      </header>
      <main>
        <Page key={tab} />
      </main>
    </>
  );
}
