-- ClickBus Smart Journey: consultas que simulam o uso real do sistema

-- 1) Painel da operação: próximas partidas com plataforma, minutos até a saída
--    e quantos passageiros já embarcaram
SELECT t.id, t.destination, t.company, p.number AS platform,
       DATEADD(MINUTE, t.delay_minutes, t.departure_at) AS departs_at,
       DATEDIFF(MINUTE, LOCALTIMESTAMP, DATEADD(MINUTE, t.delay_minutes, t.departure_at)) AS minutes_left,
       COUNT(k.id) AS tickets,
       SUM(CASE WHEN k.status = 'BOARDED' THEN 1 ELSE 0 END) AS boarded
FROM trips t
JOIN platforms p ON p.id = t.platform_id
LEFT JOIN tickets k ON k.trip_id = t.id
WHERE DATEADD(MINUTE, t.delay_minutes, t.departure_at) >= LOCALTIMESTAMP
GROUP BY t.id, t.destination, t.company, p.number, t.departure_at, t.delay_minutes
ORDER BY departs_at;

-- 2) Lotação atual de cada plataforma (última leitura do contador de pessoas)
SELECT p.number AS platform, r.people_count, p.capacity,
       ROUND(100.0 * r.people_count / p.capacity, 1) AS occupancy_pct, r.read_at
FROM platforms p
JOIN sensors s ON s.platform_id = p.id AND s.sensor_type = 'PEOPLE_COUNTER'
JOIN flow_readings r ON r.sensor_id = s.id
WHERE r.read_at = (SELECT MAX(r2.read_at) FROM flow_readings r2 WHERE r2.sensor_id = s.id)
ORDER BY occupancy_pct DESC;

-- 3) Onde estão os passageiros que ainda não embarcaram, por setor
SELECT COALESCE(sc.code || ' - ' || sc.name, 'Fora do terminal') AS place,
       COUNT(*) AS passengers
FROM tickets k
JOIN passenger_positions pp ON pp.ticket_id = k.id
LEFT JOIN sectors sc ON sc.id = pp.sector_id
WHERE k.status = 'ACTIVE'
GROUP BY sc.code, sc.name
ORDER BY passengers DESC;

-- 4) Passageiros sem localização, com a viagem e os minutos que faltam
--    (a operação não consegue calcular o risco deles)
SELECT u.name, k.code, t.destination, p.number AS platform,
       DATEDIFF(MINUTE, LOCALTIMESTAMP, DATEADD(MINUTE, t.delay_minutes, t.departure_at)) AS minutes_left
FROM tickets k
JOIN users u ON u.id = k.user_id
JOIN trips t ON t.id = k.trip_id
JOIN platforms p ON p.id = t.platform_id
WHERE k.status = 'ACTIVE'
  AND NOT EXISTS (SELECT 1 FROM passenger_positions pp WHERE pp.ticket_id = k.id);

-- 5) Taxa de embarque por empresa
SELECT t.company, COUNT(k.id) AS tickets,
       SUM(CASE WHEN k.status = 'BOARDED' THEN 1 ELSE 0 END) AS boarded,
       ROUND(100.0 * SUM(CASE WHEN k.status = 'BOARDED' THEN 1 ELSE 0 END) / COUNT(k.id), 1) AS boarded_pct
FROM trips t
JOIN tickets k ON k.trip_id = t.id
GROUP BY t.company
ORDER BY boarded_pct DESC;

-- 6) Movimento das catracas e leitores de embarque na última hora, por dispositivo
SELECT s.code, s.sensor_type, COUNT(g.id) AS events, MAX(g.event_at) AS last_event
FROM sensors s
LEFT JOIN gate_events g ON g.sensor_id = s.id AND g.event_at >= DATEADD(HOUR, -1, LOCALTIMESTAMP)
WHERE s.sensor_type IN ('ENTRY_GATE', 'BOARDING_GATE')
GROUP BY s.code, s.sensor_type
ORDER BY events DESC;

-- 7) Média, mínimo e máximo de pessoas medidos por cada contador
SELECT s.code, COUNT(r.id) AS readings, ROUND(AVG(r.people_count), 1) AS average,
       MIN(r.people_count) AS minimum, MAX(r.people_count) AS maximum
FROM sensors s
JOIN flow_readings r ON r.sensor_id = s.id
WHERE s.sensor_type = 'PEOPLE_COUNTER'
GROUP BY s.code
ORDER BY s.code;

-- 8) Avisos enviados pela operação, com o alvo de cada um
SELECT n.created_at, n.message,
       CASE WHEN n.trip_id IS NOT NULL THEN 'Viagem para ' || t.destination
            WHEN n.sector_id IS NOT NULL THEN 'Setor ' || sc.code
            ELSE 'Terminal todo' END AS target
FROM notices n
LEFT JOIN trips t ON t.id = n.trip_id
LEFT JOIN sectors sc ON sc.id = n.sector_id
ORDER BY n.created_at DESC;
