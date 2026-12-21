import { useEffect, useState, type MouseEvent } from 'react'
import {
  Box,
  Button,
  Card,
  CardActionArea,
  CardContent,
  Chip,
  CircularProgress,
  Stack,
  Typography,
} from '@mui/material'
import { Link, useSearchParams } from 'react-router'
import FavoriteStar from './FavoriteStar'
import { ApiError, getAllShoppingLists, getFavoriteList } from './api/client'
import { formatCents, toCents } from './money'
import type { Sync } from './sync'
import type { ShoppingListDetailResponse, ShoppingListResponse, ShoppingListsResponse } from './api/types'

type CardList = Pick<ShoppingListResponse, 'id' | 'name' | 'description' | 'itemCount' | 'favorite' | 'totalPrice'>

function ListCard({
  list,
  page,
  disabled,
  onMark,
  highlighted,
  selected,
}: {
  list: CardList
  page: number
  disabled: boolean
  onMark: () => void
  highlighted?: boolean
  selected: boolean
}) {
  return (
    <Card
      sx={{
        display: 'flex',
        boxShadow: 1,
        transition: 'box-shadow 0.2s, transform 0.2s',
        '&:hover': { boxShadow: 6, transform: 'translateY(-2px)' },
        ...(highlighted && { border: 2, borderColor: 'warning.main', bgcolor: '#fff8e1' }),
        ...(selected && { border: 2, borderColor: 'primary.main', bgcolor: 'rgba(91, 108, 255, 0.08)' }),
      }}
    >
      <CardActionArea
        component={Link}
        to={`/lists/${list.id}?page=${page + 1}`}
        aria-current={selected ? 'page' : undefined}
        // Clicking the chosen list does nothing (no duplicate history entry).
        onClick={(e: MouseEvent) => selected && e.preventDefault()}
        sx={{ flexGrow: 1 }}
      >
        <CardContent>
          {highlighted && (
            <Typography variant="overline" color="warning.main" sx={{ fontWeight: 700 }}>
              Favorite
            </Typography>
          )}
          <Stack direction="row" spacing={1} sx={{ alignItems: 'baseline', flexWrap: 'wrap' }}>
            <Typography variant="h6" component="h3">
              {list.name}
            </Typography>
            <Typography color="text.secondary">{formatCents(toCents(list.totalPrice))}</Typography>
          </Stack>
          {list.description && <Typography color="text.secondary">{list.description}</Typography>}
          <Chip
            size="small"
            color="primary"
            variant="outlined"
            label={`${list.itemCount} ${list.itemCount === 1 ? 'item' : 'items'}`}
            sx={{ mt: 1 }}
          />
        </CardContent>
      </CardActionArea>
      <Box sx={{ alignSelf: 'flex-start', p: 1 }}>
        <FavoriteStar favorite={list.favorite} disabled={disabled} onMark={onMark} />
      </Box>
    </Card>
  )
}

export default function ShoppingListsScreen({
  refreshKey,
  sync,
  selectedId,
  marking,
  mark,
}: {
  refreshKey: number
  sync: Sync
  selectedId?: number
  marking: boolean
  mark: (id: number) => Promise<void>
}) {
  // The page lives in the URL as ?page=N (1-based, like the "Page X of Y" label); `page` here is 0-based.
  const [searchParams, setSearchParams] = useSearchParams()
  const page = Math.max(parseInt(searchParams.get('page') ?? '1', 10) || 1, 1) - 1
  const [seenPage, setSeenPage] = useState(page)
  const [seenKey, setSeenKey] = useState(refreshKey)
  // Last successful response; kept across page changes and errors so the pager knows totalPages.
  const [data, setData] = useState<ShoppingListsResponse>()
  const [error, setError] = useState<Error>()
  const [loading, setLoading] = useState(true)
  // Favorite section: own state, independent of the cards. Undefined = no favorite (or not loaded yet).
  const [favorite, setFavorite] = useState<ShoppingListDetailResponse>()
  const [favoriteError, setFavoriteError] = useState<Error>()
  const [markError, setMarkError] = useState<Error>()

  const goToPage = (p: number) => setSearchParams({ page: String(p + 1) })

  // A new page (URL change, including Back) or a new key (a list was created): reload.
  // Adjusted during render, not in an effect.
  if (seenPage !== page || seenKey !== refreshKey) {
    setSeenPage(page)
    setSeenKey(refreshKey)
    setLoading(true)
    setError(undefined)
  }

  useEffect(() => {
    let stale = false
    getAllShoppingLists(page).then(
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
  }, [page, refreshKey, sync])

  useEffect(() => {
    let stale = false
    getFavoriteList().then(
      (response) => {
        if (stale) return
        setFavorite(response)
        setFavoriteError(undefined)
      },
      (e: Error) => {
        if (stale) return
        setFavorite(undefined)
        // 404 = no favorite: show nothing, no message.
        setFavoriteError(e instanceof ApiError && e.status === 404 ? undefined : e)
      },
    )
    return () => {
      stale = true
    }
  }, [sync])

  // A reload on `sync` (item added, favorite marked in either panel) is silent: no spinner.
  const onMark = (listId: number) => {
    setMarkError(undefined)
    mark(listId).catch((e: Error) => setMarkError(e))
  }

  const totalPages = Math.max(data?.totalPages ?? 1, 1)
  const lists = data?.shoppingLists ?? []

  return (
    <Stack spacing={2}>
      {favorite && (
        <ListCard
          highlighted
          list={favorite}
          page={page}
          disabled={marking}
          onMark={() => onMark(favorite.id)}
          selected={favorite.id === selectedId}
        />
      )}
      {favoriteError && <Typography color="error">{favoriteError.message}</Typography>}
      {markError && <Typography color="error">{markError.message}</Typography>}
      {loading && (
        <Stack direction="row" spacing={1} sx={{ alignItems: 'center', justifyContent: 'center', py: 4 }}>
          <CircularProgress size={20} />
          <Typography color="text.secondary">Loading...</Typography>
        </Stack>
      )}
      {!loading && error && <Typography color="error">{error.message}</Typography>}
      {!loading && !error && lists.length === 0 && (
        <Typography color="text.secondary" sx={{ textAlign: 'center', py: 4 }}>
          No shopping lists yet
        </Typography>
      )}
      {!loading &&
        !error &&
        lists.map((list) => (
          <ListCard
            key={list.id}
            list={list}
            page={page}
            disabled={marking}
            onMark={() => onMark(list.id)}
            selected={list.id === selectedId}
          />
        ))}
      <Stack direction="row" spacing={2} sx={{ alignItems: 'center', justifyContent: 'center', pt: 1 }}>
        <Button variant="outlined" disabled={page === 0} onClick={() => goToPage(page - 1)}>
          Previous
        </Button>
        <Typography>
          Page {page + 1} of {totalPages}
        </Typography>
        <Button variant="outlined" disabled={page >= totalPages - 1} onClick={() => goToPage(page + 1)}>
          Next
        </Button>
      </Stack>
    </Stack>
  )
}
