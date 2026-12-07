CREATE UNIQUE INDEX uk_reservas_mesa_data_ativa
    ON reservas (mesa_id, data)
    WHERE situacao IN ('PENDENTE', 'CONFIRMADA');
