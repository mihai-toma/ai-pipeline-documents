import { useEffect, useState } from 'react'
import { Box, Card, CardContent, CircularProgress, Divider, Stack, Typography } from '@mui/material'
import ListAltIcon from '@mui/icons-material/ListAlt'
import AddItemForm from './AddItemForm'
import FavoriteStar from './FavoriteStar'
import { byName, getShoppingList } from './api/client'
import type { ShoppingListDetailResponse } from './api/types'
import { formatCents, toCents } from './money'
import type { Sync } from './sync'
import useCatalog, { type Catalog } from './useCatalog'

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
  const catalog = useCatalog()

  if (listId === undefined) {
    return (
      // 128px: the top bar plus the page's vertical padding, so the centre is the middle of the free screen area.
      <Stack spacing={1} sx={{ alignItems: 'center', justifyContent: 'center', py: 4, minHeight: { md: 'calc(100vh - 128px)' } }}>
        <ListAltIcon sx={{ fontSize: 96, color: 'text.disabled' }} />
        <Typography variant="h6" component="h2" sx={{ color: 'text.secondary' }}>
          Select a list
        </Typography>
      </Stack>
    )
  }
  // key: choosing another list remounts the content (loading state, empty add-item form).
  return (
    <ListContent
      key={listId}
      listId={Number(listId)}
      catalog={catalog}
      onItemAdded={onItemAdded}
      {...rest}
    />
  )
}

function ListContent({
  listId,
  catalog,
  onItemAdded,
  sync,
  marking,
  mark,
}: Props & {
  listId: number
  catalog: Catalog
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
  // Groups are alphabetical with "Other" last; items keep the name order they arrive in.
  const categories = [...new Map(items.map((i) => [i.category.id, i.category])).values()].sort(
    (a, b) => Number(a.name === 'Other') - Number(b.name === 'Other') || byName(a, b),
  )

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
                <Stack spacing={3}>
                  {categories.map((category) => (
                    <Box key={category.id} component="section">
                      <Typography variant="subtitle2" component="h3" color="primary" sx={{ fontWeight: 700, mb: 1 }}>
                        {category.name}
                      </Typography>
                      <Stack spacing={1.5} divider={<Divider />}>
                        {items
                          .filter((item) => item.category.id === category.id)
                          .map((item) => (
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
                    </Box>
                  ))}
                </Stack>
              )}
            </CardContent>
          </Card>
          <AddItemForm listId={listId} catalog={catalog} onAdded={onItemAdded} />
        </>
      )}
    </Stack>
  )
}
