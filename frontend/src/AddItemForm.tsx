import { useRef, useState, type FormEvent } from 'react'
import { flushSync } from 'react-dom'
import { Autocomplete, Button, Card, CardContent, Stack, TextField, Typography } from '@mui/material'
import { addItem } from './api/client'
import type { ItemResponse } from './api/types'
import { formatCents, toCents } from './money'

interface Props {
  listId: number
  catalog?: ItemResponse[]
  catalogError?: Error
  onAdded: () => void
}

export default function AddItemForm({ listId, catalog, catalogError, onAdded }: Props) {
  const [item, setItem] = useState<ItemResponse | null>(null)
  const [quantity, setQuantity] = useState('1')
  const [itemError, setItemError] = useState(false)
  const [quantityError, setQuantityError] = useState(false)
  const [error, setError] = useState<Error>()
  const [sending, setSending] = useState(false)
  const chooserRef = useRef<HTMLInputElement>(null)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(undefined)
    const qty = Number(quantity)
    const badItem = !item
    const badQuantity = quantity.trim() === '' || !Number.isInteger(qty) || qty < 1
    setItemError(badItem)
    setQuantityError(badQuantity)
    if (!item || badQuantity) return
    setSending(true)
    try {
      await addItem(listId, { itemId: item.id, quantity: qty })
    } catch (err) {
      setError(err as Error)
      setSending(false)
      return
    }
    setItem(null)
    setQuantity('1')
    // Inputs are disabled while sending; re-enable them before moving focus.
    flushSync(() => setSending(false))
    chooserRef.current?.focus()
    onAdded()
  }

  return (
    <Card sx={{ boxShadow: 1 }}>
      <CardContent>
        <form onSubmit={submit} noValidate>
          <Stack spacing={2}>
            {catalogError ? (
              <Typography color="error">{catalogError.message}</Typography>
            ) : (
              <Autocomplete
                options={catalog ?? []}
                loading={!catalog}
                value={item}
                disabled={sending}
                getOptionLabel={(o) => `${o.name} (${formatCents(toCents(o.price))})`}
                isOptionEqualToValue={(a, b) => a.id === b.id}
                onChange={(_, value) => {
                  setItem(value)
                  setItemError(false)
                  setError(undefined)
                }}
                renderInput={(params) => (
                  <TextField
                    {...params}
                    label="Item"
                    required
                    inputRef={chooserRef}
                    error={itemError}
                    helperText={itemError ? 'Choose an item' : undefined}
                  />
                )}
              />
            )}
            <TextField
              label="Quantity"
              type="number"
              required
              value={quantity}
              disabled={sending || !!catalogError}
              slotProps={{ htmlInput: { min: 1, step: 1 } }}
              error={quantityError}
              helperText={quantityError ? 'Quantity must be a whole number of at least 1' : undefined}
              onChange={(e) => {
                setQuantity(e.target.value)
                setQuantityError(false)
                setError(undefined)
              }}
            />
            {error && <Typography color="error">{error.message}</Typography>}
            <Button
              type="submit"
              variant="contained"
              disabled={sending || !!catalogError}
              sx={{ alignSelf: 'flex-end' }}
            >
              {sending ? 'Adding...' : 'Add item'}
            </Button>
          </Stack>
        </form>
      </CardContent>
    </Card>
  )
}
