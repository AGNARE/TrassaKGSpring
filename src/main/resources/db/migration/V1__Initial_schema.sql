-- Create sequence for users table if not exists
CREATE SEQUENCE IF NOT EXISTS users_id_seq;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY DEFAULT nextval('users_id_seq'),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    phone_number VARCHAR(255),
    role VARCHAR(50) NOT NULL
);

-- Create sequence for trips table if not exists
CREATE SEQUENCE IF NOT EXISTS trips_id_seq;

-- Create trips table
CREATE TABLE IF NOT EXISTS trips (
    id BIGINT PRIMARY KEY DEFAULT nextval('trips_id_seq'),
    driver_id BIGINT NOT NULL,
    from_location VARCHAR(255) NOT NULL,
    to_location VARCHAR(255) NOT NULL,
    departure_time TIMESTAMP NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    available_seats INTEGER NOT NULL,
    description VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    CONSTRAINT fk_trips_driver FOREIGN KEY (driver_id) REFERENCES users(id)
);
