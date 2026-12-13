CREATE DATABASE IF NOT EXISTS schedule_optimizer;
USE schedule_optimizer;

CREATE TABLE IF NOT EXISTS tasks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    duration INT NOT NULL,
    deadline DATETIME NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    scheduled_start DATETIME NULL,
    scheduled_end DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- If you already created the old table, run this once separately:
-- ALTER TABLE tasks ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
-- ALTER TABLE tasks ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP;

SELECT * FROM tasks;
