// Mirrors backend/.../model records.

export interface CreateShoppingListRequest {
  name: string
  description?: string | null
}

export interface AddItemRequest {
  itemId: number
  quantity?: number | null
}

export interface CategoryRequest {
  name: string
}

export interface CategoryResponse {
  id: number
  name: string
  userCreated: boolean
}

export interface ItemRequest {
  name: string
  price: number
  description?: string | null
  categoryId: number
}

export interface ShoppingListNameResponse {
  id: number
  name: string
}

export interface ShoppingListResponse {
  id: number
  name: string
  description: string | null
  active: boolean
  favorite: boolean
  itemCount: number
  totalPrice: number
}

export interface ShoppingListsResponse {
  shoppingLists: ShoppingListResponse[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface ShoppingListItemResponse {
  itemId: number
  name: string
  price: number
  quantity: number
  checked: boolean
  category: CategoryResponse
}

export interface ShoppingListDetailResponse {
  id: number
  name: string
  description: string | null
  active: boolean
  favorite: boolean
  itemCount: number
  totalPrice: number
  items: ShoppingListItemResponse[]
}

export interface ItemResponse {
  id: number
  name: string
  price: number
  description: string | null
  category: CategoryResponse
  userCreated: boolean
}
