import { useEffect, useState } from 'react'
import { byName, getCategories, getItems } from './api/client'
import type { CategoryResponse, ItemResponse } from './api/types'

// The items and categories, loaded together.
export default function useCatalog() {
  const [data, setData] = useState<{ items: ItemResponse[]; categories: CategoryResponse[] }>()
  const [error, setError] = useState<Error>()
  const [reloadKey, setReloadKey] = useState(0)

  useEffect(() => {
    let stale = false
    Promise.all([getItems(), getCategories()]).then(
      ([items, categories]) => {
        if (stale) return
        setData({ items, categories })
        setError(undefined)
      },
      (e: Error) => {
        if (!stale) setError(e)
      },
    )
    return () => {
      stale = true
    }
  }, [reloadKey])

  return {
    data,
    error,
    reload: () => setReloadKey((k) => k + 1),
    itemCreated: (item: ItemResponse) => setData((d) => d && { ...d, items: [...d.items, item].sort(byName) }),
    categoryCreated: (category: CategoryResponse) =>
      setData((d) => d && { ...d, categories: [...d.categories, category].sort(byName) }),
  }
}

export type Catalog = ReturnType<typeof useCatalog>
