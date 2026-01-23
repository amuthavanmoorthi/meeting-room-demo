ALTER TABLE reservations
    ADD COLUMN cancel_reason varchar(255),
ADD COLUMN cancel_remarks varchar(500),
ADD COLUMN cancelled_at timestamptz;
