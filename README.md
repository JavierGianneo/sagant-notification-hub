Para correr la aplicacion se debe tener Docker Desktop instalado y corriendo.
Generar un archivo .env en la raiz del proyecto con el siguiente contenido:

```bash
  NOTIFICATION_API_KEY=ejemplo-api-key
```

Luego se debe ejecutar el siguiente comando en la raiz del proyecto:
```bash
  docker compose -f docker-compose.app.yml up --build
```


El siguiente endpoint se encuentra disponible para su consumo
```bash
  POST http://localhost:8080/api/v1/notifications
```



En primera instancia la idea fue disponsibilizar el endpoint para que pueda ser consumido y no bloquear otros equipos de desarrollo.
Por lo que se empezo implementando la logica de recepcion de notificaciones, validacion y autenticacion de la peticion mediante un API Key.
Asumi que la api seria consimida por otras apis y no por usuarios finales, por lo opta por autenticacion mediante API-KEY.

Para encolar las notificaciones en un comienzo habia considerado Kafka pero al no necesitar procesar grandes volumenes ni hacer procesamiento en streaming,
opte por utilizar RabbitMQ, que es mas sencillo de implementar y mantener. Antes de implementar la logica del consumidor, se testeo que los mensajes lleguen correctamente a la cola.