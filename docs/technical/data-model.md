# Data model

```mermaid
erDiagram
    shopping_list ||--o{ shopping_list_item : has
    item ||--o{ shopping_list_item : "is on"
    category ||--o{ item : groups
    shopping_list {
        bigint id PK
        string name
        string description "optional"
        boolean active "default true"
        boolean favorite "default false"
    }
    shopping_list_item {
        bigint id PK
        bigint shopping_list_id FK
        bigint item_id FK
        int quantity "default 1"
        boolean checked "default false"
    }
    item {
        bigint id PK
        string name
        decimal price "10,2"
        string description "optional"
        bigint category_id FK
        boolean user_created "false means default"
    }
    category {
        bigint id PK
        string name
        boolean user_created "false means default"
    }
```

Ids come from the database. Strings are at most 255 characters.

## Where each rule is enforced

| Rule | Database | Service | Request record |
|---|---|---|---|
| One line per item per list | unique constraint | merges quantities | |
| Quantity at least 1 | | | yes |
| Unique item and category names | | yes | |
| One favorite | | yes | |
| Default entries are locked | | yes | |
| Price range and decimals | type only | | yes |

Only what is in the Database column holds if you write to the tables directly. The defaults of `active`, `quantity` and `checked` are set in Java, so an SQL insert must give them a value.

## Database

H2 in memory (`jdbc:h2:mem:shoppinglist`). On each start Hibernate creates the tables from the entities, then `data.sql` fills them. On stop they are dropped. There are no migrations.

## Seed data

| List | Lines | Total |
|---|---|---|
| Grandma's list | 5 | 16.93 |
| Mother | 4 | 11.43 |
| Lidl | 4 | 22.49 |
| Kaufland | 4 | 20.12 |
| Aldi (no description) | 3 | 12.32 |

Plus 20 items and 7 categories: Dairy & eggs, Bakery, Fruit & vegetables, Meat, Pantry, Drinks and Other. The code looks up **Other** by name, so it must stay in `data.sql`.

Next: [Request flows](request-flows.md)
