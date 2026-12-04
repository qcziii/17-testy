create table if not exists rental (
    id          bigint generated always as identity primary key,
    equipment   varchar(64)  not null,
    customer    varchar(100) not null,
    rented_on   date         not null,
    due_on      date         not null,
    price       bigint       not null,
    returned_on date
);
