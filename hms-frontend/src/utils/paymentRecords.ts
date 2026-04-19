export function normalizeLatestPaymentRecords(items: any[]): any[] {
  const latestByObligation = new Map<string, any>();

  for (const payment of items || []) {
    const key = [
      payment?.studentId ?? 'NA',
      payment?.feeType ?? 'NA',
      payment?.semester ?? 'NA',
      payment?.category ?? 'NA',
    ].join('|');

    const existing = latestByObligation.get(key);
    if (!existing) {
      latestByObligation.set(key, payment);
      continue;
    }

    const currentTs = new Date(payment?.updatedAt || payment?.createdAt || 0).getTime();
    const existingTs = new Date(existing?.updatedAt || existing?.createdAt || 0).getTime();
    if (currentTs >= existingTs) {
      latestByObligation.set(key, payment);
    }
  }

  return Array.from(latestByObligation.values()).sort(
    (a, b) => new Date(b?.updatedAt || b?.createdAt || 0).getTime() - new Date(a?.updatedAt || a?.createdAt || 0).getTime()
  );
}
