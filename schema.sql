-- Forever Home - Pet Adoption Management System

PRAGMA foreign_keys = ON;

-- 1. Pets Table
CREATE TABLE IF NOT EXISTS pets (
    pet_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    animal_type TEXT NOT NULL,
    breed TEXT NOT NULL,
    age INTEGER NOT NULL,
    gender TEXT NOT NULL,
    status TEXT NOT NULL
);

-- 2. Pet Photographs Table
CREATE TABLE IF NOT EXISTS pet_photos (
    pet_id INTEGER PRIMARY KEY,
    photo BLOB NOT NULL,
    FOREIGN KEY (pet_id)
        REFERENCES pets(pet_id) ON DELETE CASCADE
);

-- 3. Adopters Table
CREATE TABLE IF NOT EXISTS adopters (
    adopter_id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    phone TEXT NOT NULL,
    address TEXT NOT NULL
);

-- 4. Adoptions Table
CREATE TABLE IF NOT EXISTS adoptions (
    adoption_id INTEGER PRIMARY KEY AUTOINCREMENT,
    pet_id INTEGER NOT NULL UNIQUE,
    adopter_id INTEGER NOT NULL,
    adopted_on TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pets(pet_id),
    FOREIGN KEY (adopter_id) REFERENCES adopters(adopter_id)
);

-- 5. Trigger to protect approved adoptions
CREATE TRIGGER IF NOT EXISTS protect_adopted_status
BEFORE UPDATE OF status ON pets
WHEN NEW.status <> 'Adopted'
AND EXISTS (
    SELECT 1 FROM adoptions
    WHERE pet_id = OLD.pet_id
)
BEGIN
    SELECT RAISE(ABORT, 'Pet has an approved adoption');
END;