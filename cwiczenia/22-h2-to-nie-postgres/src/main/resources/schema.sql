-- PostgreSQL
create table if not exists loyalty_points (
    customer varchar(64) primary key,
    points   integer     not null
);
