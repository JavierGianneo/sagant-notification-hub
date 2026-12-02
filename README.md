Para correr la aplicacion se debe tener Docker Desktop instalado y corriendo.
Generar un archivo .env en la raiz del proyecto con el siguiente contenido:

```bash
  NOTIFICATION_API_KEY=mi-clave-secreta
  MAIL_FROM=noreply@sagant.com
  MAIL_HOST=host.docker.internal
  MAIL_PORT=1025
```
(A efectos practicos de esta prueba tecnica se comparte en este README un ejemplo del archivo .env con variables de entorno, pero en un entorno desarrollo o productivo no se deberian compartir API-KEYs o credenciales)

Luego se debe ejecutar el siguiente comando en la raiz del proyecto:
```bash
  docker compose -f docker-compose.app.yml up --build
```

El siguiente endpoint se encuentra disponible para su consumo

```bash
  POST http://localhost:8080/api/v1/notifications
```
Con el siguiente body de ejemplo
```bash
{
"recipient": "juan@mail.com",
"channel": "MAIL",
"subject" : "Test de mail",
"body": "Prueba con proposito de testeo de funcionamiento de mail",
"priority": "MEDIUM"
}
```


En primera instancia la idea fue disponsibilizar el endpoint para que pueda ser consumido y no bloquear otros equipos de desarrollo.
Por lo que se empezo implementando la logica de recepcion de notificaciones, validacion y autenticacion de la peticion mediante un API Key.
Asumi que la api seria consimida por otras apis y no por usuarios finales, por lo opta por autenticacion mediante API-KEY.

Para encolar las notificaciones en un comienzo habia considerado Kafka pero al no necesitar procesar grandes volumenes ni hacer procesamiento en streaming.
opte por utilizar RabbitMQ, que es mas sencillo de implementar y mantener. Antes de implementar la logica del consumidor, se testeo que los mensajes lleguen correctamente a la cola.

Al implementar los consumidores se opto por ampliar la longitud del recipiente de la notificacion y se incorporo spring-boot-starter-mail como dependencia.

No se puedieron llevar a cabo las pruebas con Mailhog aparentemente porque esta deprecado, sin evaluar en profundidad opte por probar con Mailpit y se puedo testear con exito.
