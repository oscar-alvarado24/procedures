-- Crear secuencia para el ID
CREATE SEQUENCE IF NOT EXISTS procedure_id_seq;

-- Crear tabla de procedimientos
CREATE TABLE IF NOT EXISTS proceduredb
(
    id bigint NOT NULL DEFAULT nextval('procedure_id_seq'::regclass),
    name character varying(255) NOT NULL,
    doctor_id integer NOT NULL,
    date timestamp without time zone,
    patient_id integer NOT NULL,
    observations text,
    status character varying(100) NOT NULL,
    order_number bigint,
    cost integer NOT NULL,
    CONSTRAINT procedure_pkey PRIMARY KEY (id)
);