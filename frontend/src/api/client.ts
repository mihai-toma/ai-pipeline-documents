import type {
  AddItemRequest,
  CreateShoppingListRequest,
  ItemResponse,
  ShoppingListDetailResponse,
  ShoppingListItemResponse,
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
  return response.json() as Promise<T>
}

export const createShoppingList = (req: CreateShoppingListRequest) =>
  request<ShoppingListResponse>('/shopping-lists', req)

export const addItem = (listId: number, req: AddItemRequest) =>
  request<ShoppingListItemResponse>(`/shopping-lists/${listId}/items`, req)

export const getShoppingList = (listId: number) =>
  request<ShoppingListDetailResponse>(`/shopping-list/${listId}`)

export const getAllShoppingLists = (page = 0) =>
  request<ShoppingListsResponse>(`/shopping-list-all?page=${page}`)

export const getItems = () => request<ItemResponse[]>('/items')

export const markFavorite = (listId: number) =>
  request<ShoppingListResponse>(`/shopping-lists/${listId}/favorite`, undefined, 'PUT')

export const getFavoriteList = () => request<ShoppingListDetailResponse>('/shopping-lists/favorite')
