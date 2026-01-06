-- Create a table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    fullname VARCHAR(100) NOT NULL,
    preferred_username VARCHAR(50) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

create table books (
    id serial primary key,
    title varchar(50) not null,
    publish_year integer not null,
    author varchar(50) not null,
    genre varchar(50),
    cover varchar(50) not null,
    stock integer not null,
    price numeric not null
);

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
    body varchar(50) not null,
    rating integer check (rating < 11),
    user_id integer not null references users(id),
    book_id integer not null references books(id)
)