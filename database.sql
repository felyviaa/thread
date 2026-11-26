CREATE DATABASE blacksmith_workshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE blacksmith_workshop;

CREATE TABLE materials (
    material_id INT AUTO_INCREMENT PRIMARY KEY,
    material_name VARCHAR(100) NOT NULL UNIQUE,
    quantity INT NOT NULL DEFAULT 0,
    CHECK (quantity >= 0)
);

CREATE TABLE recipes (
    recipe_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    output_quantity INT NOT NULL DEFAULT 1,
    CHECK (output_quantity > 0)
);

CREATE TABLE recipe_materials (
    recipe_id INT NOT NULL,
    material_id INT NOT NULL,
    required_quantity INT NOT NULL,
    PRIMARY KEY (recipe_id, material_id),
    FOREIGN KEY (recipe_id) REFERENCES recipes(recipe_id)
        ON DELETE CASCADE,
    FOREIGN KEY (material_id) REFERENCES materials(material_id),
    CHECK (required_quantity > 0)
);

CREATE TABLE player_inventory (
    inventory_id INT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL UNIQUE,
    quantity INT NOT NULL DEFAULT 0,
    CHECK (quantity >= 0)
);

CREATE TABLE crafting_history (
    history_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_name VARCHAR(100) NOT NULL,
    crafted_quantity INT NOT NULL,
    crafted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO materials (material_name, quantity) VALUES
('Iron Ore', 12),
('Fire Gem', 4),
('Wood', 10),
('Silver Ore', 8),
('Crystal Shard', 5)
ON DUPLICATE KEY UPDATE quantity = VALUES(quantity);

INSERT INTO recipes (item_name, description, output_quantity) VALUES
('Dragon Sword', 'Pedang legendaris hasil tempa material langka.', 1),
('Wooden Shield', 'Perisai sederhana dari kayu.', 1),
('Crystal Staff', 'Tongkat sihir dari kristal dan perak.', 1)
ON DUPLICATE KEY UPDATE
description = VALUES(description),
output_quantity = VALUES(output_quantity);

INSERT INTO recipe_materials (recipe_id, material_id, required_quantity)
SELECT r.recipe_id, m.material_id, x.required_quantity
FROM (
    SELECT 'Dragon Sword' AS item_name, 'Iron Ore' AS material_name, 3 AS required_quantity
    UNION ALL SELECT 'Dragon Sword', 'Fire Gem', 1
    UNION ALL SELECT 'Wooden Shield', 'Wood', 4
    UNION ALL SELECT 'Wooden Shield', 'Iron Ore', 1
    UNION ALL SELECT 'Crystal Staff', 'Silver Ore', 2
    UNION ALL SELECT 'Crystal Staff', 'Crystal Shard', 2
) x
JOIN recipes r ON r.item_name = x.item_name
JOIN materials m ON m.material_name = x.material_name
ON DUPLICATE KEY UPDATE required_quantity = VALUES(required_quantity);
