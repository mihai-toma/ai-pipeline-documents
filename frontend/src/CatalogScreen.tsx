import { useState } from 'react'
import { Box, Button, Card, CardContent, CircularProgress, Divider, Stack, TextField, Typography } from '@mui/material'
import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import { Link as RouterLink } from 'react-router'
import CategoryDialog from './CategoryDialog'
import FormDialog from './FormDialog'
import ItemDialog from './ItemDialog'
import { deleteCategory, deleteItem, getItemLists } from './api/client'
import type { CategoryResponse, ItemResponse, ShoppingListNameResponse } from './api/types'
import { formatCents, toCents } from './money'
import useCatalog from './useCatalog'

const itemWarning = (name: string, lists: ShoppingListNameResponse[]) => {
  if (lists.length === 0) return `Delete ${name}?`
  if (lists.length > 5) return `are you sure you want to delete ${name}, it exists in more than 5 lists`
  return `are you sure you want to delete ${name}, it exists in your list: ${lists.map((l) => l.name).join(', ')}`
}

// One column: items or categories. Only the user's own can be deleted, or edited unless editDefaults is set.
function CatalogSection<T extends { id: number; name: string; userCreated: boolean }>({
  title,
  addLabel,
  rows,
  detail,
  editDefaults = false,
  onAdd,
  onEdit,
  onDelete,
}: {
  title: string
  addLabel: string
  rows: T[]
  detail?: (row: T) => string
  editDefaults?: boolean
  onAdd: () => void
  onEdit: (row: T) => void
  onDelete: (row: T) => void
}) {
  const [search, setSearch] = useState('')
  const query = search.trim().toLowerCase()

  return (
    <Stack spacing={2}>
      <Button variant="contained" onClick={onAdd} sx={{ alignSelf: 'flex-start' }}>
        {addLabel}
      </Button>
      <Card sx={{ boxShadow: 1 }}>
        <CardContent>
          <Typography variant="h5" component="h3" sx={{ mb: 2 }}>
            {title}
          </Typography>
          <TextField
            type="search"
            size="small"
            fullWidth
            label={`Search ${title.toLowerCase()}`}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            sx={{ mb: 2 }}
          />
          <Stack spacing={1.5} divider={<Divider />}>
            {rows
              .filter((row) => row.name.toLowerCase().includes(query))
              .map((row) => (
                <Stack key={row.id} direction="row" spacing={1} sx={{ alignItems: 'center' }}>
                  <Box sx={{ flexGrow: 1, minWidth: 0, overflowWrap: 'anywhere' }}>
                    <Typography>{row.name}</Typography>
                    {detail && (
                      <Typography variant="body2" color="text.secondary">
                        {detail(row)}
                      </Typography>
                    )}
                  </Box>
                  {(row.userCreated || editDefaults) && (
                    <Button aria-label={`Edit ${row.name}`} onClick={() => onEdit(row)}>
                      Edit
                    </Button>
                  )}
                  {row.userCreated && (
                    <Button color="error" aria-label={`Delete ${row.name}`} onClick={() => onDelete(row)}>
                      Delete
                    </Button>
                  )}
                </Stack>
              ))}
          </Stack>
        </CardContent>
      </Card>
    </Stack>
  )
}

export default function CatalogScreen() {
  const catalog = useCatalog()
  const { data } = catalog
  // The open dialog; without an item or category it creates a new one.
  const [itemDialog, setItemDialog] = useState<{ item?: ItemResponse }>()
  const [categoryDialog, setCategoryDialog] = useState<{ category?: CategoryResponse }>()
  // The delete waiting for the user's confirmation.
  const [pending, setPending] = useState<{ title: string; message: string; remove: () => Promise<void> }>()
  const [lookupError, setLookupError] = useState<Error>()

  const askDeleteItem = (item: ItemResponse) => {
    setLookupError(undefined)
    getItemLists(item.id).then(
      (lists) =>
        setPending({ title: 'Delete item', message: itemWarning(item.name, lists), remove: () => deleteItem(item.id) }),
      (e: Error) => setLookupError(e),
    )
  }

  // Closes whichever dialog saved or deleted, then reloads.
  const done = () => {
    setItemDialog(undefined)
    setCategoryDialog(undefined)
    setPending(undefined)
    catalog.reload()
  }

  return (
    <Stack spacing={2} sx={{ maxWidth: 1000, mx: 'auto' }}>
      <Button
        component={RouterLink}
        to="/"
        variant="outlined"
        startIcon={<ArrowBackIcon />}
        sx={{ alignSelf: 'flex-start' }}
      >
        Back to shopping lists
      </Button>
      <Typography variant="h4" component="h2" sx={{ fontWeight: 700 }}>
        Manage catalog
      </Typography>
      {catalog.error && <Typography color="error">{catalog.error.message}</Typography>}
      {lookupError && <Typography color="error">{lookupError.message}</Typography>}
      {!data && !catalog.error && <CircularProgress sx={{ alignSelf: 'center' }} aria-label="Loading" />}
      {data && (
        <>
          <Box
            sx={{
              display: 'grid',
              gap: 3,
              gridTemplateColumns: { xs: 'minmax(0, 1fr)', md: 'repeat(2, minmax(0, 1fr))' },
              alignItems: 'start',
            }}
          >
            <CatalogSection
              title="Items"
              addLabel="New item"
              rows={data.items}
              detail={(i) => `${formatCents(toCents(i.price))} - ${i.category.name}`}
              editDefaults
              onAdd={() => setItemDialog({})}
              onEdit={(item) => setItemDialog({ item })}
              onDelete={askDeleteItem}
            />
            <CatalogSection
              title="Categories"
              addLabel="New category"
              rows={data.categories}
              onAdd={() => setCategoryDialog({})}
              onEdit={(category) => setCategoryDialog({ category })}
              onDelete={(c) =>
                setPending({
                  title: 'Delete category',
                  message: `Delete ${c.name}? Its items move to Other.`,
                  remove: () => deleteCategory(c.id),
                })
              }
            />
          </Box>
          {itemDialog && (
            <ItemDialog
              item={itemDialog.item}
              categories={data.categories}
              onCategoryCreated={catalog.categoryCreated}
              onSaved={done}
              onClose={() => setItemDialog(undefined)}
            />
          )}
        </>
      )}
      {categoryDialog && (
        <CategoryDialog category={categoryDialog.category} onSaved={done} onClose={() => setCategoryDialog(undefined)} />
      )}
      {pending && (
        <FormDialog
          title={pending.title}
          action="Delete"
          submit={() => pending.remove().then(done)}
          onClose={() => setPending(undefined)}
        >
          <Typography>{pending.message}</Typography>
        </FormDialog>
      )}
    </Stack>
  )
}
