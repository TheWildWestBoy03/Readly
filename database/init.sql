drop table if exists books cascade;
drop table if exists users cascade;
drop table if exists reviews cascade;

create table books (
    id serial primary key,
    title text not null,
    publish_year integer,
    author text not null,
    genre text not null,
    cover text not null,
    stock integer not null,
    price numeric not null
);

ALTER TABLE books DROP CONSTRAINT books_cover_key;
ALTER TABLE books ADD COLUMN genre TEXT;

create table users (
    id serial primary key,
    keycloak_id text not null,
    username varchar(50) not null,
    email varchar(50) not null,
    preferred_username varchar(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

create table reviews (
    id serial primary key,
    title varchar(50) not null,
    body varchar(500) not null,
    rating integer check (rating < 11),
    user_id integer not null references users(id),
    book_id integer not null references books(id)
);