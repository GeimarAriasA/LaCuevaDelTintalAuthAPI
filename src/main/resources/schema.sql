-- Tabla de cuentas del servicio web de autenticacion.
-- Se crea automaticamente al iniciar la aplicacion si todavia no existe.
-- La contrasena se guarda cifrada con BCrypt (nunca en texto plano).
CREATE TABLE IF NOT EXISTS usuario_servicio (
    id_usuario      INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario  VARCHAR(30)  NOT NULL UNIQUE,
    contrasena      VARCHAR(100) NOT NULL,
    fecha_registro  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
