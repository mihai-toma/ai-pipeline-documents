import { useState } from 'react'
import { Button, MenuItem, Stack, TextField } from '@mui/material'
import CategoryDialog from './CategoryDialog'
import FormDialog from './FormDialog'
import { createItem, updateItem } from './api/client'
import type { CategoryResponse, ItemResponse } from './api/types'

// Creates an item, or edits the given one.
export default function ItemDialog({
  item,
  categories,
  onCategoryCreated,
  onSaved,
  onClose,
}: {
  item?: ItemResponse
  categories: CategoryResponse[]
  onCategoryCreated: (category: CategoryResponse) => void
  onSaved: (item: ItemResponse) => void
  onClose: () => void
}) {
  const [name, setName] = useState(item?.name ?? '')
  const [price, setPrice] = useState(item?.price.toFixed(2) ?? '')
  const [categoryId, setCategoryId] = useState<number | ''>(item?.category.id ?? '')
  const [description, setDescription] = useState(item?.description ?? '')
  const [submitted, setSubmitted] = useState(false)
  const [addingCategory, setAddingCategory] = useState(false)
  // Only the price of a default item can be changed.
  const locked = item !== undefined && !item.userCreated

  // Digits with an optional dot: no commas, signs or exponents.
  const validPrice = /^(\d+(\.\d*)?|\.\d+)$/.test(price) && Number(price) >= 0.01 && Number(price) <= 99999999.99
  const nameError = submitted && !name.trim()
  const priceError = submitted && !validPrice
  const categoryError = submitted && categoryId === ''

  const submit = () => {
    setSubmitted(true)
    if (!name.trim() || !validPrice || categoryId === '') return
    const req = { name: name.trim(), price: Number(price), description: description.trim() || null, categoryId }
    return (item ? updateItem(item.id, req) : createItem(req)).then(onSaved)
  }

  // CategoryDialog is a sibling, not a child: its submit must not bubble into the item form.
  return (
    <>
      <FormDialog
        title={item ? 'Edit item' : 'New item'}
        duplicateMessage="An item with this name already exists"
        submit={submit}
        onClose={onClose}
      >
        <TextField
          label="Name"
          required
          autoFocus={!locked}
          disabled={locked}
          value={name}
          slotProps={{ htmlInput: { maxLength: 255 } }}
          error={nameError}
          helperText={nameError ? 'Name is required' : undefined}
          onChange={(e) => setName(e.target.value)}
        />
        <TextField
          label="Price"
          required
          autoFocus={locked}
          value={price}
          slotProps={{ htmlInput: { inputMode: 'decimal' } }}
          error={priceError}
          helperText={priceError ? 'Enter 0.01 to 99999999.99, with a dot for decimals and no commas' : undefined}
          onChange={(e) => setPrice(e.target.value)}
        />
        <Stack direction="row" spacing={1} sx={{ alignItems: 'flex-start' }}>
          <TextField
            select
            label="Category"
            required
            disabled={locked}
            value={categoryId}
            error={categoryError}
            helperText={categoryError ? 'Choose a category' : undefined}
            onChange={(e) => setCategoryId(Number(e.target.value))}
            sx={{ flexGrow: 1 }}
          >
            {categories.map((c) => (
              <MenuItem key={c.id} value={c.id}>
                {c.name}
              </MenuItem>
            ))}
          </TextField>
          {!locked && (
            <Button onClick={() => setAddingCategory(true)} sx={{ mt: 1, flexShrink: 0 }}>
              New category
            </Button>
          )}
        </Stack>
        <TextField
          label="Description"
          disabled={locked}
          value={description}
          slotProps={{ htmlInput: { maxLength: 255 } }}
          onChange={(e) => setDescription(e.target.value)}
        />
      </FormDialog>
      {addingCategory && (
        <CategoryDialog
          onSaved={(category) => {
            onCategoryCreated(category)
            setCategoryId(category.id)
            setAddingCategory(false)
          }}
          onClose={() => setAddingCategory(false)}
        />
      )}
    </>
  )
}
