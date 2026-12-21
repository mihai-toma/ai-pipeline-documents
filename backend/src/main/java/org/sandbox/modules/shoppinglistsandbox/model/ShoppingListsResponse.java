package org.sandbox.modules.shoppinglistsandbox.model;

import java.util.List;

public record ShoppingListsResponse(List<ShoppingListResponse> shoppingLists, int page, int size,
                                    long totalElements, int totalPages) {
}
