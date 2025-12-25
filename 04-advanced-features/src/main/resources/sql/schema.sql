-- ---------------------------------------------------------------------------------------------------------------------
-- Demonstration naming strategy, in order to avoid the old table affecting the presentation effect, delete all the old tables first
-- ---------------------------------------------------------------------------------------------------------------------
drop table if exists public.t_book_store cascade;
drop table if exists public.t_book cascade;
drop table if exists public.t_author cascade;
drop table if exists public.t_tree_node cascade;
drop table if exists public.t_book_author_mapping cascade;

-- ---------------------------------------------------------------------------------------------------------------------
-- Create new tables
-- ---------------------------------------------------------------------------------------------------------------------
drop table if exists public.book_store cascade;
create table if not exists public.book_store
(
    id            serial primary key,
    name          text      not null,
    website       text,
    created_time  timestamp not null default current_timestamp,
    modified_time timestamp not null default current_timestamp
);
alter table public.book_store
    add constraint business_key_book_store unique (name);

drop table if exists public.book cascade;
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
);
alter table public.book
    add constraint business_key_book unique (name, edition);
alter table public.book
    add constraint fk_book_to_book_store foreign key (store_id) references book_store (id);

drop table if exists public.author cascade;
create table if not exists public.author
(
    id            serial primary key,
    first_name    text      not null,
    last_name     text      not null,
    gender        text      not null,
    created_time  timestamp not null default current_timestamp,
    modified_time timestamp not null default current_timestamp
);
alter table public.author
    add constraint business_key_author unique (first_name, last_name);
alter table public.author
    add constraint ck_author_gender check ( gender in ('M', 'F') );

drop table if exists public.book_author_mapping cascade;
create table if not exists public.book_author_mapping
(
    book_id   int not null,
    author_id int not null
);
alter table public.book_author_mapping
    add constraint pk_book_author_mapping primary key (book_id, author_id);
alter table public.book_author_mapping
    add constraint fk_book_author_mapping_to_book foreign key (book_id) references book (id) on delete cascade;
alter table public.book_author_mapping
    add constraint fk_book_author_mapping_to_author foreign key (author_id) references author (id) on delete cascade;

drop table if exists public.tree_node cascade;
create table if not exists public.tree_node
(
    node_id       bigserial primary key,
    name          text      not null,
    parent_id     bigint,
    created_time  timestamp not null default current_timestamp,
    modified_time timestamp not null default current_timestamp
);
alter table public.tree_node
    add constraint business_key_tree_node unique nulls not distinct (parent_id, name);
alter table public.tree_node
    add constraint fk_tree_node_to_parent foreign key (parent_id) references tree_node (node_id);
alter table public.tree_node
    add column if not exists description jsonb default '{}'::jsonb;

drop table if exists public.student cascade;
create table if not exists public.student
(
    id   serial primary key,
    name text not null
);
alter table public.student
    add constraint business_key_student unique (name);

drop table if exists public.course cascade;
create table if not exists public.course
(
    id              serial primary key,
    name            text not null,
    academic_credit int  not null
);
alter table public.course
    add constraint business_key_course unique (name);

drop table if exists public.learning_link cascade;
create table if not exists public.learning_link
(
    id         serial primary key,
    student_id int not null,
    course_id  int not null,
    score      int null
);
alter table public.learning_link
    add constraint business_key_learning_link unique (student_id, course_id);
alter table public.learning_link
    add constraint fk_learning_link__student foreign key (student_id) references public.student (id);
alter table public.learning_link
    add constraint fk_learning_link__course foreign key (course_id) references course (id);
