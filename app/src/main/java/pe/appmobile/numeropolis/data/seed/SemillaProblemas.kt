package pe.appmobile.numeropolis.data.seed

import pe.appmobile.numeropolis.data.local.CodecParametros
import pe.appmobile.numeropolis.data.local.entity.ProblemaEntity

/**
 * 48 problemas, 6 por barrio (2 fáciles, 2 medios, 2 difíciles). Contexto peruano
 * real: soles, productos y precios verosímiles de la sierra ayacuchana.
 *
 * [ProblemaEntity.parametros] y [ProblemaEntity.respuesta] se codifican con
 * [CodecParametros] y se interpretan en la pantalla de cada barrio, que sabe
 * qué claves esperar porque conoce su propio barrioId.
 */
object SemillaProblemas {

    private fun p(vararg pares: Pair<String, String>) = CodecParametros.codificar(pares.toMap())

    val problemas: List<ProblemaEntity> = listOf(
        // ---------- MERCADO: precio/pago en centimos -> vuelto ----------
        ProblemaEntity(barrioId = "mercado", dificultad = "FACIL",
            enunciado = "Un pan chapla cuesta S/ 0.50. Doña Rosa te paga con una moneda de S/ 1. ¿Cuánto vuelto le das?",
            parametros = p("precio" to "50", "pago" to "100"), respuesta = p("vuelto" to "50")),
        ProblemaEntity(barrioId = "mercado", dificultad = "FACIL",
            enunciado = "Un choclo cuesta S/ 1.50. Te pagan con una moneda de S/ 2. ¿Cuánto es el vuelto?",
            parametros = p("precio" to "150", "pago" to "200"), respuesta = p("vuelto" to "50")),
        ProblemaEntity(barrioId = "mercado", dificultad = "MEDIO",
            enunciado = "La papa que pidió Don Alberto cuesta S/ 3.20. Te paga con un billete de S/ 5. ¿Cuánto vuelto?",
            parametros = p("precio" to "320", "pago" to "500"), respuesta = p("vuelto" to "180")),
        ProblemaEntity(barrioId = "mercado", dificultad = "MEDIO",
            enunciado = "El queso cuesta S/ 7.50. Pagan con un billete de S/ 10. ¿Cuánto vuelto das?",
            parametros = p("precio" to "750", "pago" to "1000"), respuesta = p("vuelto" to "250")),
        ProblemaEntity(barrioId = "mercado", dificultad = "DIFICIL",
            enunciado = "2 kilos de papa a S/ 2.30 el kilo suman S/ 4.60. Te pagan con un billete de S/ 10 y una moneda de S/ 2. ¿Cuánto vuelto das?",
            parametros = p("precio" to "460", "pago" to "1200"), respuesta = p("vuelto" to "740")),
        ProblemaEntity(barrioId = "mercado", dificultad = "DIFICIL",
            enunciado = "La cuenta completa del mercado de Doña Rosa es S/ 23.50. Te paga con un billete de S/ 50. ¿Cuánto vuelto das?",
            parametros = p("precio" to "2350", "pago" to "5000"), respuesta = p("vuelto" to "2650")),

        // ---------- PANADERÍA: escalar receta ----------
        ProblemaEntity(barrioId = "panaderia", dificultad = "FACIL",
            enunciado = "Para 4 personas la receta de pan chapla usa 2 kg de harina. Hoy vienen 8 personas. ¿Cuánta harina necesitas?",
            parametros = p("cantidadBase" to "2.0", "personasBase" to "4", "personasObjetivo" to "8"), respuesta = p("cantidad" to "4.0")),
        ProblemaEntity(barrioId = "panaderia", dificultad = "FACIL",
            enunciado = "Se usa 1 huevo por cada 2 personas. Hoy son 6 personas. ¿Cuántos huevos necesitas?",
            parametros = p("cantidadBase" to "1.0", "personasBase" to "2", "personasObjetivo" to "6"), respuesta = p("cantidad" to "3.0")),
        ProblemaEntity(barrioId = "panaderia", dificultad = "MEDIO",
            enunciado = "La receta usa 3 tazas de azúcar para 6 personas. Hoy son 9 personas. ¿Cuántas tazas de azúcar necesitas?",
            parametros = p("cantidadBase" to "3.0", "personasBase" to "6", "personasObjetivo" to "9"), respuesta = p("cantidad" to "4.5")),
        ProblemaEntity(barrioId = "panaderia", dificultad = "MEDIO",
            enunciado = "Se necesitan 0.5 litros de leche para 4 personas. Hoy son 10 personas. ¿Cuántos litros necesitas?",
            parametros = p("cantidadBase" to "0.5", "personasBase" to "4", "personasObjetivo" to "10"), respuesta = p("cantidad" to "1.25")),
        ProblemaEntity(barrioId = "panaderia", dificultad = "DIFICIL",
            enunciado = "La receta usa 5 cucharadas de manteca para 4 personas. Hoy solo vienen 3 personas. ¿Cuántas cucharadas necesitas?",
            parametros = p("cantidadBase" to "5.0", "personasBase" to "4", "personasObjetivo" to "3"), respuesta = p("cantidad" to "3.75")),
        ProblemaEntity(barrioId = "panaderia", dificultad = "DIFICIL",
            enunciado = "Se usan 1.25 kg de harina para 5 personas. Hoy vienen 12 personas. ¿Cuánta harina necesitas?",
            parametros = p("cantidadBase" to "1.25", "personasBase" to "5", "personasObjetivo" to "12"), respuesta = p("cantidad" to "3.0")),

        // ---------- OBRA: perimetro/area ----------
        ProblemaEntity(barrioId = "obra", dificultad = "FACIL",
            enunciado = "El corral mide 4 metros de largo por 3 de ancho. ¿Cuántos metros de cerco necesitas para rodearlo (perímetro)?",
            parametros = p("largo" to "4", "ancho" to "3", "tipo" to "perimetro"), respuesta = p("valor" to "14")),
        ProblemaEntity(barrioId = "obra", dificultad = "FACIL",
            enunciado = "La base mide 5 metros de largo por 2 de ancho. ¿Cuántos metros cuadrados de área tiene?",
            parametros = p("largo" to "5", "ancho" to "2", "tipo" to "area"), respuesta = p("valor" to "10")),
        ProblemaEntity(barrioId = "obra", dificultad = "MEDIO",
            enunciado = "El muro que vas a levantar mide 6 metros de largo por 4 de alto. ¿Cuál es su perímetro?",
            parametros = p("largo" to "6", "ancho" to "4", "tipo" to "perimetro"), respuesta = p("valor" to "20")),
        ProblemaEntity(barrioId = "obra", dificultad = "MEDIO",
            enunciado = "El patio mide 7 metros de largo por 5 de ancho. ¿Cuál es su área?",
            parametros = p("largo" to "7", "ancho" to "5", "tipo" to "area"), respuesta = p("valor" to "35")),
        ProblemaEntity(barrioId = "obra", dificultad = "DIFICIL",
            enunciado = "El cimiento mide 9 metros de largo por 6 de ancho. ¿Cuántos metros de perímetro tiene?",
            parametros = p("largo" to "9", "ancho" to "6", "tipo" to "perimetro"), respuesta = p("valor" to "30")),
        ProblemaEntity(barrioId = "obra", dificultad = "DIFICIL",
            enunciado = "El piso nuevo mide 8 metros por 8 metros. ¿Cuántos metros cuadrados de área tiene?",
            parametros = p("largo" to "8", "ancho" to "8", "tipo" to "area"), respuesta = p("valor" to "64")),

        // ---------- PARADERO: horarios ----------
        ProblemaEntity(barrioId = "paradero", dificultad = "FACIL",
            enunciado = "El bus sale a las 7:00 y el viaje demora 15 minutos. ¿A qué hora llega?",
            parametros = p("h" to "7", "m" to "0", "minutos" to "15"), respuesta = p("h" to "7", "m" to "15")),
        ProblemaEntity(barrioId = "paradero", dificultad = "FACIL",
            enunciado = "Sale a las 8:30 y demora 20 minutos. ¿A qué hora llega?",
            parametros = p("h" to "8", "m" to "30", "minutos" to "20"), respuesta = p("h" to "8", "m" to "50")),
        ProblemaEntity(barrioId = "paradero", dificultad = "MEDIO",
            enunciado = "Sale a las 9:45 y demora 40 minutos. ¿A qué hora llega?",
            parametros = p("h" to "9", "m" to "45", "minutos" to "40"), respuesta = p("h" to "10", "m" to "25")),
        ProblemaEntity(barrioId = "paradero", dificultad = "MEDIO",
            enunciado = "Sale a las 14:50 y demora 25 minutos. ¿A qué hora llega?",
            parametros = p("h" to "14", "m" to "50", "minutos" to "25"), respuesta = p("h" to "15", "m" to "15")),
        ProblemaEntity(barrioId = "paradero", dificultad = "DIFICIL",
            enunciado = "El último bus sale a las 23:40 y demora 35 minutos. ¿A qué hora llega, aunque cruce la medianoche?",
            parametros = p("h" to "23", "m" to "40", "minutos" to "35"), respuesta = p("h" to "0", "m" to "15")),
        ProblemaEntity(barrioId = "paradero", dificultad = "DIFICIL",
            enunciado = "Sale a las 22:15 y demora 100 minutos. ¿A qué hora llega?",
            parametros = p("h" to "22", "m" to "15", "minutos" to "100"), respuesta = p("h" to "23", "m" to "55")),

        // ---------- FERIA: probabilidad ----------
        // Esquema único para los seis: dos opciones con su cantidad de espacios,
        // y cuántos giros reales se harán en el experimento. La respuesta siempre
        // es opcionA, opcionB o "empate" — las tres se pueden tocar en pantalla.
        ProblemaEntity(barrioId = "feria", dificultad = "FACIL",
            enunciado = "La ruleta tiene 4 espacios rojos y 2 azules. ¿Qué color crees que saldrá más veces?",
            parametros = p("opcionA" to "rojo", "cantidadA" to "4", "opcionB" to "azul", "cantidadB" to "2", "giros" to "10"),
            respuesta = p("resultado" to "rojo")),
        ProblemaEntity(barrioId = "feria", dificultad = "FACIL",
            enunciado = "La ruleta tiene 3 espacios verdes y 3 amarillos. ¿Cuál saldrá más veces?",
            parametros = p("opcionA" to "verde", "cantidadA" to "3", "opcionB" to "amarillo", "cantidadB" to "3", "giros" to "10"),
            respuesta = p("resultado" to "empate")),
        ProblemaEntity(barrioId = "feria", dificultad = "MEDIO",
            enunciado = "5 espacios tienen fruta y 1 tiene premio doble. ¿Qué saldrá más veces?",
            parametros = p("opcionA" to "fruta", "cantidadA" to "5", "opcionB" to "premio", "cantidadB" to "1", "giros" to "12"),
            respuesta = p("resultado" to "fruta")),
        ProblemaEntity(barrioId = "feria", dificultad = "MEDIO",
            enunciado = "Hay 2 espacios de estrella y 6 de luna. ¿Cuál saldrá más veces?",
            parametros = p("opcionA" to "estrella", "cantidadA" to "2", "opcionB" to "luna", "cantidadB" to "6", "giros" to "12"),
            respuesta = p("resultado" to "luna")),
        ProblemaEntity(barrioId = "feria", dificultad = "DIFICIL",
            enunciado = "La ruleta tiene 7 espacios de maíz y 5 de papa. Están parecidos, pero ¿cuál saldrá más?",
            parametros = p("opcionA" to "maiz", "cantidadA" to "7", "opcionB" to "papa", "cantidadB" to "5", "giros" to "16"),
            respuesta = p("resultado" to "maiz")),
        ProblemaEntity(barrioId = "feria", dificultad = "DIFICIL",
            enunciado = "6 espacios de sol y 6 de luna. Gira y fíjate: ¿alguno saldrá más veces a la larga?",
            parametros = p("opcionA" to "sol", "cantidadA" to "6", "opcionB" to "luna", "cantidadB" to "6", "giros" to "16"),
            respuesta = p("resultado" to "empate")),

        // ---------- ALMACÉN: agrupar / repartir ----------
        ProblemaEntity(barrioId = "almacen", dificultad = "FACIL",
            enunciado = "Hay 12 cajas y 3 camiones. Reparte las cajas en partes iguales, sin que sobre ninguna. ¿Cuántas cajas van en cada camión?",
            parametros = p("total" to "12", "grupos" to "3"), respuesta = p("resultado" to "4")),
        ProblemaEntity(barrioId = "almacen", dificultad = "FACIL",
            enunciado = "Hay 20 cajas para acomodar en filas de 5. ¿Cuántas filas completas se forman?",
            parametros = p("total" to "20", "grupos" to "5"), respuesta = p("resultado" to "4")),
        ProblemaEntity(barrioId = "almacen", dificultad = "MEDIO",
            enunciado = "Hay 18 cajas y 6 camiones. Repártelas sin que sobre ninguna. ¿Cuántas por camión?",
            parametros = p("total" to "18", "grupos" to "6"), respuesta = p("resultado" to "3")),
        ProblemaEntity(barrioId = "almacen", dificultad = "MEDIO",
            enunciado = "Hay 24 cajas en filas de 8. ¿Cuántas filas completas forman?",
            parametros = p("total" to "24", "grupos" to "8"), respuesta = p("resultado" to "3")),
        ProblemaEntity(barrioId = "almacen", dificultad = "DIFICIL",
            enunciado = "Hay 35 cajas y 5 camiones. Repártelas sin que sobre ninguna. ¿Cuántas por camión?",
            parametros = p("total" to "35", "grupos" to "5"), respuesta = p("resultado" to "7")),
        ProblemaEntity(barrioId = "almacen", dificultad = "DIFICIL",
            enunciado = "Hay 42 cajas en filas de 7. ¿Cuántas filas completas forman?",
            parametros = p("total" to "42", "grupos" to "7"), respuesta = p("resultado" to "6")),

        // ---------- PLAZA: patrones ----------
        ProblemaEntity(barrioId = "plaza", dificultad = "FACIL",
            enunciado = "Las baldosas siguen el patrón 2, 4, 6... ¿Qué número sigue?",
            parametros = p("secuencia" to "2,4,6"), respuesta = p("resultado" to "8")),
        ProblemaEntity(barrioId = "plaza", dificultad = "FACIL",
            enunciado = "El patrón es 5, 10, 15... ¿Qué número sigue?",
            parametros = p("secuencia" to "5,10,15"), respuesta = p("resultado" to "20")),
        ProblemaEntity(barrioId = "plaza", dificultad = "MEDIO",
            enunciado = "El patrón es 3, 7, 11... ¿Qué número sigue?",
            parametros = p("secuencia" to "3,7,11"), respuesta = p("resultado" to "15")),
        ProblemaEntity(barrioId = "plaza", dificultad = "MEDIO",
            enunciado = "El patrón va bajando: 20, 17, 14... ¿Qué número sigue?",
            parametros = p("secuencia" to "20,17,14"), respuesta = p("resultado" to "11")),
        ProblemaEntity(barrioId = "plaza", dificultad = "DIFICIL",
            enunciado = "El patrón es 1, 4, 7, 10... ¿Qué número sigue?",
            parametros = p("secuencia" to "1,4,7,10"), respuesta = p("resultado" to "13")),
        ProblemaEntity(barrioId = "plaza", dificultad = "DIFICIL",
            enunciado = "El patrón va bajando: 50, 44, 38... ¿Qué número sigue?",
            parametros = p("secuencia" to "50,44,38"), respuesta = p("resultado" to "32")),

        // ---------- RADIO MUNICIPAL: el boletín con datos reales ----------
        // Aquí no hay números escritos a mano: cada reto se resuelve contra lo que
        // el niño hizo de verdad en los otros barrios, leído de Room en el momento.
        // El parámetro "tipo" le dice a la pantalla qué dato tiene que reconstruir,
        // y "posicion" cuál de los barrios con progreso le toca a este reto.
        ProblemaEntity(barrioId = "radio", dificultad = "FACIL",
            enunciado = "Para el boletín: ¿cuántos retos resolviste en este barrio? Sube la barra hasta el número correcto.",
            parametros = p("tipo" to "barra", "posicion" to "0"), respuesta = p("tipo" to "barra")),
        ProblemaEntity(barrioId = "radio", dificultad = "FACIL",
            enunciado = "Ahora la barra del segundo barrio. ¿Cuántos retos llevas ahí?",
            parametros = p("tipo" to "barra", "posicion" to "1"), respuesta = p("tipo" to "barra")),
        ProblemaEntity(barrioId = "radio", dificultad = "MEDIO",
            enunciado = "Sigue el tercer barrio del boletín. Reconstruye su barra.",
            parametros = p("tipo" to "barra", "posicion" to "2"), respuesta = p("tipo" to "barra")),
        ProblemaEntity(barrioId = "radio", dificultad = "MEDIO",
            enunciado = "Y el cuarto barrio. ¿Cuántos retos resolviste ahí?",
            parametros = p("tipo" to "barra", "posicion" to "3"), respuesta = p("tipo" to "barra")),
        ProblemaEntity(barrioId = "radio", dificultad = "DIFICIL",
            enunciado = "Titular del boletín: sumando toda la ciudad, ¿cuántos retos llevas resueltos en total?",
            parametros = p("tipo" to "total", "posicion" to "0"), respuesta = p("tipo" to "total")),
        ProblemaEntity(barrioId = "radio", dificultad = "DIFICIL",
            enunciado = "Última cifra: ¿cuántos de todos esos retos acertaste al primer intento?",
            parametros = p("tipo" to "aciertos", "posicion" to "0"), respuesta = p("tipo" to "aciertos"))
    )
}
