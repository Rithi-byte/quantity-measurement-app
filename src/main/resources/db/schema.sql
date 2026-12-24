-- Runs every time the application starts, so everything uses IF NOT EXISTS.

CREATE TABLE IF NOT EXISTS quantity_measurement_entity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    this_value DOUBLE PRECISION,
    this_unit VARCHAR(50),
    this_measurement_type VARCHAR(50),
    that_value DOUBLE PRECISION,
    that_unit VARCHAR(50),
    that_measurement_type VARCHAR(50),
    operation VARCHAR(20) NOT NULL,
    result_value DOUBLE PRECISION,
    result_unit VARCHAR(50),
    result_measurement_type VARCHAR(50),
    result_string VARCHAR(50),
    is_error BOOLEAN NOT NULL,
    error_message VARCHAR(500),
    created_at TIMESTAMP(6) NOT NULL
);

-- the audit trail: when each measurement was saved and whether it worked
CREATE TABLE IF NOT EXISTS quantity_measurement_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    operation VARCHAR(20) NOT NULL,
    status VARCHAR(10) NOT NULL,
    recorded_at TIMESTAMP(6) NOT NULL,
    FOREIGN KEY (entity_id) REFERENCES quantity_measurement_entity (id) ON DELETE CASCADE
);

-- MySQL has no IF NOT EXISTS for indexes, so create these by hand there
CREATE INDEX IF NOT EXISTS idx_measurement_operation ON quantity_measurement_entity (operation);
CREATE INDEX IF NOT EXISTS idx_measurement_type ON quantity_measurement_entity (this_measurement_type);
CREATE INDEX IF NOT EXISTS idx_measurement_created_at ON quantity_measurement_entity (created_at);
