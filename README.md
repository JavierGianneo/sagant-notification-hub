Para correr la aplicacion se debe tener Docker Desktop instalado y corriendo. 
Luego se debe ejecutar el siguiente comando en la raiz del proyecto:

```bash
  docker compose -f docker-compose.app.yml up --build
```

El siguiente endpoint se encuentra disponible para su consumo
```bash
  POST http://localhost:8080/api/v1/notifications
```