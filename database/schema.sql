-- Numerópolis — esquema de la base de datos local (SQLite vía Room), versión 1.
--
-- Transcripción del esquema que Room exporta en
-- app/schemas/pe.appmobile.numeropolis.data.local.AppDatabase/1.json,
-- con los nombres de tabla ya resueltos. Toda la información vive en el
-- dispositivo: no hay servidor, ni cuentas, ni sincronización.

-- Perfil del jugador. Fila única (id = 1).
-- Nunca guarda nombre real, correo ni ningún dato que identifique al niño:
-- solo un apodo elegido por él y el número de uno de los 8 avatares locales.
CREATE TABLE IF NOT EXISTS `perfil` (
    `id`       INTEGER NOT NULL,
    `alias`    TEXT    NOT NULL,
    `avatarId` INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);

-- Los 8 barrios de la ciudad y su avance real.
-- `estado` toma uno de: BLOQUEADO, DISPONIBLE, INICIADO, COMPLETADO, DOMINADO.
CREATE TABLE IF NOT EXISTS `barrio` (
    `id`                    TEXT    NOT NULL,
    `nombre`                TEXT    NOT NULL,
    `estado`                TEXT    NOT NULL,
    `problemasResueltos`    INTEGER NOT NULL,
    `aciertosPrimerIntento` INTEGER NOT NULL,
    `orden`                 INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);

-- Los 48 retos, 6 por barrio.
-- `parametros` y `respuesta` van codificados como "clave:valor|clave:valor",
-- porque cada barrio necesita campos numéricos distintos y una tabla con
-- quince columnas casi siempre vacías no aportaría nada.
CREATE TABLE IF NOT EXISTS `problema` (
    `id`         INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `barrioId`   TEXT NOT NULL,
    `dificultad` TEXT NOT NULL,
    `enunciado`  TEXT NOT NULL,
    `parametros` TEXT NOT NULL,
    `respuesta`  TEXT NOT NULL,
    FOREIGN KEY(`barrioId`) REFERENCES `barrio`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS `index_problema_barrioId` ON `problema` (`barrioId`);

-- Cada vez que el niño resuelve un reto queda un registro real aquí.
-- De esta tabla salen: el progreso de cada barrio, las insignias, y los
-- retos que aparecen en "Practicar otra vez".
CREATE TABLE IF NOT EXISTS `intento` (
    `id`                       INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `problemaId`               INTEGER NOT NULL,
    `fueCorrectoPrimerIntento` INTEGER NOT NULL,
    `pidioPista`               INTEGER NOT NULL,
    `fechaHoraEpochMillis`     INTEGER NOT NULL,
    FOREIGN KEY(`problemaId`) REFERENCES `problema`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS `index_intento_problemaId` ON `intento` (`problemaId`);

-- El Álbum de Vecinos: 15 personajes.
-- `descripcionDesbloqueo` guarda QUÉ hizo el niño para ganarlo — no basta
-- con pasar de oculto a visible.
CREATE TABLE IF NOT EXISTS `vecino` (
    `id`                         TEXT    NOT NULL,
    `nombre`                     TEXT    NOT NULL,
    `oficio`                     TEXT    NOT NULL,
    `barrioId`                   TEXT    NOT NULL,
    `desbloqueado`               INTEGER NOT NULL,
    `descripcionDesbloqueo`      TEXT,
    `fechaDesbloqueoEpochMillis` INTEGER,
    PRIMARY KEY(`id`)
);

-- Las 10 insignias y cuándo se ganó cada una.
CREATE TABLE IF NOT EXISTS `insignia` (
    `id`                        TEXT    NOT NULL,
    `nombre`                    TEXT    NOT NULL,
    `descripcion`               TEXT    NOT NULL,
    `obtenida`                  INTEGER NOT NULL,
    `fechaObtencionEpochMillis` INTEGER,
    PRIMARY KEY(`id`)
);

-- Totales acumulados de toda la ciudad. Fila única (id = 1).
CREATE TABLE IF NOT EXISTS `dato_ciudad` (
    `id`                              INTEGER NOT NULL,
    `totalMonedasMovidasCentimos`     INTEGER NOT NULL,
    `totalCajasRepartidas`            INTEGER NOT NULL,
    `totalPrediccionesAcertadasFeria` INTEGER NOT NULL,
    `totalBaldosasColocadas`          INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);

-- Racha de días jugados. Fila única (id = 1).
-- `ultimaFechaJuegoEpochDay` es el resultado de LocalDate.toEpochDay().
CREATE TABLE IF NOT EXISTS `racha` (
    `id`                       INTEGER NOT NULL,
    `rachaActual`              INTEGER NOT NULL,
    `ultimaFechaJuegoEpochDay` INTEGER,
    PRIMARY KEY(`id`)
);
