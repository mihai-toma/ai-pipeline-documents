INSERT INTO shopping_list (name, description, active) VALUES
('Grandma''s list', 'Weekly shop for Grandma', TRUE),
('Mother', 'Things Mother asked for', TRUE),
('Lidl', 'Pasta night and coffee', TRUE),
('Kaufland', 'Sunday dinner', TRUE),
('Aldi', NULL, TRUE);

INSERT INTO category (name) VALUES
('Dairy & eggs'),
('Bakery'),
('Fruit & vegetables'),
('Meat'),
('Pantry'),
('Drinks'),
('Other');

INSERT INTO item (name, price, description, category_id) VALUES
('Whole milk 1L', 1.29, 'Fresh whole milk', (SELECT id FROM category WHERE name = 'Dairy & eggs')),
('White bread', 1.99, 'Sliced loaf', (SELECT id FROM category WHERE name = 'Bakery')),
('Eggs (12)', 3.49, 'Free range', (SELECT id FROM category WHERE name = 'Dairy & eggs')),
('Cheddar cheese', 4.75, NULL, (SELECT id FROM category WHERE name = 'Dairy & eggs')),
('Apples 1kg', 2.99, 'Red apples', (SELECT id FROM category WHERE name = 'Fruit & vegetables')),
('Bananas 1kg', 1.89, NULL, (SELECT id FROM category WHERE name = 'Fruit & vegetables')),
('Chicken breast 500g', 5.99, 'Skinless', (SELECT id FROM category WHERE name = 'Meat')),
('Basmati rice 1kg', 3.25, NULL, (SELECT id FROM category WHERE name = 'Pantry')),
('Spaghetti 500g', 1.45, 'Durum wheat', (SELECT id FROM category WHERE name = 'Pantry')),
('Tomatoes 1kg', 3.10, NULL, (SELECT id FROM category WHERE name = 'Fruit & vegetables')),
('Ground coffee 250g', 4.99, 'Medium roast', (SELECT id FROM category WHERE name = 'Drinks')),
('Green tea (20 bags)', 2.60, NULL, (SELECT id FROM category WHERE name = 'Drinks')),
('Butter 250g', 2.89, 'Salted', (SELECT id FROM category WHERE name = 'Dairy & eggs')),
('Natural yogurt 500g', 1.35, NULL, (SELECT id FROM category WHERE name = 'Dairy & eggs')),
('Onions 1kg', 1.20, 'Yellow onions', (SELECT id FROM category WHERE name = 'Fruit & vegetables')),
('Potatoes 2kg', 2.49, NULL, (SELECT id FROM category WHERE name = 'Fruit & vegetables')),
('Orange juice 1L', 2.15, 'No added sugar', (SELECT id FROM category WHERE name = 'Drinks')),
('Corn flakes 500g', 3.79, NULL, (SELECT id FROM category WHERE name = 'Pantry')),
('Olive oil 500ml', 6.95, 'Extra virgin', (SELECT id FROM category WHERE name = 'Pantry')),
('Dark chocolate 100g', 1.99, 'Seventy percent cocoa', (SELECT id FROM category WHERE name = 'Pantry'));

INSERT INTO shopping_list_item (shopping_list_id, item_id, quantity, checked) VALUES
((SELECT id FROM shopping_list WHERE name = 'Grandma''s list'), (SELECT id FROM item WHERE name = 'Whole milk 1L'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Grandma''s list'), (SELECT id FROM item WHERE name = 'White bread'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Grandma''s list'), (SELECT id FROM item WHERE name = 'Eggs (12)'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Grandma''s list'), (SELECT id FROM item WHERE name = 'Butter 250g'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Grandma''s list'), (SELECT id FROM item WHERE name = 'Apples 1kg'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Mother'), (SELECT id FROM item WHERE name = 'Green tea (20 bags)'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Mother'), (SELECT id FROM item WHERE name = 'Dark chocolate 100g'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Mother'), (SELECT id FROM item WHERE name = 'Natural yogurt 500g'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Mother'), (SELECT id FROM item WHERE name = 'Orange juice 1L'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Lidl'), (SELECT id FROM item WHERE name = 'Spaghetti 500g'), 3, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Lidl'), (SELECT id FROM item WHERE name = 'Tomatoes 1kg'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Lidl'), (SELECT id FROM item WHERE name = 'Ground coffee 250g'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Lidl'), (SELECT id FROM item WHERE name = 'Olive oil 500ml'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Kaufland'), (SELECT id FROM item WHERE name = 'Chicken breast 500g'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Kaufland'), (SELECT id FROM item WHERE name = 'Basmati rice 1kg'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Kaufland'), (SELECT id FROM item WHERE name = 'Onions 1kg'), 2, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Kaufland'), (SELECT id FROM item WHERE name = 'Potatoes 2kg'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Aldi'), (SELECT id FROM item WHERE name = 'Cheddar cheese'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Aldi'), (SELECT id FROM item WHERE name = 'Corn flakes 500g'), 1, FALSE),
((SELECT id FROM shopping_list WHERE name = 'Aldi'), (SELECT id FROM item WHERE name = 'Bananas 1kg'), 2, FALSE);
