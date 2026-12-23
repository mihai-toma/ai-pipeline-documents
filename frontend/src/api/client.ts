import type {
  AddItemRequest,
  CategoryRequest,
  CategoryResponse,
  CreateShoppingListRequest,
  ItemRequest,
  ItemResponse,
  ShoppingListDetailResponse,
  ShoppingListItemResponse,
  ShoppingListNameResponse,
  ShoppingListResponse,
  ShoppingListsResponse,
} from './types'

export class ApiError extends Error {
  readonly status: number

  constructor(status: number) {
    super(`Request failed with status ${status}`)
    this.name = 'ApiError'
    this.status = status
  }
}

async function request<T>(
  path: string,
  body?: unknown,
  method = body === undefined ? 'GET' : 'POST',
): Promise<T> {
  const response = await fetch(`/api${path}`, {
    method,
    headers: {
      Accept: 'application/json',
      ...(body === undefined ? {} : { 'Content-Type': 'application/json' }),
    },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  if (!response.ok) throw new ApiError(response.status)
  // 204 (delete) has no body to parse.
  return (response.status === 204 ? undefined : response.json()) as Promise<T>
}

export const byName = (a: { name: string }, b: { name: string }) => a.name.localeCompare(b.name)

export const createShoppingList = (req: CreateShoppingListRequest) =>
  request<ShoppingListResponse>('/shopping-lists', req)

export const addItem = (listId: number, req: AddItemRequest) =>
  request<ShoppingListItemResponse>(`/shopping-lists/${listId}/items`, req)

export const getShoppingList = (listId: number) =>
  request<ShoppingListDetailResponse>(`/shopping-list/${listId}`)

export const getAllShoppingLists = (page = 0) =>
  request<ShoppingListsResponse>(`/shopping-list-all?page=${page}`)

export const getItems = () => request<ItemResponse[]>('/items')

export const createItem = (req: ItemRequest) => request<ItemResponse>('/items', req)

export const updateItem = (itemId: number, req: ItemRequest) =>
  request<ItemResponse>(`/items/${itemId}`, req, 'PUT')

export const deleteItem = (itemId: number) => request<void>(`/items/${itemId}`, undefined, 'DELETE')

export const getItemLists = (itemId: number) =>
  request<ShoppingListNameResponse[]>(`/items/${itemId}/lists`)

export const getCategories = () => request<CategoryResponse[]>('/categories')

export const createCategory = (req: CategoryRequest) => request<CategoryResponse>('/categories', req)

export const updateCategory = (categoryId: number, req: CategoryRequest) =>
  request<CategoryResponse>(`/categories/${categoryId}`, req, 'PUT')

export const deleteCategory = (categoryId: number) =>
  request<void>(`/categories/${categoryId}`, undefined, 'DELETE')

export const markFavorite = (listId: number) =>
  request<ShoppingListResponse>(`/shopping-lists/${listId}/favorite`, undefined, 'PUT')

export const getFavoriteList = () => request<ShoppingListDetailResponse>('/shopping-lists/favorite')
