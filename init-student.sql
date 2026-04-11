CREATE TABLE IF NOT EXISTS public.student
(
 id bigint NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 9223372036854775807 CACHE 1 ),
 name text COLLATE pg_catalog."default",
 surnames text COLLATE pg_catalog."default",
 dni character varying(255) COLLATE pg_catalog."default",
 CONSTRAINT student_pkey PRIMARY KEY (id)
)
TABLESPACE pg_default;
ALTER TABLE IF EXISTS public.student
 OWNER to estudiante;
CREATE TABLE IF NOT EXISTS public.degree
(
 id bigint NOT NULL GENERATED ALWAYS AS IDENTITY ( INCREMENT 1 START 1 MINVALUE 1 MAXVALUE 9223372036854775807 CACHE 1 ),
 code text COLLATE pg_catalog."default",
 name text COLLATE pg_catalog."default",
 programme text COLLATE pg_catalog."default",
 CONSTRAINT degree_pkey PRIMARY KEY (id)
)
TABLESPACE pg_default;
ALTER TABLE IF EXISTS public.degree
 OWNER to estudiante;
CREATE TABLE IF NOT EXISTS public.student_degree
(
 student_id bigint NOT NULL,
 degree_id bigint NOT NULL,
 CONSTRAINT student_degree_pkey PRIMARY KEY (student_id, degree_id),
 CONSTRAINT student_degree_ibfk_1 FOREIGN KEY (student_id)
 REFERENCES public.student (id) MATCH SIMPLE
 ON UPDATE NO ACTION
 ON DELETE NO ACTION,
 CONSTRAINT student_degree_ibfk_2 FOREIGN KEY (degree_id)
 REFERENCES public.degree (id) MATCH SIMPLE
 ON UPDATE NO ACTION
 ON DELETE NO ACTION
)
TABLESPACE pg_default;
ALTER TABLE IF EXISTS public.student_degree
 OWNER to estudiante;
