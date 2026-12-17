-- V2: Add category column to habits table
ALTER TABLE habits
ADD COLUMN category VARCHAR(100) NULL;
