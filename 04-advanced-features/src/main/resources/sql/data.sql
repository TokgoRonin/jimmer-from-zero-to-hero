insert into public.book_store(id, name, created_time, modified_time)
values (1, 'O''REILLY', current_timestamp, current_timestamp),
       (2, 'MANNING', current_timestamp, current_timestamp),
       (3, 'Wrox', current_timestamp, current_timestamp);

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

insert into public.tree_node(node_id, name, parent_id, created_time, modified_time)
values (1, 'Home', null, current_timestamp, current_timestamp),
       (2, 'Food', 1, current_timestamp, current_timestamp),
       (3, 'Drinks', 2, current_timestamp, current_timestamp),
       (4, 'Coca Cola', 3, current_timestamp, current_timestamp),
       (5, 'Fanta', 3, current_timestamp, current_timestamp),
       (6, 'Bread', 2, current_timestamp, current_timestamp),
       (7, 'Baguette', 6, current_timestamp, current_timestamp),
       (8, 'Ciabatta', 6, current_timestamp, current_timestamp),
       (9, 'Clothing', 1, current_timestamp, current_timestamp),
       (10, 'Woman', 9, current_timestamp, current_timestamp),
       (11, 'Casual wear', 10, current_timestamp, current_timestamp),
       (12, 'Dress', 11, current_timestamp, current_timestamp),
       (13, 'Miniskirt', 11, current_timestamp, current_timestamp),
       (14, 'Jeans', 11, current_timestamp, current_timestamp),
       (15, 'Formal wear', 10, current_timestamp, current_timestamp),
       (16, 'Suit', 15, current_timestamp, current_timestamp),
       (17, 'Shirt', 15, current_timestamp, current_timestamp),
       (18, 'Man', 9, current_timestamp, current_timestamp),
       (19, 'Casual wear', 18, current_timestamp, current_timestamp),
       (20, 'Jacket', 19, current_timestamp, current_timestamp),
       (21, 'Jeans', 19, current_timestamp, current_timestamp),
       (22, 'Formal wear', 18, current_timestamp, current_timestamp),
       (23, 'Suit', 22, current_timestamp, current_timestamp),
       (24, 'Shirt', 22, current_timestamp, current_timestamp);

-- In the PostgreSQL database, if the ID has been specified when inserting data,
-- PostgreSQL will not automatically update the sequence value, so use the following SQL to update the sequence value.
SELECT setval(pg_get_serial_sequence('book', 'id'), (SELECT MAX(id) FROM book));
SELECT setval(pg_get_serial_sequence('author', 'id'), (SELECT MAX(id) FROM author));
SELECT setval(pg_get_serial_sequence('book_store', 'id'), (SELECT MAX(id) FROM book_store));
SELECT setval(pg_get_serial_sequence('tree_node', 'node_id'), (SELECT MAX(node_id) FROM tree_node));

insert into public.student(id, name)
values (1, 'John'),
       (2, 'Jane'),
       (3, 'Jack'),
       (4, 'Jill'),
       (5, 'Joe');
insert into public.course(id, name, academic_credit)
values (1, 'Math', 100),
       (2, 'English', 100),
       (3, 'History', 100),
       (4, 'Science', 100),
       (5, 'Art', 100);
insert into public.learning_link(student_id, course_id, score)
values (1, 1, 100),
       (1, 2, 90),
       (1, 3, 80),
       (1, 4, 70),
       (1, 5, 60),
       (2, 1, 90),
       (2, 2, 80),
       (2, 3, 70),
       (2, 4, 60),
       (2, 5, 100),
       (3, 1, 80),
       (3, 2, 70),
       (3, 3, 60),
       (3, 4, 100),
       (3, 5, 90),
       (4, 1, 70),
       (4, 2, 60),
       (4, 3, 100),
       (4, 4, 90),
       (4, 5, 80),
       (5, 1, 60),
       (5, 2, 100),
       (5, 3, 90),
       (5, 4, 80),
       (5, 5, 70);

SELECT setval(pg_get_serial_sequence('student', 'id'), (SELECT MAX(id) FROM public.student));
SELECT setval(pg_get_serial_sequence('course', 'id'), (SELECT MAX(id) FROM public.course));
SELECT setval(pg_get_serial_sequence('learning_link', 'id'), (SELECT MAX(id) FROM public.learning_link));
