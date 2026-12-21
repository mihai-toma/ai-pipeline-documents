import { useRef, useState, type FormEvent } from 'react'
import { flushSync } from 'react-dom'
import { Button, Card, CardContent, Stack, TextField, Typography } from '@mui/material'
import { createShoppingList } from './api/client'

const MAX = 255

export default function AddShoppingListForm({ onCreated }: { onCreated: () => void }) {
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [nameError, setNameError] = useState(false)
  const [error, setError] = useState<Error>()
  const [sending, setSending] = useState(false)
  const nameRef = useRef<HTMLInputElement>(null)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setError(undefined)
    const trimmedName = name.trim()
    if (!trimmedName) {
      setNameError(true)
      return
    }
    setSending(true)
    try {
      await createShoppingList({ name: trimmedName, description: description.trim() || null })
    } catch (err) {
      setError(err as Error)
      setSending(false)
      return
    }
    setName('')
    setDescription('')
    // Inputs are disabled while sending; re-enable them before moving focus.
    flushSync(() => setSending(false))
    nameRef.current?.focus()
    onCreated()
  }

  return (
    <Card sx={{ boxShadow: 1 }}>
      <CardContent>
        <form onSubmit={submit} noValidate>
          <Stack spacing={2}>
            <TextField
              label="Name"
              required
              value={name}
              disabled={sending}
              inputRef={nameRef}
              slotProps={{ htmlInput: { maxLength: MAX } }}
              error={nameError}
              helperText={nameError ? 'Name is required' : undefined}
              onChange={(e) => {
                setName(e.target.value)
                setNameError(false)
                setError(undefined)
              }}
            />
            <TextField
              label="Description"
              value={description}
              disabled={sending}
              slotProps={{ htmlInput: { maxLength: MAX } }}
              onChange={(e) => {
                setDescription(e.target.value)
                setError(undefined)
              }}
            />
            {error && <Typography color="error">{error.message}</Typography>}
            <Button type="submit" variant="contained" disabled={sending} sx={{ alignSelf: 'flex-end' }}>
              {sending ? 'Adding...' : 'Add list'}
            </Button>
          </Stack>
        </form>
      </CardContent>
    </Card>
  )
}
