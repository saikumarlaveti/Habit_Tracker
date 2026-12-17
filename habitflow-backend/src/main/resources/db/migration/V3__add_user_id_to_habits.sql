
ALTER TABLE habits
ADD COLUMN user_id BIGINT NULL;

ALTER TABLE habits
ADD CONSTRAINT fk_habit_user
FOREIGN KEY (user_id)
REFERENCES users(id);
