-- Create a table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert some data
INSERT INTO users (username, email)
VALUES
    ('alex', 'alex@example.com'),
    ('ana', 'ana@example.com'),
    ('gigel', 'gigel@example.com');

-- Query the table
SELECT * FROM users;

-- Update a record
UPDATE users
SET email = 'alex.new@example.com'
WHERE username = 'alex';

-- Delete a record
DELETE FROM users
WHERE username = 'gigel';
