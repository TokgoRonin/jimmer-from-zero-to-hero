-- ---------------------------------------------------------------------------------------------------------------------
-- Demonstration naming strategy, in order to avoid the old table affecting the presentation effect, delete all the old tables first
-- ---------------------------------------------------------------------------------------------------------------------
drop table if exists public.t_book_store cascade;;
drop table if exists public.t_book cascade;;
drop table if exists public.t_author cascade;;
drop table if exists public.t_tree_node cascade;;
drop table if exists public.t_book_author_mapping cascade;;

-- ---------------------------------------------------------------------------------------------------------------------
-- Create new tables
-- ---------------------------------------------------------------------------------------------------------------------
drop table if exists public.book_store cascade;;
create table if not exists public.book_store
(
    id            serial primary key,
    name          text      not null,
    website       text,
    created_time  timestamp not null default current_timestamp,
    modified_time timestamp not null default current_timestamp
);;
alter table public.book_store
    add constraint business_key_book_store unique (name);;

drop table if exists public.book cascade;;
create table if not exists public.book
(
    id            serial primary key,
    name          text           not null,
    edition       integer        not null,
    price         numeric(10, 2) not null,
    store_id      int            not null,
    tenant        text           not null default 'a',
    created_time  timestamp      not null default current_timestamp,
    modified_time timestamp      not null default current_timestamp
);;
alter table public.book
    add constraint business_key_book unique (name, edition);;
alter table public.book
    add constraint fk_book_to_book_store foreign key (store_id) references book_store (id);;

drop table if exists public.author cascade;;
create table if not exists public.author
(
    id            serial primary key,
    first_name    text      not null,
    last_name     text      not null,
    gender        text      not null,
    created_time  timestamp not null default current_timestamp,
    modified_time timestamp not null default current_timestamp
);;
alter table public.author
    add constraint business_key_author unique (first_name, last_name);;
alter table public.author
    add constraint ck_author_gender check ( gender in ('M', 'F') );;

drop table if exists public.book_author_mapping cascade;;
create table if not exists public.book_author_mapping
(
    book_id   int not null,
    author_id int not null
);;
alter table public.book_author_mapping
    add constraint pk_book_author_mapping primary key (book_id, author_id);;
alter table public.book_author_mapping
    add constraint fk_book_author_mapping_to_book foreign key (book_id) references book (id) on delete cascade;;
alter table public.book_author_mapping
    add constraint fk_book_author_mapping_to_author foreign key (author_id) references author (id) on delete cascade;;

drop table if exists public.tree_node cascade;;
create table if not exists public.tree_node
(
    node_id       bigserial primary key,
    name          text      not null,
    parent_id     bigint,
    created_time  timestamp not null default current_timestamp,
    modified_time timestamp not null default current_timestamp
);;
alter table public.tree_node
    add constraint business_key_tree_node unique nulls not distinct (parent_id, name);;
alter table public.tree_node
    add constraint fk_tree_node_to_parent foreign key (parent_id) references tree_node (node_id);;

CREATE OR REPLACE FUNCTION concatenation_string_contains(
    self TEXT,
    id BIGINT
) RETURNS BOOLEAN AS
$$
BEGIN
    IF self IS NULL THEN
        RETURN FALSE;
    END IF;

    RETURN self ~ CONCAT('(^|\,)\s*', id, '\s*(\,|$)');
END;
$$ LANGUAGE plpgsql;

ALTER TABLE public.book
    ADD COLUMN author_ids TEXT NOT NULL DEFAULT '';;
