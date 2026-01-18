ALTER TABLE users
    ADD COLUMN job_number VARCHAR(50),
  ADD COLUMN phone VARCHAR(50);

ALTER TABLE reservations
    ADD COLUMN participant_groups VARCHAR(255),
  ADD COLUMN meeting_purpose VARCHAR(255),
  ADD COLUMN attendee_count INT;
