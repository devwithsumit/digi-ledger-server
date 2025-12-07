-- Owner (landlord / user)
CREATE TABLE IF NOT EXISTS owner (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  email VARCHAR(200) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  phone VARCHAR(30),
  electricity_rate NUMERIC(8,2) DEFAULT 10.00,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);

-- Room
CREATE TABLE IF NOT EXISTS room (
  id BIGSERIAL PRIMARY KEY,
  owner_id BIGINT NOT NULL REFERENCES owner(id) ON DELETE CASCADE,
  room_number VARCHAR(50) NOT NULL,
  room_type VARCHAR(50),
  is_active BOOLEAN DEFAULT TRUE,
  UNIQUE(owner_id, room_number)
);
CREATE INDEX idx_room_owner ON room(owner_id);

-- OccupancyRecord (tenant history per room)
CREATE TABLE IF NOT EXISTS occupancy_record (
  id BIGSERIAL PRIMARY KEY,
  room_id BIGINT NOT NULL REFERENCES room(id) ON DELETE CASCADE,
  tenant_name VARCHAR(200) NOT NULL,
  phone VARCHAR(30),
  people_count SMALLINT DEFAULT 1,
  rent_amount NUMERIC(12,2) NOT NULL,   -- snapshot per occupancy
  start_date DATE NOT NULL,
  end_date DATE,                         -- nullable => active
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now()
);
CREATE INDEX idx_occupancy_room ON occupancy_record(room_id);
CREATE INDEX idx_occupancy_active ON occupancy_record(room_id, start_date, end_date);

-- MonthlyRecord (one per room per month)
CREATE TABLE IF NOT EXISTS monthly_record (
  id BIGSERIAL PRIMARY KEY,
  room_id BIGINT NOT NULL REFERENCES room(id) ON DELETE CASCADE,
  year SMALLINT NOT NULL,
  month SMALLINT NOT NULL, -- 1..12
  current_unit INTEGER,    -- entered by owner
  electricity_rate NUMERIC(8,2), -- snapshot from Owner at creation time
  rent_snapshot NUMERIC(12,2),   -- snapshot from OccupancyRecord when created
  rent_status VARCHAR(20) DEFAULT 'UNPAID',        -- PAID / UNPAID
  electricity_status VARCHAR(20) DEFAULT 'UNPAID',
  notes TEXT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT now(),
  UNIQUE (room_id, year, month)
);
CREATE INDEX idx_monthly_room ON monthly_record(room_id);
CREATE INDEX idx_monthly_room_year_month ON monthly_record(room_id, year, month);
