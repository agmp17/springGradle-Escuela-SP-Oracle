-- Ejecutar una vez en un esquema de práctica vacío, como propietario.
WHENEVER SQLERROR EXIT SQL.SQLCODE ROLLBACK
CREATE TABLE alumnos (
    id NUMBER(18) GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    matricula VARCHAR2(20 CHAR) NOT NULL UNIQUE,
    nombre VARCHAR2(100 CHAR) NOT NULL,
    activo NUMBER(1) DEFAULT 1 NOT NULL CHECK (activo IN (0,1))
);

CREATE OR REPLACE PACKAGE pkg_alumnos AS
    PROCEDURE listar(p_pagina IN NUMBER, p_tamano IN NUMBER, p_datos OUT SYS_REFCURSOR);
    PROCEDURE insertar(p_matricula IN VARCHAR2, p_nombre IN VARCHAR2, p_id OUT NUMBER);
    PROCEDURE actualizar(p_id IN NUMBER, p_nombre IN VARCHAR2, p_filas OUT NUMBER);
    PROCEDURE desactivar(p_id IN NUMBER, p_filas OUT NUMBER);
END pkg_alumnos;
/
CREATE OR REPLACE PACKAGE BODY pkg_alumnos AS
    PROCEDURE listar(p_pagina IN NUMBER, p_tamano IN NUMBER, p_datos OUT SYS_REFCURSOR) IS
    BEGIN
        IF p_pagina IS NULL OR p_tamano IS NULL OR p_pagina < 0
           OR p_tamano NOT BETWEEN 1 AND 100 OR TRUNC(p_pagina) <> p_pagina
           OR TRUNC(p_tamano) <> p_tamano THEN
            RAISE_APPLICATION_ERROR(-20001, 'Paginación inválida');
        END IF;
        OPEN p_datos FOR
            WITH pagina AS (
                SELECT id, matricula, nombre FROM alumnos WHERE activo = 1
                ORDER BY id OFFSET (p_pagina * p_tamano) ROWS FETCH NEXT p_tamano ROWS ONLY
            ), conteo AS (
                SELECT COUNT(*) AS total FROM alumnos WHERE activo = 1
            )
            SELECT p.id, p.matricula, p.nombre, c.total FROM conteo c
            LEFT JOIN pagina p ON 1 = 1 ORDER BY p.id;
    END;

    PROCEDURE insertar(p_matricula IN VARCHAR2, p_nombre IN VARCHAR2, p_id OUT NUMBER) IS
    BEGIN
        INSERT INTO alumnos(matricula, nombre) VALUES (UPPER(TRIM(p_matricula)), TRIM(p_nombre))
        RETURNING id INTO p_id;
    EXCEPTION
        WHEN DUP_VAL_ON_INDEX THEN
            RAISE_APPLICATION_ERROR(-20002, 'Matrícula registrada');
    END;

    PROCEDURE actualizar(p_id IN NUMBER, p_nombre IN VARCHAR2, p_filas OUT NUMBER) IS
    BEGIN
        UPDATE alumnos SET nombre = TRIM(p_nombre) WHERE id = p_id AND activo = 1;
        p_filas := SQL%ROWCOUNT;
    END;

    PROCEDURE desactivar(p_id IN NUMBER, p_filas OUT NUMBER) IS
    BEGIN
        UPDATE alumnos SET activo = 0 WHERE id = p_id AND activo = 1;
        p_filas := SQL%ROWCOUNT;
    END;
END pkg_alumnos;
/
SHOW ERRORS PACKAGE BODY pkg_alumnos
BEGIN
    FOR i IN 1..6 LOOP
        DECLARE v_id NUMBER;
        BEGIN
            pkg_alumnos.insertar('A00' || i, 'Alumno ' || i, v_id);
        END;
    END LOOP;
    UPDATE alumnos SET activo = 0 WHERE matricula = 'A006';
END;
/
COMMIT;
