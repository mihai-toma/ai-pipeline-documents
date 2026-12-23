import { useState } from 'react'
import { TextField } from '@mui/material'
import FormDialog from './FormDialog'
import { createCategory, updateCategory } from './api/client'
import type { CategoryResponse } from './api/types'

// Creates a category, or renames the given one.
export default function CategoryDialog({
  category,
  onSaved,
  onClose,
}: {
  category?: CategoryResponse
  onSaved: (category: CategoryResponse) => void
  onClose: () => void
}) {
  const [name, setName] = useState(category?.name ?? '')
  const [submitted, setSubmitted] = useState(false)
  const nameError = submitted && !name.trim()

  const submit = () => {
    setSubmitted(true)
    if (!name.trim()) return
    const req = { name: name.trim() }
    return (category ? updateCategory(category.id, req) : createCategory(req)).then(onSaved)
  }

  return (
    <FormDialog
      title={category ? 'Edit category' : 'New category'}
      duplicateMessage="A category with this name already exists"
      submit={submit}
      onClose={onClose}
    >
      <TextField
        label="Name"
        required
        autoFocus
        value={name}
        slotProps={{ htmlInput: { maxLength: 255 } }}
        error={nameError}
        helperText={nameError ? 'Name is required' : undefined}
        onChange={(e) => setName(e.target.value)}
      />
    </FormDialog>
  )
}
