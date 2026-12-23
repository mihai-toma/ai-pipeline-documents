import { useRef, useState, type FormEvent } from 'react'
import { flushSync } from 'react-dom'
import { Autocomplete, Button, Card, CardContent, MenuItem, Stack, TextField, Typography } from '@mui/material'
import ItemDialog from './ItemDialog'
import { addItem } from './api/client'
import type { ItemResponse } from './api/types'
import { formatCents, toCents } from './money'
import type { Catalog } from './useCatalog'

interface Props {
  listId: number
  catalog: Catalog
  onAdded: () => void
}

export default function AddItemForm({ listId, catalog, onAdded }: Props) {
  const { data, error: catalogError } = catalog
  // 0 = all categories.
  const [categoryId, setCategoryId] = useState(0)
  const [creating, setCreating] = useState(false)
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

  const chooseCategory = (id: number) => {
    setCategoryId(id)
    if (id && item && item.category.id !== id) setItem(null)
  }

  const onCreated = (created: ItemResponse) => {
    catalog.itemCreated(created)
    setItem(created)
    setItemError(false)
    setError(undefined)
    // The filter must not hide the new item.
    if (categoryId && created.category.id !== categoryId) setCategoryId(0)
    setCreating(false)
  }

  // The dialog stays outside this form: React bubbles its submit event through the portal.
  return (
    <>
      <Card sx={{ boxShadow: 1 }}>
        <CardContent>
          <form onSubmit={submit} noValidate>
            <Stack spacing={2}>
              <TextField
                select
                label="Category"
                value={categoryId}
                disabled={sending || !data}
                onChange={(e) => chooseCategory(Number(e.target.value))}
              >
                <MenuItem value={0}>All categories</MenuItem>
                {data?.categories.map((c) => (
                  <MenuItem key={c.id} value={c.id}>
                    {c.name}
                  </MenuItem>
                ))}
              </TextField>
              {catalogError ? (
                <Typography color="error">{catalogError.message}</Typography>
              ) : (
                <Autocomplete
                  options={data?.items.filter((i) => !categoryId || i.category.id === categoryId) ?? []}
                  loading={!data}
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
              <Stack direction="row" sx={{ justifyContent: 'space-between' }}>
                <Button disabled={sending || !data} onClick={() => setCreating(true)}>
                  New item
                </Button>
                <Button type="submit" variant="contained" disabled={sending || !!catalogError}>
                  {sending ? 'Adding...' : 'Add item'}
                </Button>
              </Stack>
            </Stack>
          </form>
        </CardContent>
      </Card>
      {creating && data && (
        <ItemDialog
          categories={data.categories}
          onCategoryCreated={catalog.categoryCreated}
          onSaved={onCreated}
          onClose={() => setCreating(false)}
        />
      )}
    </>
  )
}
