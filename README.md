# Sagant Notification Hub

## 1. Precondiciones

- Tener Docker Desktop instalado y corriendo.
- Crear un archivo `.env` en la raíz del proyecto con el siguiente contenido:

```bash
NOTIFICATION_API_KEY=mi-clave-secreta
MAIL_FROM=noreply@sagant.com
MAIL_HOST=host.docker.internal
MAIL_PORT=1025
```

Nota: a efectos prácticos de esta prueba técnica se comparte un ejemplo del `.env` en este README, pero en un entorno de desarrollo o productivo no se deben compartir API keys ni credenciales.

- Para probar el envío de mails se necesita un servidor SMTP de prueba escuchando en el puerto configurado en `MAIL_PORT`. Se utilizó Mailpit.


## 2. Cómo levantar el proyecto

Desde la raíz del proyecto, ejecutar:

```bash
docker compose -f docker-compose.app.yml up --build
```

Una vez levantado, está disponible el siguiente endpoint:

```
POST http://localhost:8080/api/v1/notifications
```

Ejemplo de body:

```json
{
  "recipient": "juan@mail.com",
  "channel": "MAIL",
  "subject": "Test de mail",
  "body": "Prueba con propósito de testeo de funcionamiento de mail",
  "priority": "MEDIUM"
}
```

Para verificar las notificaciones fallidas guardadas en la base de datos:

```bash
docker exec -it sagant-notification-hub psql -U sagant -d notification_hub \
-c "SELECT notification_id, channel, recipient, error_class, error_message, attempts, status, failed_at FROM failed_notifications ORDER BY failed_at DESC;"
```

Para verificar el contenido de la cola, ingresar a http://localhost:8025/


## 3. Decisiones de diseño

**Docker.** Se implemento para que ya venga con la base de datos y el servidor de colas, y no tener que instalar nada adicional.

**Orden de implementación.** La idea inicial fue dejar el endpoint disponible cuanto antes para no bloquear a otros equipos de desarrollo. Por eso se empezó por la recepción de notificaciones, su validación y la autenticación de la petición.

**Autenticación por API key.** Se asumió que la API será consumida por otras APIs y no por usuarios finales, por lo que se optó por autenticación mediante API key.

**RabbitMQ en lugar de Kafka.** En un comienzo se consideró Kafka, pero al no necesitar procesar grandes volúmenes ni hacer procesamiento en streaming, se eligió RabbitMQ, que es más sencillo de implementar y mantener. Antes de implementar el consumidor, se comprobó que los mensajes llegaran correctamente a la cola.

**Consumidores y envío de mails.** Al implementar los consumidores se amplió la longitud del campo destinatario de la notificación y se incorporó `spring-boot-starter-mail` como dependencia.

**Mailpit en lugar de MailHog.** No se pudieron hacer pruebas con MailHog por estar deprecado. Como alternativa rapida se probó con Mailpit y funcionó correctamente. Se establecio un timeout para no bloquear la cola.

**Reintentos.** Se implemento mecanismo de reintentos con un maximo de 3.


## 4. Trade-off y limitaciones

**Varias decisiones fueron tomadas dentro de la consideracion y el scope de la prueba tecnica, de cara a un MVP o servicio real podrian consdierarse otras opciones como optar por Kafka. 
-Uso de Kafka dependiendo del volumen de mensajes y la necesidad de procesamiento en streaming.
-Implementación de un mecanismo de reintentos más sofisticado, como un backoff exponencial o un sistema de colas de reintentos separado. 
-Para evitar que las colas se pierdan al recrear el contenedor, se puede añadir un volumen adicional para RabbitMQ
-Implementación de un sistema de monitoreo y alertas para notificaciones fallidas, agregar Actuator. Uso de Prometheus o Grafana para monitoreo. 
-Definir una purga de notificaciones fallidas ej 30 dias.
-Seguridad: como en caso de fallo la entidad se guarda en una tabla, evaluar caso posibles casos de script-injection
-El servicio fue testeado el happy path de cada tipo de notificacion, con mas tiempo hubiera hecho pruebas mas exhaustivas (mas casos, servicios que responden con error, otros servicios de mail etc).
-Evaluar el termino 'notificaciones fallida', si realmente reprenta una notificación que no se pudo enviar o procesar.

## 5. Consideracion sobre Jakarta EE

Primero siempre se debe evaluar las principales diferencias entre Spring Boot y Jakarta EE.
En springboot el servidor Tomcat ya se encuentra embebido, mientras que en Jakarta EE se debe configurar un servidor de aplicaciones como Wildfly.
En primera instancia seria necesario desactivar Tomcat para que no esta dentro de la aplicacion, Jakarte ya tiene su motor de Servlets y podrian conflictuar.

Para el empaquetado de Jakarta EE se genera en formato WAR.
Se le deberia especificar a Maven que genere un WAR y no JAR.

Jakarta EE necesita un punto de entrada prinicipal o incializador de Servlets. Investigando encontre que es posible hacer que la clase principal SagantNotificationHubApplication extienda de SpringBootServletInitializer.

Otro punto importante es evaluar una posible incompatibilidad de versiones entre Spring Boot y Jakarta EE.
Springboot 3.x usa el espacio de nombres de jakarta.* pero un servidor mas antiguo basado en javax.* nos podria llevarnos a considerar una version mas antigua de Spring Boot 2.x.

