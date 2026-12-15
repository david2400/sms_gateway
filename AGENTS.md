# Verificación local

- El proyecto usa Java 17 y Maven Wrapper. En Windows: `.\mvnw.cmd test` ejecuta la suite; `.\mvnw.cmd -DskipTests compile` compila.
- Las pruebas de Go4Clients usan puertos simulados y MockMvc standalone; no requieren base de datos ni realizan envíos reales. Ejecutarlas con `.\mvnw.cmd "-Dtest=Go4Clients*Test" test`.
- No usar los endpoints reales de envío para verificar refactorizaciones: pueden enviar SMS y generar cargos.
- `ApplicationUseCaseWiringTest` verifica la inyección conjunta de GestionPlatillas, INALAMBRIA, SmsCore y Mock, con motores y puertos simulados y un administrador de transacciones simulado. No inicia MySQL, RabbitMQ ni clientes HTTP reales.
