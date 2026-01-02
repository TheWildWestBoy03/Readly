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
    genres text[],
    cover varchar(50) not null
);