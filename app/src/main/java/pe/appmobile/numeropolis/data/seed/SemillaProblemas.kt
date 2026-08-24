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
            enunciado = "Se usan 1.2 kg de harina para 5 personas. Hoy vienen 12 personas. ¿Cuánta harina necesitas?",
            parametros = p("cantidadBase" to "1.2", "personasBase" to "5", "personasObjetivo" to "12"), respuesta = p("cantidad" to "2.88")),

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
        ProblemaEntity(barrioId = "feria", dificultad = "FACIL",
            enunciado = "La ruleta tiene 4 espacios rojos y 2 azules. ¿Qué color es más probable que salga?",
            parametros = p("opcionA" to "rojo", "cantidadA" to "4", "opcionB" to "azul", "cantidadB" to "2"), respuesta = p("resultado" to "rojo")),
        ProblemaEntity(barrioId = "feria", dificultad = "FACIL",
            enunciado = "La ruleta tiene 3 espacios verdes y 3 amarillos. ¿Son igual de probables?",
            parametros = p("opcionA" to "verde", "cantidadA" to "3", "opcionB" to "amarillo", "cantidadB" to "3"), respuesta = p("resultado" to "empate")),
        ProblemaEntity(barrioId = "feria", dificultad = "MEDIO",
            enunciado = "5 espacios tienen fruta y 1 espacio tiene premio doble. ¿Qué es más probable que salga?",
            parametros = p("opcionA" to "fruta", "cantidadA" to "5", "opcionB" to "premio", "cantidadB" to "1"), respuesta = p("resultado" to "fruta")),
        ProblemaEntity(barrioId = "feria", dificultad = "MEDIO",
            enunciado = "En 5 giros salió rojo 3 veces. ¿Qué fracción de los giros fue rojo?",
            parametros = p("favorables" to "3", "total" to "5"), respuesta = p("resultado" to "0.6")),
        ProblemaEntity(barrioId = "feria", dificultad = "DIFICIL",
            enunciado = "La ruleta tiene 8 espacios en total y 2 son premio. ¿Cuál es la probabilidad de ganar premio?",
            parametros = p("favorables" to "2", "total" to "8"), respuesta = p("resultado" to "0.25")),
        ProblemaEntity(barrioId = "feria", dificultad = "DIFICIL",
            enunciado = "El historial de la ruleta fue: rojo, azul, rojo, rojo, azul, rojo. ¿Qué color salió más veces?",
            parametros = p("historial" to "rojo,azul,rojo,rojo,azul,rojo"), respuesta = p("resultado" to "rojo")),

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

        // ---------- RADIO: calentamiento con datos de práctica ----------
        ProblemaEntity(barrioId = "radio", dificultad = "FACIL",
            enunciado = "Resolviste 3 retos en el Mercado y 5 en la Panadería. ¿Cuántos retos resolviste en total?",
            parametros = p("a" to "3", "b" to "5"), respuesta = p("resultado" to "8")),
        ProblemaEntity(barrioId = "radio", dificultad = "FACIL",
            enunciado = "De 10 retos, acertaste 8 al primer intento. ¿Qué fracción del total acertaste?",
            parametros = p("aciertos" to "8", "total" to "10"), respuesta = p("resultado" to "0.8")),
        ProblemaEntity(barrioId = "radio", dificultad = "MEDIO",
            enunciado = "El Mercado tiene 4 retos resueltos y la Obra tiene 7. ¿Cuál barrio tiene más progreso?",
            parametros = p("barrioA" to "mercado", "valorA" to "4", "barrioB" to "obra", "valorB" to "7"), respuesta = p("resultado" to "obra")),
        ProblemaEntity(barrioId = "radio", dificultad = "MEDIO",
            enunciado = "Acertaste 6 de 10 retos al primer intento. ¿Qué proporción es esa?",
            parametros = p("aciertos" to "6", "total" to "10"), respuesta = p("resultado" to "0.6")),
        ProblemaEntity(barrioId = "radio", dificultad = "DIFICIL",
            enunciado = "Cuatro barrios tienen 3, 5, 2 y 6 retos resueltos. ¿Cuántos retos resolviste en total?",
            parametros = p("a" to "3", "b" to "5", "c" to "2", "d" to "6"), respuesta = p("resultado" to "16")),
        ProblemaEntity(barrioId = "radio", dificultad = "DIFICIL",
            enunciado = "Resolviste 15 retos y acertaste 12 al primer intento. ¿Qué proporción acertaste?",
            parametros = p("aciertos" to "12", "total" to "15"), respuesta = p("resultado" to "0.8"))
    )
}
