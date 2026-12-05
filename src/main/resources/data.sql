INSERT INTO parking_lot (parking_lot_id, location, capacity, occupied_spaces, cost_per_minute)
VALUES
    ('024967f9-0f70-49a0-be38-df646db1e660', 'Parking Lot A', 50, 2,50),
    ('c906d85e-6910-47cc-a5db-14012a2da903', 'Parking Lot B', 1, 0,30),
    ('a770d481-ed2c-41fe-8396-291f6627cd15', 'Parking Lot C', 20, 0,10);


INSERT INTO vehicle (license_plate, type,owners_name, parking_lot_id, parked_at)
VALUES
    ('DAV-1482', 'CAR', 'Rm Getty', '024967f9-0f70-49a0-be38-df646db1e660', '2026-12-05 13:04:29.142394'),
    ('CAQ-7672','CAR', 'Reymond', '024967f9-0f70-49a0-be38-df646db1e660', '2026-12-05 13:04:29.142394'),
    ('NCM-5147', 'TRUCK','Alex', NULL, NULL),
    ('QCY-1020', 'MOTORCYCLE', 'Jake', NULL, NULL);