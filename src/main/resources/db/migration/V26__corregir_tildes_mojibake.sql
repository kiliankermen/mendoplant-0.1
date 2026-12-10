UPDATE plantas
SET nombre_comun      = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(nombre_comun, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ'),
    nombre_cientifico = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(nombre_cientifico, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ'),
    descripcion       = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(descripcion, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ');

UPDATE promociones
SET nombre      = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(nombre, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ'),
    descripcion = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(descripcion, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ');

UPDATE notificaciones
SET titulo   = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(titulo, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ'),
    mensaje  = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(mensaje, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ');

UPDATE site_config
SET valor = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(valor, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ');

UPDATE blog_posts
SET titulo    = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(titulo, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ'),
    contenido = REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(contenido, 'Ã¡', 'á'), 'Ã©', 'é'), 'Ã­', 'í'), 'Ã³', 'ó'), 'Ãº', 'ú'), 'Ã±', 'ñ');

UPDATE plantas
SET descripcion = 'Incluye: Maceta cerámica japonesa con esmalte craquelado, Planta del dinero, Croton, Calatea'
WHERE id = 120;

UPDATE notificaciones
SET titulo = 'Test E2E Otoño'
WHERE id = 6;

UPDATE notificaciones
SET mensaje = 'Promo de prueba con descripción personalizada'
WHERE id IN (72, 73);

UPDATE promociones
SET nombre = 'Test E2E Otoño'
WHERE id = 2;
