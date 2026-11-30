const usd = new Intl.NumberFormat("en-US", { style: "currency", currency: "USD" });

export function money(value) {
  return value == null ? "" : usd.format(Number(value));
}

export function date(value) {
  if (!value) return "";
  const [y, m, d] = value.slice(0, 10).split("-");
  return `${m}/${d}/${y}`;
}

export function statusLabel(status) {
  return status === "NEEDS_REVIEW" ? "Needs review" : status.charAt(0) + status.slice(1).toLowerCase();
}
