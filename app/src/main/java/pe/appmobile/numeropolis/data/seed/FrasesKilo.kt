package pe.appmobile.numeropolis.data.seed

/**
 * Las frases de Kilo, la paloma mensajera. A veces se le caen los papeles del
 * apuro, así que el aviso llega incompleto — eso obliga a mirar la situación,
 * no a leer la respuesta. Nunca diálogos largos: una frase alcanza.
 */
object FrasesKilo {

    /** Avisos al entrar a un barrio. */
    val avisos = listOf(
        "¡En el Mercado no cuadra el vuelto! Doña Rosa está apurada.",
        "La Panadería necesita la receta lista... ¡y no saben para cuántos!",
        "En la Obra falta calcular la medida. ¡Se les acaba el tiempo!",
        "El bus del Paradero no sabe a qué hora llega. ¡Ayuda, rápido!",
        "En la Feria alguien tiene que adivinar qué sale en la ruleta.",
        "El Almacén tiene las cajas todas revueltas. ¡Hay que repartirlas!",
        "La Plaza necesita las baldosas en el orden correcto.",
        "¡La Radio quiere contar lo que pasó en la ciudad, con datos de verdad!",
        "Me dijeron que faltaban... ¿tres? ¿o treinta? Se me cayó el papel.",
        "Corrí tan rápido que se me olvidó la mitad del mensaje. ¡Vamos igual!"
    )

    /** Al resolver bien. */
    val celebraciones = listOf(
        "¡Eso es! El barrio ya respira distinto.",
        "¡Lo lograste! Un vecino más se muda a tu ciudad.",
        "Perfecto. Así se hace en Numerópolis.",
        "¡Excelente cuenta! Ya puedo volar tranquilo.",
        "Eso mismo necesitaban. ¡Bien hecho!",
        "La ciudad te lo va a agradecer, ya vas a ver.",
        "¡Justo lo que faltaba! Se nota que le pusiste cabeza.",
        "Así avanza Numerópolis: un cálculo a la vez."
    )

    /** Al fallar (nunca "incorrecto" a secas: siempre con pista y sin humillar). */
    val pistasError = listOf(
        "Casi. Fíjate bien en los números antes de responder de nuevo.",
        "No es eso, pero vas por buen camino. Revisa el dato principal.",
        "Ojo con el detalle: algo no encaja. Vuelve a mirarlo con calma.",
        "Todavía no. Prueba de nuevo, esta vez fijándote en cada paso.",
        "Le falta un poquito. Tú puedes, vuelve a intentarlo."
    )

    /** Frases cortas para cuando el niño vuelve a abrir la app otro día. */
    val bienvenidas = listOf(
        "¡Volviste! La ciudad te esperaba.",
        "Justo a tiempo. Hay un nuevo aviso esperándote.",
        "¡Qué bueno verte! Numerópolis sigue creciendo contigo.",
        "Bienvenido de vuelta. ¿Listo para otro reto?"
    )

    /** Frases neutras cuando un barrio se desbloquea. */
    val desbloqueos = listOf(
        "¡Se abrió una calle nueva! Ahora puedes cruzar a otro barrio.",
        "La ciudad creció un poco más. Hay un lugar nuevo por descubrir.",
        "¡Nuevo barrio disponible! Vamos a ver qué necesitan."
    )
}
