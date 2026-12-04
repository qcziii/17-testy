-- PostgreSQL
create table if not exists stock (
    sku        varchar(32) primary key,
    quantity   integer     not null check (quantity >= 0),
    updated_at timestamp   not null default now()
);
