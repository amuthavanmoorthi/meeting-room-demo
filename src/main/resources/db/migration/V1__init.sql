CREATE TABLE rooms (
                       id BIGSERIAL PRIMARY KEY,
                       name VARCHAR(100) NOT NULL UNIQUE,
                       capacity INT NOT NULL,
                       location VARCHAR(120),
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       username VARCHAR(80) NOT NULL UNIQUE,
                       email VARCHAR(160) NOT NULL UNIQUE,
                       role VARCHAR(20) NOT NULL DEFAULT 'USER',
                       created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE reservations (
                              id BIGSERIAL PRIMARY KEY,
                              room_id BIGINT NOT NULL REFERENCES rooms(id) ON DELETE CASCADE,
                              user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                              start_time TIMESTAMPTZ NOT NULL,
                              end_time TIMESTAMPTZ NOT NULL,
                              status VARCHAR(20) NOT NULL DEFAULT 'processing',
                              created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
                              CONSTRAINT chk_time CHECK (end_time > start_time)
);

CREATE INDEX idx_res_room_time ON reservations(room_id, start_time, end_time);
CREATE INDEX idx_res_status_time ON reservations(status, start_time);
