
-- 1. App_User (Identity and Auth)
CREATE TABLE IF NOT EXISTS app_user (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(200) NOT NULL,
  email VARCHAR(200) UNIQUE NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL, -- Storing the OWNER/TENANT/ADMIN role here
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);


-- 2. Owner Profile (The landlord profile)
CREATE TABLE IF NOT EXISTS owner (
  -- Uses the same ID as app_user (Shared Primary Key)
  id BIGINT PRIMARY KEY REFERENCES app_user(id) ON DELETE CASCADE, 
  phone VARCHAR(30),
  electricity_rate NUMERIC(8,2) DEFAULT 10.00,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_email ON app_user(email);

-- Note: You might want to remove the 'created_at' here since it exists on app_user

-- 3. Room
CREATE TABLE IF NOT EXISTS room (
  id BIGSERIAL PRIMARY KEY,
  owner_id BIGINT NOT NULL REFERENCES owner(id) ON DELETE CASCADE, -- REFERENCES THE OWNER PROFILE
  room_number VARCHAR(50) NOT NULL,
  room_type VARCHAR(50),
  is_active BOOLEAN DEFAULT TRUE,
  UNIQUE(owner_id, room_number)
);
CREATE INDEX idx_room_owner ON room(owner_id);

-- 4. OccupancyRecord (Tenant History)
CREATE TABLE IF NOT EXISTS occupancy_record (
  id BIGSERIAL PRIMARY KEY,
  room_id BIGINT NOT NULL REFERENCES room(id) ON DELETE CASCADE,
  -- We must now use the tenant's app_user ID or a tenant profile ID if you create one.
  -- Since the schema used tenant_name/phone, we'll assume it's currently simple.
  -- FUTURE IMPROVEMENT: Add tenant_user_id BIGINT REFERENCES app_user(id)
  tenant_name VARCHAR(200) NOT NULL, 
  phone VARCHAR(30),
  people_count INTEGER DEFAULT 1,
  rent_amount NUMERIC(12,2) NOT NULL,
  start_date DATE NOT NULL,
  end_date DATE,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_occupancy_room ON occupancy_record(room_id);
CREATE INDEX idx_occupancy_active ON occupancy_record(room_id, start_date, end_date);

-- 5. MonthlyRecord (one per room per month)
CREATE TABLE IF NOT EXISTS monthly_record (
  id BIGSERIAL PRIMARY KEY,
  room_id BIGINT NOT NULL REFERENCES room(id) ON DELETE CASCADE,
  year INTEGER,
  month INTEGER, -- 1..12
  current_unit INTEGER,    -- entered by owner
  electricity_rate NUMERIC(38,2), -- snapshot from Owner at creation time
  rent_snapshot NUMERIC(12,2),   -- snapshot from OccupancyRecord when created
  rent_status VARCHAR(20) DEFAULT 'UNPAID',        -- PAID / UNPAID
  electricity_status VARCHAR(20) DEFAULT 'UNPAID',
  previous_unit INTEGER,
  electricity_bill NUMERIC(12,2),
  payment_date DATE,
  notes TEXT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
  UNIQUE (room_id, year, month)
);
CREATE INDEX idx_monthly_room ON monthly_record(room_id);
CREATE INDEX idx_monthly_room_year_month ON monthly_record(room_id, year, month);


-- 1. Tenant Profile
CREATE TABLE IF NOT EXISTS tenant (
  id BIGINT PRIMARY KEY REFERENCES app_user(id) ON DELETE CASCADE, -- Shared PK
  phone VARCHAR(30),
  permanent_address TEXT,
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Admin Profile (Optional, mostly for specific admin settings)
CREATE TABLE IF NOT EXISTS admin (
  id BIGINT PRIMARY KEY REFERENCES app_user(id) ON DELETE CASCADE,
  user_id BIGINT NOT NULL UNIQUE REFERENCES app_user(id) ON DELETE CASCADE,
  department VARCHAR(100),
  created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. Update OccupancyRecord to link to real Tenant Profile
-- We add tenant_id and remove tenant_name (or keep it as fallback)
-- ALTER TABLE occupancy_record 
--  ADD COLUMN tenant_id BIGINT REFERENCES tenant(id) ON DELETE SET NULL;
  -- We keep room_id (which points to Room -> Owner) to establish the relation
