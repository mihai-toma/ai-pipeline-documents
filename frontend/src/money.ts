// Prices have two decimals; do the arithmetic in cents to avoid float noise.
export const toCents = (price: number) => Math.round(price * 100)

export const formatCents = (cents: number) => (cents / 100).toFixed(2)
