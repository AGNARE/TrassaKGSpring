-- Create user_profiles table
CREATE TABLE user_profiles (
    id BIGINT PRIMARY KEY,
    bio TEXT,
    driver_rating DOUBLE PRECISION,
    passenger_rating DOUBLE PRECISION,
    completed_trips_as_driver INT DEFAULT 0,
    completed_trips_as_passenger INT DEFAULT 0,
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create vehicles table
CREATE SEQUENCE IF NOT EXISTS vehicles_id_seq;

CREATE TABLE vehicles (
    id BIGINT PRIMARY KEY DEFAULT nextval('vehicles_id_seq'),
    owner_id BIGINT NOT NULL,
    make VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    year INT NOT NULL,
    color VARCHAR(100),
    license_plate VARCHAR(255) UNIQUE NOT NULL,
    CONSTRAINT fk_vehicles_owner FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);
