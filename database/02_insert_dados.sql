-- ClickBus Smart Journey
-- Carga inicial. Os horários das viagens são relativos ao momento em que o banco é criado
-- (DATEADD a partir de LOCALTIMESTAMP), então a demonstração sempre começa "ao vivo".
-- Empresas e passageiros são fictícios.

INSERT INTO terminals (name, city, state, latitude, longitude, radius_m) VALUES
('Terminal Rodoviário Tietê', 'São Paulo', 'SP', -23.516200, -46.625400, 180);

-- Planta baseada na sinalização pública do terminal: quem chega pelo Metrô Portuguesa-Tietê
-- entra pelo sul (embaixo na planta) e anda para o norte até o saguão central. Dali saem a ala oeste
-- (plataformas 01 a 25), a ala leste (26 a 50) e, ao norte, as bilheterias e o embarque das plataformas 51 a 72.
INSERT INTO sectors (terminal_id, code, name, capacity, is_entrance, map_x, map_y, latitude, longitude) VALUES
(1, 'A', 'Acesso do Metrô Portuguesa-Tietê', 200, TRUE, 50, 92, -23.516959, -46.625400),
(1, 'B', 'Saguão central', 300, FALSE, 50, 65, -23.516471, -46.625400),
(1, 'C', 'Bilheterias', 200, FALSE, 50, 32, -23.515875, -46.625400),
(1, 'D', 'Ala oeste, plataformas 01 a 25', 150, FALSE, 12, 55, -23.516290, -46.626518),
(1, 'E', 'Ala leste, plataformas 26 a 50', 150, FALSE, 88, 55, -23.516290, -46.624282),
(1, 'F', 'Embarque das plataformas 51 a 72', 120, FALSE, 50, 8, -23.515441, -46.625400);

-- Caminhos nos dois sentidos
INSERT INTO sector_links (from_sector_id, to_sector_id, distance_m) VALUES
(1, 2, 90), (2, 1, 90),
(2, 3, 110), (3, 2, 110),
(2, 4, 160), (4, 2, 160),
(2, 5, 160), (5, 2, 160),
(3, 6, 50), (6, 3, 50),
(3, 4, 170), (4, 3, 170),
(3, 5, 170), (5, 3, 170);

-- As plataformas das alas ficam no piso de baixo, pelas escadas rolantes das pontas
INSERT INTO platforms (terminal_id, number, sector_id, distance_from_sector_m, capacity, map_x, map_y) VALUES
(1, 31, 5, 40, 40, 95, 70),
(1, 57, 6, 60, 40, 62, 4),
(1, 12, 4, 50, 50, 4, 70),
(1, 44, 5, 90, 50, 95, 40);

-- Senha de todos os usuários de teste: Senha@123 (hash PBKDF2 gerado pelo PasswordHasher)
INSERT INTO users (name, email, password_hash, role) VALUES
('Operação Terminal Tietê', 'operador@smartjourney.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'OPERATOR'),
('Ana Souza', 'ana@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Bruno Lima', 'bruno@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Carla Mendes', 'carla@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Diego Rocha', 'diego@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Elisa Prado', 'elisa@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Felipe Araújo', 'felipe@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Gabriela Nunes', 'gabriela@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Henrique Alves', 'henrique@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Isabela Costa', 'isabela@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('João Pereira', 'joao@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Karina Dias', 'karina@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Lucas Martins', 'lucas@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER'),
('Marina Teixeira', 'marina@email.com', 'pfGLOfqmVvrDiJZq4DfYtg==:9RvSmIVY5hzCC1sfPCt1mZwCaOe/d/LPFe+xqSBzgqw=', 'PASSENGER');

INSERT INTO trips (terminal_id, company, origin, destination, departure_at, delay_minutes, platform_id) VALUES
(1, 'Expresso Vale Paulista', 'São Paulo', 'Rio de Janeiro', DATEADD(MINUTE, 14, LOCALTIMESTAMP), 0, 3),
(1, 'Expresso Serra Azul', 'São Paulo', 'Curitiba', DATEADD(MINUTE, 38, LOCALTIMESTAMP), 0, 2),
(1, 'Rota Leste Turismo', 'São Paulo', 'São José dos Campos', DATEADD(MINUTE, 6, LOCALTIMESTAMP), 0, 1),
(1, 'Viação Horizonte', 'São Paulo', 'Belo Horizonte', DATEADD(MINUTE, 62, LOCALTIMESTAMP), 0, 4),
(1, 'Expresso Vale Paulista', 'São Paulo', 'Rio de Janeiro', DATEADD(MINUTE, 74, LOCALTIMESTAMP), 0, 3);

INSERT INTO tickets (code, user_id, trip_id, seat, status, boarded_at) VALUES
('CB-26-0001', 2, 1, 12, 'ACTIVE', NULL),
('CB-26-0002', 3, 1, 14, 'ACTIVE', NULL),
('CB-26-0003', 4, 1, 21, 'ACTIVE', NULL),
('CB-26-0004', 5, 1, 7, 'ACTIVE', NULL),
('CB-26-0005', 6, 1, 30, 'ACTIVE', NULL),
('CB-26-0006', 7, 1, 33, 'ACTIVE', NULL),
('CB-26-0007', 8, 3, 4, 'ACTIVE', NULL),
('CB-26-0008', 9, 3, 9, 'ACTIVE', NULL),
('CB-26-0009', 10, 2, 18, 'ACTIVE', NULL),
('CB-26-0010', 11, 2, 22, 'ACTIVE', NULL),
('CB-26-0011', 12, 4, 40, 'ACTIVE', NULL),
('CB-26-0012', 13, 1, 2, 'BOARDED', DATEADD(MINUTE, -3, LOCALTIMESTAMP)),
('CB-26-0013', 14, 3, 1, 'BOARDED', DATEADD(MINUTE, -2, LOCALTIMESTAMP));

-- Ana (passagem 1) está a 600 m do terminal, faltando 14 min: é o caso do pitch.
-- Felipe (passagem 6) não compartilhou localização. Lucas e Marina já embarcaram.
INSERT INTO passenger_positions (ticket_id, in_terminal, sector_id, distance_to_terminal_m, source, updated_at) VALUES
(1, FALSE, NULL, 600, 'APP', LOCALTIMESTAMP),
(2, TRUE, 3, NULL, 'APP', DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(3, TRUE, 2, NULL, 'APP', DATEADD(MINUTE, -2, LOCALTIMESTAMP)),
(4, TRUE, 4, NULL, 'APP', DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(5, FALSE, NULL, 1500, 'APP', DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(7, TRUE, 3, NULL, 'APP', DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(8, FALSE, NULL, 400, 'APP', LOCALTIMESTAMP),
(9, TRUE, 2, NULL, 'GATE', DATEADD(MINUTE, -4, LOCALTIMESTAMP)),
(10, FALSE, NULL, 2000, 'APP', DATEADD(MINUTE, -2, LOCALTIMESTAMP)),
(11, TRUE, 2, NULL, 'APP', DATEADD(MINUTE, -5, LOCALTIMESTAMP));

INSERT INTO sensors (code, sensor_type, sector_id, platform_id) VALUES
('GATE-A-01', 'ENTRY_GATE', 1, NULL),
('CNT-B-01', 'PEOPLE_COUNTER', 2, NULL),
('CNT-P12-01', 'PEOPLE_COUNTER', NULL, 3),
('BRD-P12-01', 'BOARDING_GATE', NULL, 3),
('CNT-P31-01', 'PEOPLE_COUNTER', NULL, 1),
('CNT-P57-01', 'PEOPLE_COUNTER', NULL, 2),
('CNT-P44-01', 'PEOPLE_COUNTER', NULL, 4),
('BRD-P31-01', 'BOARDING_GATE', NULL, 1);

-- Plataforma 12 com 41 de 50 pessoas (82%): a concentração que o painel aponta
INSERT INTO flow_readings (sensor_id, people_count, read_at) VALUES
(2, 165, DATEADD(MINUTE, -6, LOCALTIMESTAMP)),
(2, 180, DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(3, 30, DATEADD(MINUTE, -6, LOCALTIMESTAMP)),
(3, 36, DATEADD(MINUTE, -3, LOCALTIMESTAMP)),
(3, 41, DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(5, 12, DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(6, 8, DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(7, 5, DATEADD(MINUTE, -1, LOCALTIMESTAMP));

INSERT INTO gate_events (sensor_id, ticket_id, event_at) VALUES
(1, 2, DATEADD(MINUTE, -1, LOCALTIMESTAMP)),
(1, 9, DATEADD(MINUTE, -4, LOCALTIMESTAMP)),
(4, 12, DATEADD(MINUTE, -3, LOCALTIMESTAMP)),
(8, 13, DATEADD(MINUTE, -2, LOCALTIMESTAMP));

INSERT INTO notices (terminal_id, sector_id, trip_id, message, created_by, created_at) VALUES
(1, NULL, NULL, 'Bem-vindo ao Terminal Tietê. Acompanhe seu embarque pelo app.', 1, DATEADD(MINUTE, -10, LOCALTIMESTAMP));
