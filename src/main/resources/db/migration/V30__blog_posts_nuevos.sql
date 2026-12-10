INSERT INTO blog_posts (id, titulo, slug, contenido, autor_id, fecha, categoria, activo, created_by, created_at) VALUES
(4, 'Armá tu jardín', 'arma-tu-jardin',
'Empezar un jardín no requiere un terreno grande: con una ventana luminosa, un balcón o un rincón del patio alcanza para empezar.\n
Primero definí cuánta luz recibe el espacio. Con esa información elegí especies que se adapten: suculentas para lugares muy soleados, helechos y pothos para luz indirecta y plantas aromáticas para cocinas y terrazas.\n
Después prepará macetas con buen drenaje y un sustrato aireado. Agrupá las plantas según sus necesidades de riego para simplificar el mantenimiento y observalas durante las primeras semanas para ajustar los cuidados.',
 1, NOW(), 'Guías', 1, 'seed', NOW()),
(5, 'Diseñá tu espacio verde', 'disena-tu-espacio-verde',
'Un espacio verde bien pensado combina belleza, funcionalidad y cuidado sencillo. Antes de comprar, medí el lugar y observá la luz durante el día.\n
Para ambientes interiores, jugá con distintas alturas y texturas: una planta de hoja grande como protagonista, especies colgantes y aromáticas cerca de la ventana.\n
En exteriores, definí recorridos y zonas de descanso. Usá macetas de distintos tamaños para dar profundidad y reservá las especies más resistentes para los lugares de mayor exposición.',
 1, NOW(), 'Guías', 1, 'seed', NOW()),
(6, 'Ofrecé tus productos en nuestra tienda', 'ofrece-tus-productos-en-nuestra-tienda',
'Si cultivás plantas, producís macetas o trabajás con sustratos y accesorios de jardinería, podés publicar tus productos en Plant Finder.\n
Creá tu cuenta, completá tus datos y desde el panel de publicaciones cargá el nombre, la descripción, las fotos, el precio y el stock disponible. Una vez revisada, tu publicación queda visible para toda la comunidad.\n
Mantené actualizado el estado de tus artículos y respondé las consultas de los compradores. Una ficha clara y fotografías reales ayudan a generar confianza.',
 1, NOW(), 'Novedades', 1, 'seed', NOW()),
(7, 'Consejos para cuidar tus plantas', 'consejos-para-cuidar-tus-plantas',
'El cuidado de las plantas empieza por observar. Revisá las hojas, el sustrato y la luz antes de aplicar cualquier rutina fija.\n
Regá solo cuando el sustrato lo necesita: el exceso de agua es una de las causas más frecuentes de problemas. Ajustá la frecuencia según la especie, la temperatura y la época del año.\n
Limpiá el polvo de las hojas, rotá las macetas para un crecimiento parejo y revisá periódicamente si hay plagas. Ante cualquier cambio visible, actuá temprano para evitar daños mayores.',
 1, NOW(), 'Consejos', 1, 'seed', NOW()),
(8, 'Encontrá la planta ideal para tu espacio', 'encontrar-la-planta-ideal-para-tu-espacio',
'Elegir una planta es más fácil cuando tenés en cuenta tres cosas: luz, espacio y tiempo disponible para cuidarla.\n
Si tu ambiente tiene poca luz, buscá especies tolerantes como sansevieria, zamioculca o pothos. Para balcones y terrazas soleadas, las suculentas, geranios y aromáticas suelen ser una buena elección.\n
También considerá si hay niños o mascotas en casa y consultá la ficha de cada especie. En el catálogo de Plant Finder podés filtrar por categoría y clima para encontrar la opción que mejor se adapte a vos.',
 1, NOW(), 'Guías', 1, 'seed', NOW());

ALTER TABLE blog_posts AUTO_INCREMENT = 9;
