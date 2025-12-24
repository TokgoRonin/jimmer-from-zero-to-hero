insert into public.book_store(id, name, created_time, modified_time)
values (1, 'O''REILLY', current_timestamp, current_timestamp),
       (2, 'MANNING', current_timestamp, current_timestamp);

insert into public.book(id, name, edition, price, store_id, tenant, created_time, modified_time)
values (1, 'Learning GraphQL', 1, 50, 1, 'a', current_timestamp, current_timestamp),
       (2, 'Learning GraphQL', 2, 55, 1, 'b', current_timestamp, current_timestamp),
       (3, 'Learning GraphQL', 3, 51, 1, 'a', current_timestamp, current_timestamp),

       (4, 'Effective TypeScript', 1, 73, 1, 'b', current_timestamp, current_timestamp),
       (5, 'Effective TypeScript', 2, 69, 1, 'a', current_timestamp, current_timestamp),
       (6, 'Effective TypeScript', 3, 88, 1, 'b', current_timestamp, current_timestamp),

       (7, 'Programming TypeScript', 1, 47.5, 1, 'a', current_timestamp, current_timestamp),
       (8, 'Programming TypeScript', 2, 45, 1, 'b', current_timestamp, current_timestamp),
       (9, 'Programming TypeScript', 3, 48, 1, 'a', current_timestamp, current_timestamp),

       (10, 'GraphQL in Action', 1, 80, 2, 'b', current_timestamp, current_timestamp),
       (11, 'GraphQL in Action', 2, 81, 2, 'a', current_timestamp, current_timestamp),
       (12, 'GraphQL in Action', 3, 80, 2, 'b', current_timestamp, current_timestamp);

insert into public.author(id, first_name, last_name, gender, created_time, modified_time)
values (1, 'Eve', 'Procello', 'F', current_timestamp, current_timestamp),
       (2, 'Alex', 'Banks', 'M', current_timestamp, current_timestamp),
       (3, 'Dan', 'Vanderkam', 'M', current_timestamp, current_timestamp),
       (4, 'Boris', 'Cherny', 'M', current_timestamp, current_timestamp),
       (5, 'Samer', 'Buna', 'M', current_timestamp, current_timestamp);

insert into public.book_author_mapping(book_id, author_id)
values (1, 1),
       (2, 1),
       (3, 1),

       (1, 2),
       (2, 2),
       (3, 2),

       (4, 3),
       (5, 3),
       (6, 3),

       (7, 4),
       (8, 4),
       (9, 4),

       (10, 5),
       (11, 5),
       (12, 5);

INSERT INTO public.tree_node (node_id, name, parent_id, description)
VALUES
    -- Home
    (1, 'Home', NULL, '{"type": "root", "tags": ["root", "main"], "icon": "home", "color": "#2E86AB"}'),

    -- Food
    (2, 'Food', 1,
     '{"type": "category", "tags": ["food", "edible", "consumable"], "icon": "utensils", "status": "active"}'),
    (3, 'Drinks', 2,
     '{"type": "subcategory", "tags": ["beverage", "liquid", "drinkable"], "icon": "glass-water", "color": "#1B998B"}'),
    (4, 'Coca Cola', 3,
     '{"type": "product", "tags": ["cola", "carbonated", "brand"], "brand": "Coca Cola", "price": 3.50}'),
    (5, 'Fanta', 3, '{"type": "product", "tags": ["fruit", "carbonated", "orange"], "brand": "Fanta", "price": 3.50}'),
    (6, 'Bread', 2,
     '{"type": "subcategory", "tags": ["bakery", "wheat", "baked"], "icon": "bread-slice", "color": "#D4A373"}'),
    (7, 'Baguette', 6,
     '{"type": "product", "tags": ["french", "crusty", "traditional"], "origin": "France", "price": 4.50}'),
    (8, 'Ciabatta', 6, '{"type": "product", "tags": ["italian", "airy", "soft"], "origin": "Italy", "price": 5.00}'),

    -- Clothing
    (9, 'Clothing', 1,
     '{"type": "category", "tags": ["apparel", "fashion", "wearable"], "icon": "shirt", "status": "active"}'),

    -- Woman
    (10, 'Woman', 9,
     '{"type": "subcategory", "tags": ["women", "ladies", "feminine"], "icon": "female", "target_gender": "female"}'),
    (11, 'Casual wear', 10,
     '{"type": "group", "tags": ["casual", "relaxed", "everyday"], "style": "casual", "comfort_level": "high"}'),
    (12, 'Dress', 11,
     '{"type": "product", "tags": ["dress", "elegant", "feminine"], "brand": "Fashion Plus", "price": 49.99}'),
    (13, 'Miniskirt', 11,
     '{"type": "product", "tags": ["skirt", "short", "trendy"], "style": "casual", "price": 34.99}'),
    (14, 'Jeans', 11, '{"type": "product", "tags": ["jeans", "denim", "casual"], "brand": "Denim Co", "price": 59.99}'),
    (15, 'Formal wear', 10,
     '{"type": "group", "tags": ["formal", "business", "professional"], "style": "formal", "occasion": "business"}'),
    (16, 'Suit', 15,
     '{"type": "product", "tags": ["suit", "formal", "business"], "brand": "Executive", "price": 299.99}'),
    (17, 'Shirt', 15,
     '{"type": "product", "tags": ["shirt", "formal", "top"], "brand": "Professional Wear", "price": 49.99}'),

    -- Man
    (18, 'Man', 9,
     '{"type": "subcategory", "tags": ["men", "gentlemen", "masculine"], "icon": "male", "target_gender": "male"}'),
    (19, 'Casual wear', 18,
     '{"type": "group", "tags": ["casual", "relaxed", "everyday"], "style": "casual", "comfort_level": "high"}'),
    (20, 'Jacket', 19,
     '{"type": "product", "tags": ["jacket", "outerwear", "casual"], "brand": "Urban Style", "price": 89.99}'),
    (21, 'Jeans', 19, '{"type": "product", "tags": ["jeans", "denim", "casual"], "brand": "Denim Co", "price": 69.99}'),
    (22, 'Formal wear', 18,
     '{"type": "group", "tags": ["formal", "business", "professional"], "style": "formal", "occasion": "business"}'),
    (23, 'Suit', 22,
     '{"type": "product", "tags": ["suit", "formal", "business"], "brand": "Executive", "price": 399.99}'),
    (24, 'Shirt', 22,
     '{"type": "product", "tags": ["shirt", "dress_shirt", "formal"], "brand": "Professional Wear", "price": 79.99}');

-- In the PostgreSQL database, if the ID has been specified when inserting data,
-- PostgreSQL will not automatically update the sequence value, so use the following SQL to update the sequence value.
SELECT setval(pg_get_serial_sequence('book', 'id'), (SELECT MAX(id) FROM book));
SELECT setval(pg_get_serial_sequence('author', 'id'), (SELECT MAX(id) FROM author));
SELECT setval(pg_get_serial_sequence('book_store', 'id'), (SELECT MAX(id) FROM book_store));
SELECT setval(pg_get_serial_sequence('tree_node', 'node_id'), (SELECT MAX(node_id) FROM tree_node));
