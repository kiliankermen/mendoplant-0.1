UPDATE site_config
SET valor = '## 1. Uso del sitio
Al utilizar Mendo Plant aceptás que la compra de plantas es un proceso simulado con fines demostrativos.

## 2. Responsabilidad de los vendedores
Los vendedores son responsables de la descripción y el estado de las plantas publicadas.

## 3. Moderación del contenido
Mendo Plant se reserva el derecho de moderar contenido y suspender cuentas que incumplan las normas de la comunidad.'
WHERE clave = 'TERMS_CONDITIONS'
  AND created_by = 'seed'
  AND modified_by IS NULL;
