-- ═══════════════════════════════════════════════════════════════════════
-- Datos iniciales del Catálogo General de Cuentas Contables
-- Estructura de Niveles según el clasificador gubernamental de Ecuador
-- ═══════════════════════════════════════════════════════════════════════

-- Nivel 1: Título       (1 dígito, sin separador)   → Ej: "1" (Activos)
-- Nivel 2: Grupo        (1 dígito, sin separador)   → Ej: "11" (Operacionales)
-- Nivel 3: Subgrupo     (1 dígito, sin separador)   → Ej: "111" (Efectivo y Equivalentes)
-- Nivel 4: Cuenta Nv.1  (2 dígitos, con separador)  → Ej: "111.01" (Cajas Recaudadoras)
-- Nivel 5: Cuenta Nv.2  (2 dígitos, con separador)  → Ej: "111.01.01" (Recursos Fiscales)
-- Nivel 6: Cuenta Nv.3  (3 dígitos, con separador)  → Ej: "111.01.01.001" (Subcuenta)

INSERT INTO nivel_catalogo (nivel, nombre, digitos, usa_separador, caracter_separador)
SELECT 1, 'Título', 1, false, '.'
WHERE NOT EXISTS (SELECT 1 FROM nivel_catalogo WHERE nivel = 1);

INSERT INTO nivel_catalogo (nivel, nombre, digitos, usa_separador, caracter_separador)
SELECT 2, 'Grupo', 1, false, '.'
WHERE NOT EXISTS (SELECT 1 FROM nivel_catalogo WHERE nivel = 2);

INSERT INTO nivel_catalogo (nivel, nombre, digitos, usa_separador, caracter_separador)
SELECT 3, 'Subgrupo', 1, false, '.'
WHERE NOT EXISTS (SELECT 1 FROM nivel_catalogo WHERE nivel = 3);

INSERT INTO nivel_catalogo (nivel, nombre, digitos, usa_separador, caracter_separador)
SELECT 4, 'Cuenta de Nivel 1', 2, true, '.'
WHERE NOT EXISTS (SELECT 1 FROM nivel_catalogo WHERE nivel = 4);

INSERT INTO nivel_catalogo (nivel, nombre, digitos, usa_separador, caracter_separador)
SELECT 5, 'Cuenta de Nivel 2', 2, true, '.'
WHERE NOT EXISTS (SELECT 1 FROM nivel_catalogo WHERE nivel = 5);

INSERT INTO nivel_catalogo (nivel, nombre, digitos, usa_separador, caracter_separador)
SELECT 6, 'Cuenta de Nivel 3', 3, true, '.'
WHERE NOT EXISTS (SELECT 1 FROM nivel_catalogo WHERE nivel = 6);
