-- Create table for risk indicators (ElementCollection)
CREATE TABLE IF NOT EXISTS building_risk_indicator (
                                                       building_id BIGINT NOT NULL,
                                                       risk_indicator VARCHAR(50) NOT NULL,
    CONSTRAINT fk_bri_building FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE,
    CONSTRAINT pk_building_risk PRIMARY KEY (building_id, risk_indicator)
    );

ALTER TABLE building DROP COLUMN IF EXISTS flood_zone;
ALTER TABLE building DROP COLUMN IF EXISTS earthquake_zone;
