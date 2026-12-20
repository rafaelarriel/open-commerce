export function formatDate(value: Date, locale: string) { return new Intl.DateTimeFormat(locale).format(value); }
export function formatNumber(value: number, locale: string) { return new Intl.NumberFormat(locale).format(value); }
export function formatMoney(value: number, locale: string, currency: string) { return new Intl.NumberFormat(locale, { style: 'currency', currency }).format(value); }
