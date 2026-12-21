import { useState } from 'react'
import { Box, Container, CssBaseline, Stack, ThemeProvider, Typography, createTheme } from '@mui/material'
import { BrowserRouter, Route, Routes, useParams, useSearchParams } from 'react-router'
import AddShoppingListForm from './AddShoppingListForm'
import ShoppingListDetail from './ShoppingListDetail'
import ShoppingListsScreen from './ShoppingListsScreen'
import { markFavorite } from './api/client'
import type { Sync } from './sync'

const theme = createTheme({
  palette: { mode: 'light', primary: { main: '#5b6cff' }, background: { default: '#f6f7fb' } },
  typography: { fontFamily: 'system-ui, -apple-system, "Segoe UI", sans-serif' },
  shape: { borderRadius: 16 },
})

// Shared layout for "/" and "/lists/:listId": the lists on the left, the chosen list in the middle.
function ListsPage() {
  const listId = useParams().listId
  // Bumped when a list is created so the left column reloads (and goes back to page 1).
  const [refreshKey, setRefreshKey] = useState(0)
  // Signal that both panels must reload silently (item added, favorite marked).
  const [sync, setSync] = useState<Sync>({ n: 0 })
  // One mark at a time across both panels.
  const [marking, setMarking] = useState(false)
  const [, setSearchParams] = useSearchParams()

  // Rejects on failure so the panel that started the mark can show the error.
  const mark = (id: number) => {
    setMarking(true)
    return markFavorite(id)
      .then(() => setSync((s) => ({ n: s.n + 1, markedId: id })))
      .finally(() => setMarking(false))
  }

  return (
    <Box
      sx={{
        display: 'grid',
        gap: 3,
        gridTemplateColumns: { xs: 'minmax(0, 1fr)', md: '380px minmax(0, 1fr)' },
        alignItems: 'start',
      }}
    >
      <Stack spacing={2}>
        <Typography variant="h3" component="h1" sx={{ fontWeight: 700 }}>
          Shopping lists
        </Typography>
        <AddShoppingListForm
          onCreated={() => {
            // Page back to 1; the path (and so the chosen list) stays.
            setSearchParams({}, { replace: true })
            setRefreshKey((k) => k + 1)
          }}
        />
        <ShoppingListsScreen
          refreshKey={refreshKey}
          sync={sync}
          selectedId={listId === undefined ? undefined : Number(listId)}
          marking={marking}
          mark={mark}
        />
      </Stack>
      <ShoppingListDetail
        listId={listId}
        sync={sync}
        marking={marking}
        mark={mark}
        onItemAdded={() => setSync((s) => ({ n: s.n + 1 }))}
      />
    </Box>
  )
}

export default function App() {
  return (
    <ThemeProvider theme={theme}>
      <CssBaseline />
      <Container maxWidth="lg" component="main" sx={{ py: 4 }}>
        <BrowserRouter>
          <Routes>
            <Route element={<ListsPage />}>
              <Route path="/" element={null} />
              <Route path="/lists/:listId" element={null} />
            </Route>
          </Routes>
        </BrowserRouter>
      </Container>
    </ThemeProvider>
  )
}
