-- Create chat_rooms table
CREATE SEQUENCE IF NOT EXISTS chat_rooms_id_seq;

CREATE TABLE chat_rooms (
    id BIGINT PRIMARY KEY DEFAULT nextval('chat_rooms_id_seq'),
    user1_id BIGINT NOT NULL,
    user2_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_chat_rooms_user1 FOREIGN KEY (user1_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_rooms_user2 FOREIGN KEY (user2_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uc_chat_room_users UNIQUE (user1_id, user2_id)
);

-- Create chat_messages table
CREATE SEQUENCE IF NOT EXISTS chat_messages_id_seq;

CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY DEFAULT nextval('chat_messages_id_seq'),
    chat_room_id BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_chat_messages_chat_room FOREIGN KEY (chat_room_id) REFERENCES chat_rooms(id) ON DELETE CASCADE,
    CONSTRAINT fk_chat_messages_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE
);
