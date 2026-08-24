-- Numerópolis — datos semilla que la app carga en su primer arranque.
--
-- Estos son los mismos datos que viven en app/src/main/java/.../data/seed/,
-- transcritos a SQL para poder inspeccionarlos sin abrir el proyecto.
-- La app no ejecuta este archivo: lo siembra Room desde Kotlin al detectar
-- que las tablas están vacías.

-- ---------------------------------------------------------------------------
-- Los 8 barrios. Mercado y Panadería empiezan abiertos; el resto se desbloquea
-- completando el anterior. La Radio se abre al llevar 4 barrios completados,
-- porque antes no habría datos suficientes que graficar.
-- ---------------------------------------------------------------------------
INSERT INTO barrio (id, nombre, estado, problemasResueltos, aciertosPrimerIntento, orden) VALUES
  ('mercado',   'El Mercado',          'DISPONIBLE', 0, 0, 1),
  ('panaderia', 'La Panadería',        'DISPONIBLE', 0, 0, 2),
  ('obra',      'La Obra',             'BLOQUEADO',  0, 0, 3),
  ('paradero',  'El Paradero',         'BLOQUEADO',  0, 0, 4),
  ('feria',     'La Feria',            'BLOQUEADO',  0, 0, 5),
  ('almacen',   'El Almacén',          'BLOQUEADO',  0, 0, 6),
  ('plaza',     'La Plaza',            'BLOQUEADO',  0, 0, 7),
  ('radio',     'La Radio Municipal',  'BLOQUEADO',  0, 0, 8);

-- ---------------------------------------------------------------------------
-- Los 15 vecinos del Álbum. Cada uno llega cuando se completa su barrio.
-- ---------------------------------------------------------------------------
INSERT INTO vecino (id, nombre, oficio, barrioId, desbloqueado, descripcionDesbloqueo, fechaDesbloqueoEpochMillis) VALUES
  ('rosa',       'Doña Rosa',       'vendedora de queso',            'mercado',   0, NULL, NULL),
  ('alberto',    'Don Alberto',     'vendedor de papa',              'mercado',   0, NULL, NULL),
  ('marcelina',  'Doña Marcelina',  'panadera',                      'panaderia', 0, NULL, NULL),
  ('julito',     'Julito',          'aprendiz de panadero',          'panaderia', 0, NULL, NULL),
  ('wilfredo',   'Maestro Wilfredo','albañil',                       'obra',      0, NULL, NULL),
  ('edith',      'Edith',           'ingeniera de obra',             'obra',      0, NULL, NULL),
  ('saturnino',  'Don Saturnino',   'chofer de combi',               'paradero',  0, NULL, NULL),
  ('yaquelin',   'Yaquelin',        'controladora de horarios',      'paradero',  0, NULL, NULL),
  ('epifania',   'Doña Epifania',   'feriante de la ruleta',         'feria',     0, NULL, NULL),
  ('nestor',     'Néstor',          'juez de la feria',              'feria',     0, NULL, NULL),
  ('ruben',      'Don Rubén',       'encargado del almacén',         'almacen',   0, NULL, NULL),
  ('flor',       'Flor',            'chofer de camión',              'almacen',   0, NULL, NULL),
  ('delia',      'Maestra Delia',   'artesana de baldosas',          'plaza',     0, NULL, NULL),
  ('cirilo',     'Cirilo',          'jardinero de la plaza',         'plaza',     0, NULL, NULL),
  ('abel',       'Locutor Abel',    'locutor de la Radio Municipal', 'radio',     0, NULL, NULL);

-- ---------------------------------------------------------------------------
-- Las 10 insignias. Ninguna se regala: todas se derivan de acciones guardadas
-- en la tabla `intento`.
-- ---------------------------------------------------------------------------
INSERT INTO insignia (id, nombre, descripcion, obtenida, fechaObtencionEpochMillis) VALUES
  ('primer_vecino',    'Primer Vecino',    'Resolviste tu primer reto y un vecino se mudó a tu ciudad.',   0, NULL),
  ('vuelto_exacto',    'Vuelto Exacto',    'Diste el vuelto exacto 5 veces seguidas en el Mercado.',       0, NULL),
  ('buen_ojo',         'Buen Ojo',         'Resolviste 3 retos seguidos sin pedir ninguna pista.',         0, NULL),
  ('manos_de_masa',    'Manos de Masa',    'Completaste todos los retos de la Panadería.',                 0, NULL),
  ('a_plomo',          'A Plomo',          'Completaste todos los retos de la Obra.',                      0, NULL),
  ('puntual',          'Puntual',          'Completaste todos los retos del Paradero.',                    0, NULL),
  ('corazonada',       'Corazonada',       'Acertaste 5 predicciones en la Feria.',                        0, NULL),
  ('bien_repartido',   'Bien Repartido',   'Completaste todos los retos del Almacén.',                     0, NULL),
  ('simetria',         'Simetría',         'Completaste todos los retos de la Plaza.',                     0, NULL),
  ('voz_de_la_ciudad', 'Voz de la Ciudad', 'Publicaste tu primer gráfico en la Radio Municipal.',          0, NULL);

-- ---------------------------------------------------------------------------
-- Contadores de ciudad y racha, en cero al empezar.
-- ---------------------------------------------------------------------------
INSERT INTO dato_ciudad (id, totalMonedasMovidasCentimos, totalCajasRepartidas, totalPrediccionesAcertadasFeria, totalBaldosasColocadas)
VALUES (1, 0, 0, 0, 0);

-- ---------------------------------------------------------------------------
-- Muestra de los 48 retos: dos de cada barrio para ver el formato.
-- Los montos del Mercado van en céntimos para no arrastrar errores de coma
-- flotante al calcular vueltos.
-- ---------------------------------------------------------------------------
INSERT INTO problema (barrioId, dificultad, enunciado, parametros, respuesta) VALUES
  ('mercado',   'FACIL',   'Un pan chapla cuesta S/ 0.50. Doña Rosa te paga con una moneda de S/ 1. ¿Cuánto vuelto le das?',
                           'precio:50|pago:100', 'vuelto:50'),
  ('mercado',   'DIFICIL', 'La cuenta completa del mercado de Doña Rosa es S/ 23.50. Te paga con un billete de S/ 50. ¿Cuánto vuelto das?',
                           'precio:2350|pago:5000', 'vuelto:2650'),

  ('panaderia', 'FACIL',   'Para 4 personas la receta de pan chapla usa 2 kg de harina. Hoy vienen 8 personas. ¿Cuánta harina necesitas?',
                           'cantidadBase:2.0|personasBase:4|personasObjetivo:8', 'cantidad:4.0'),
  ('panaderia', 'DIFICIL', 'Se usan 1.2 kg de harina para 5 personas. Hoy vienen 12 personas. ¿Cuánta harina necesitas?',
                           'cantidadBase:1.2|personasBase:5|personasObjetivo:12', 'cantidad:2.88'),

  ('obra',      'FACIL',   'El corral mide 4 metros de largo por 3 de ancho. ¿Cuántos metros de cerco necesitas para rodearlo?',
                           'largo:4|ancho:3|tipo:perimetro', 'valor:14'),
  ('obra',      'DIFICIL', 'El piso nuevo mide 8 metros por 8 metros. ¿Cuántos metros cuadrados de área tiene?',
                           'largo:8|ancho:8|tipo:area', 'valor:64'),

  ('paradero',  'FACIL',   'El bus sale a las 7:00 y el viaje demora 15 minutos. ¿A qué hora llega?',
                           'h:7|m:0|minutos:15', 'h:7|m:15'),
  ('paradero',  'DIFICIL', 'El último bus sale a las 23:40 y demora 35 minutos. ¿A qué hora llega, aunque cruce la medianoche?',
                           'h:23|m:40|minutos:35', 'h:0|m:15'),

  ('feria',     'FACIL',   'La ruleta tiene 4 espacios rojos y 2 azules. ¿Qué color crees que saldrá más veces?',
                           'opcionA:rojo|cantidadA:4|opcionB:azul|cantidadB:2|giros:10', 'resultado:rojo'),
  ('feria',     'DIFICIL', '6 espacios de sol y 6 de luna. Gira y fíjate: ¿alguno saldrá más veces a la larga?',
                           'opcionA:sol|cantidadA:6|opcionB:luna|cantidadB:6|giros:16', 'resultado:empate'),

  ('almacen',   'FACIL',   'Hay 12 cajas y 3 camiones. Reparte las cajas en partes iguales, sin que sobre ninguna.',
                           'total:12|grupos:3', 'resultado:4'),
  ('almacen',   'DIFICIL', 'Hay 42 cajas en filas de 7. ¿Cuántas filas completas forman?',
                           'total:42|grupos:7', 'resultado:6'),

  ('plaza',     'FACIL',   'Las baldosas siguen el patrón 2, 4, 6... ¿Qué número sigue?',
                           'secuencia:2,4,6', 'resultado:8'),
  ('plaza',     'DIFICIL', 'El patrón va bajando: 50, 44, 38... ¿Qué número sigue?',
                           'secuencia:50,44,38', 'resultado:32'),

  -- La Radio no trae números escritos: "tipo" le dice a la pantalla qué dato
  -- del propio jugador tiene que reconstruir, leyéndolo de la tabla `barrio`.
  ('radio',     'FACIL',   'Para el boletín: ¿cuántos retos resolviste en este barrio? Sube la barra hasta el número correcto.',
                           'tipo:barra|posicion:0', 'tipo:barra'),
  ('radio',     'DIFICIL', 'Titular del boletín: sumando toda la ciudad, ¿cuántos retos llevas resueltos en total?',
                           'tipo:total|posicion:0', 'tipo:total');
