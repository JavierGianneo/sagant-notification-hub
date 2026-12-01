Para correr la aplicacion se debe tener Docker Desktop instalado y corriendo. 
Luego se debe ejecutar el siguiente comando en la raiz del proyecto:

```bash
  docker compose -f docker-compose.app.yml up --build
```

El siguiente endpoint se encuentra disponible para su consumo
```bash
  POST http://localhost:8080/api/v1/notifications
```



En primera instancia la idea es disponsibilizar el endpoint para que pueda ser consumido y no bloquear otros equipos de desarrollo.
Por lo que se empezo implementando la logica de recepcion de notificaciones, validacion y autenticacion de la peticion mediante un API Key.


```bash
  x-api-key: ${NOTIFICATION_API_KEY}
```