import { useEffect, useState } from 'react'
import { Box, Card, CardContent, CircularProgress, Divider, Stack, Typography } from '@mui/material'
import AddItemForm from './AddItemForm'
import FavoriteStar from './FavoriteStar'
import { getItems, getShoppingList } from './api/client'
import type { ItemResponse, ShoppingListDetailResponse } from './api/types'
import { formatCents, toCents } from './money'
import type { Sync } from './sync'

interface Props {
  sync: Sync
  marking: boolean
  mark: (id: number) => Promise<void>
}

// The middle panel. Owns the item catalog so it is fetched once, not on every list open.
export default function ShoppingListDetail({
  listId,
  onItemAdded,
  ...rest
}: Props & { listId?: string; onItemAdded: () => void }) {
  const [catalog, setCatalog] = useState<ItemResponse[]>()
  const [catalogError, setCatalogError] = useState<Error>()

  useEffect(() => {
    let stale = false
    getItems().then(
      (response) => {
        if (!stale) setCatalog(response)
      },
      (e: Error) => {
        if (!stale) setCatalogError(e)
      },
    )
    return () => {
      stale = true
    }
  }, [])

  if (listId === undefined) {
    return <Typography color="text.secondary">Select a list</Typography>
  }
  // key: choosing another list remounts the content (loading state, empty add-item form).
  return (
    <ListContent
      key={listId}
      listId={Number(listId)}
      catalog={catalog}
      catalogError={catalogError}
      onItemAdded={onItemAdded}
      {...rest}
    />
  )
}

function ListContent({
  listId,
  catalog,
  catalogError,
  onItemAdded,
  sync,
  marking,
  mark,
}: Props & {
  listId: number
  catalog?: ItemResponse[]
  catalogError?: Error
  onItemAdded: () => void
}) {
  const [data, setData] = useState<ShoppingListDetailResponse>()
  const [error, setError] = useState<Error>()
  const [loading, setLoading] = useState(true)
  // Bumped to reload the list (no spinner, the form stays put).
  const [reloadKey, setReloadKey] = useState(0)
  const [seenSync, setSeenSync] = useState(sync)
  const [markError, setMarkError] = useState<Error>()

  // A new sync signal: reload silently, unless a favorite was marked that this list is not involved in.
  // Adjusted during render, not in an effect.
  if (seenSync !== sync) {
    setSeenSync(sync)
    if (sync.markedId === undefined || data?.favorite || data?.id === sync.markedId) {
      setReloadKey((k) => k + 1)
    }
  }

  const onMark = () => {
    setMarkError(undefined)
    mark(listId).catch((e: Error) => setMarkError(e))
  }

  useEffect(() => {
    let stale = false
    getShoppingList(listId).then(
      (response) => {
        if (stale) return
        setData(response)
        setError(undefined)
        setLoading(false)
      },
      (e: Error) => {
        if (stale) return
        setError(e)
        setLoading(false)
      },
    )
    return () => {
      stale = true
    }
  }, [listId, reloadKey])

  const items = data?.items ?? []

  return (
    <Stack spacing={2}>
      {loading && (
        <Stack direction="row" spacing={1} sx={{ alignItems: 'center', justifyContent: 'center', py: 4 }}>
          <CircularProgress size={20} />
          <Typography color="text.secondary">Loading...</Typography>
        </Stack>
      )}
      {!loading && error && <Typography color="error">{error.message}</Typography>}
      {!loading && !error && data && (
        <>
          <Box>
            <Stack direction="row" spacing={1} sx={{ alignItems: 'baseline', flexWrap: 'wrap' }}>
              <Typography variant="h4" component="h2" sx={{ fontWeight: 700 }}>
                {data.name}
              </Typography>
              <Typography variant="h5" color="text.secondary">
                {formatCents(toCents(data.totalPrice))}
              </Typography>
              <FavoriteStar favorite={data.favorite} disabled={marking} onMark={onMark} />
            </Stack>
            {data.description && <Typography color="text.secondary">{data.description}</Typography>}
            {markError && <Typography color="error">{markError.message}</Typography>}
          </Box>
          <Card sx={{ boxShadow: 1 }}>
            <CardContent>
              {items.length === 0 ? (
                <Typography color="text.secondary" sx={{ textAlign: 'center', py: 2 }}>
                  No items yet
                </Typography>
              ) : (
                <Stack spacing={1.5} divider={<Divider />}>
                  {items.map((item) => (
                    <Stack
                      key={item.itemId}
                      direction="row"
                      spacing={2}
                      sx={{ justifyContent: 'space-between', alignItems: 'baseline' }}
                    >
                      <Box>
                        <Typography>{item.name}</Typography>
                        <Typography variant="body2" color="text.secondary">
                          {item.quantity} x {formatCents(toCents(item.price))}
                        </Typography>
                      </Box>
                      <Typography>{formatCents(toCents(item.price) * item.quantity)}</Typography>
                    </Stack>
                  ))}
                </Stack>
              )}
            </CardContent>
          </Card>
          <AddItemForm listId={listId} catalog={catalog} catalogError={catalogError} onAdded={onItemAdded} />
        </>
      )}
    </Stack>
  )
}
