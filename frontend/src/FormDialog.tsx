import { useState, type FormEvent, type ReactNode } from 'react'
import { Button, Dialog, DialogActions, DialogContent, DialogTitle, Stack, Typography } from '@mui/material'
import { ApiError } from './api/client'

// Open while mounted: the caller unmounts it on close and after a successful submit.
export default function FormDialog({
  title,
  action = 'Save',
  duplicateMessage,
  submit,
  onClose,
  children,
}: {
  title: string
  action?: string
  duplicateMessage?: string
  // Returns nothing when the input is invalid, so nothing is sent.
  submit: () => Promise<unknown> | undefined
  onClose: () => void
  children: ReactNode
}) {
  const [sending, setSending] = useState(false)
  const [error, setError] = useState<string>()

  const onSubmit = (e: FormEvent) => {
    e.preventDefault()
    setError(undefined)
    const sent = submit()
    if (!sent) return
    setSending(true)
    sent.catch((err: Error) => {
      const duplicate = err instanceof ApiError && err.status === 409
      setError((duplicate && duplicateMessage) || err.message)
      setSending(false)
    })
  }

  return (
    <Dialog open fullWidth maxWidth="xs" onClose={() => !sending && onClose()}>
      <form onSubmit={onSubmit} onChange={() => setError(undefined)} noValidate>
        <DialogTitle>{title}</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ pt: 1 }}>
            {children}
            {error && <Typography color="error">{error}</Typography>}
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button disabled={sending} onClick={onClose}>
            Cancel
          </Button>
          <Button type="submit" variant="contained" disabled={sending}>
            {action}
          </Button>
        </DialogActions>
      </form>
    </Dialog>
  )
}
