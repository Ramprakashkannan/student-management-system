export function dateInputValue(value) {
  if (!value) {
    return '';
  }
  return String(value).slice(0, 10);
}

export function nullableString(value) {
  const trimmed = String(value ?? '').trim();
  return trimmed || null;
}

export function requiredString(value) {
  return String(value ?? '').trim();
}

export function integerOrNull(value) {
  if (value === '' || value === null || value === undefined) {
    return null;
  }
  const parsed = Number(value);
  return Number.isNaN(parsed) ? null : parsed;
}

export function numberOrNull(value) {
  if (value === '' || value === null || value === undefined) {
    return null;
  }
  const parsed = Number(value);
  return Number.isNaN(parsed) ? null : parsed;
}

export function cleanPayload(payload) {
  return Object.fromEntries(
    Object.entries(payload).filter(([, value]) => value !== undefined && value !== null)
  );
}
