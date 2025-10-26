# 🦷 Sistema de Gestión Clínica Odontológica

Sistema web completo para la gestión integral de clínicas odontológicas, desarrollado con **Jakarta EE**, **JSF**, **PrimeFaces** y **PostgreSQL**.

## 🚀 Características Principales

### 👥 Gestión de Usuarios
- **Roles diferenciados**: Administrador, Odontólogo, Recepcionista
- **Autenticación segura** con hash SHA-256
- **Sesiones de 24 horas** para trabajo continuo
- **Control de acceso** basado en roles

### 👨‍⚕️ Gestión de Pacientes
- **Registro completo** de información personal y médica
- **Historial clínico** detallado
- **Gestión de archivos** (radiografías, fotografías, documentos)
- **Búsqueda avanzada** y filtros

### 📅 Sistema de Citas
- **Agenda visual** por odontólogo
- **Estados de cita**: Programada, Confirmada, Completada, Cancelada
- **Asignación automática** de tratamientos
- **Notificaciones** y recordatorios

### 💰 Facturación
- **Generación automática** de facturas
- **Control de pagos** y saldos pendientes
- **Múltiples métodos de pago**
- **Reportes financieros**

### 📊 Dashboard y Reportes
- **Métricas en tiempo real**
- **Gráficas interactivas** con Chart.js
- **Reportes de pacientes, tratamientos, ingresos y citas**
- **Exportación a PDF** con JasperReports

### 🔔 Sistema de Notificaciones
- **Notificaciones en tiempo real**
- **Diferentes tipos**: Sistema, Citas, Facturas, Recordatorios
- **Niveles de prioridad**
- **Panel centralizado**

## 🛠️ Tecnologías Utilizadas

### Backend
- **Jakarta EE 10** - Framework empresarial
- **JSF 4.0** - Framework de interfaz de usuario
- **PrimeFaces 10** - Componentes UI avanzados
- **Hibernate 6.4** - ORM para persistencia
- **CDI** - Inyección de dependencias
- **JasperReports** - Generación de reportes

### Frontend
- **HTML5 / CSS3** - Estructura y estilos
- **JavaScript ES6** - Interactividad
- **Chart.js** - Gráficas interactivas
- **Responsive Design** - Adaptable a dispositivos

### Base de Datos
- **PostgreSQL 15+** - Base de datos principal
- **Flyway** - Migraciones de BD (opcional)

### Servidor de Aplicaciones
- **WildFly 30+** - Servidor Jakarta EE
- **Maven 3.9+** - Gestión de dependencias

## 📋 Requisitos del Sistema

### Software Requerido
- **Java 21+** (OpenJDK o Oracle JDK)
- **Maven 3.9+**
- **PostgreSQL 15+**
- **WildFly 30+**

### Hardware Mínimo
- **RAM**: 4 GB (8 GB recomendado)
- **Disco**: 2 GB libres
- **CPU**: Dual-core 2.0 GHz

## 🚀 Instalación y Configuración

### 1. Preparar la Base de Datos

```sql
-- Crear base de datos
CREATE DATABASE clinicasonrisa;
CREATE USER clinica_user WITH PASSWORD 'tu_password';
GRANT ALL PRIVILEGES ON DATABASE clinicasonrisa TO clinica_user;

-- Ejecutar el script de base de datos
\i database.sql
```

### 2. Configurar Variables de Entorno

Crear archivo `src/main/resources/config/.env`:

```properties
# Configuración de Base de Datos
DB_DRIVER=org.postgresql.Driver
DB_URL=jdbc:postgresql://localhost:5432/clinicasonrisa
DB_USER=clinica_user
DB_PASSWORD=tu_password

# Configuración de Hibernate
HIBERNATE_DIALECT=org.hibernate.dialect.PostgreSQLDialect
HIBERNATE_DDL=update
HIBERNATE_SHOW_SQL=false
HIBERNATE_FORMAT_SQL=true
```

### 3. Compilar y Desplegar

```bash
# Compilar el proyecto
mvn clean package

# Copiar WAR a WildFly
cp target/ExamenFinal.war $WILDFLY_HOME/standalone/deployments/

# Iniciar WildFly
$WILDFLY_HOME/bin/standalone.sh
```

### 4. Acceder al Sistema

- **URL**: http://localhost:8080/ExamenFinal
- **Puerto**: 8080 (por defecto de WildFly)

## 👤 Usuarios de Prueba

| Usuario | Contraseña | Rol | Descripción |
|---------|------------|-----|-------------|
| `admin` | `123456` | 👨‍💼 Administrador | Acceso completo al sistema |
| `dr.martinez` | `123456` | 👨‍⚕️ Odontólogo | Gestión de pacientes y citas |
| `dra.lopez` | `123456` | 👩‍⚕️ Odontóloga | Gestión de pacientes y citas |
| `recepcion1` | `123456` | 👩‍💻 Recepcionista | Gestión de agenda y facturación |

## 📱 Funcionalidades por Rol

### 👨‍💼 Administrador
- ✅ Dashboard completo con métricas
- ✅ Gestión de usuarios del sistema
- ✅ Configuración de tratamientos y especialidades
- ✅ Reportes financieros y estadísticas
- ✅ Gestión de odontólogos
- ✅ Acceso a todas las funcionalidades

### 👨‍⚕️ Odontólogo
- ✅ Agenda personal de citas
- ✅ Gestión de pacientes asignados
- ✅ Historial clínico y archivos
- ✅ Registro de tratamientos
- ✅ Notificaciones de citas

### 👩‍💻 Recepcionista
- ✅ Gestión de citas y agenda
- ✅ Registro de pacientes
- ✅ Facturación y pagos
- ✅ Atención al cliente
- ✅ Reportes básicos

## 🔧 Configuración Avanzada

### Personalizar Timeout de Sesión
```java
// En SessionService.java
private static final int SESSION_TIMEOUT_MINUTES = 1440; // 24 horas
```

### Configurar Reportes
Los reportes se encuentran en `src/main/resources/reportes/` y utilizan JasperReports para generar PDFs.

### Personalizar Notificaciones
El sistema incluye un motor de notificaciones configurable en `NotificacionService.java`.

## 📊 Estructura del Proyecto

```
src/
├── main/
│   ├── java/com/proyectofinal/examenfinal/
│   │   ├── controllers/     # Managed Beans (JSF)
│   │   ├── services/        # Lógica de negocio
│   │   ├── repositories/    # Acceso a datos
│   │   ├── models/          # Entidades JPA
│   │   ├── security/        # Autenticación y autorización
│   │   ├── config/          # Configuración
│   │   └── enums/           # Enumeraciones
│   ├── resources/
│   │   ├── config/          # Archivos de configuración
│   │   ├── reportes/        # Plantillas JasperReports
│   │   └── META-INF/        # Configuración JPA
│   └── webapp/
│       ├── templates/       # Plantillas JSF
│       ├── components/      # Componentes reutilizables
│       └── *.xhtml          # Páginas JSF
database.sql                 # Script de base de datos
pom.xml                     # Configuración Maven
```

## 🐛 Solución de Problemas

### Error de Conexión a Base de Datos
1. Verificar que PostgreSQL esté ejecutándose
2. Comprobar credenciales en `.env`
3. Verificar que la base de datos existe

### Problemas de Despliegue
1. Verificar que WildFly esté ejecutándose
2. Comprobar logs en `$WILDFLY_HOME/standalone/log/server.log`
3. Verificar que el puerto 8080 esté disponible

### Problemas de Login
1. Verificar usuarios en la base de datos
2. Comprobar que las contraseñas estén hasheadas correctamente
3. Verificar configuración de sesiones

## 📈 Roadmap

### Próximas Funcionalidades
- [ ] **API REST** para integración móvil
- [ ] **Módulo de inventario** de materiales
- [ ] **Sistema de backup** automático
- [ ] **Integración con WhatsApp** para recordatorios
- [ ] **Dashboard móvil** responsivo
- [ ] **Módulo de contabilidad** avanzada

## 🤝 Contribución

Este es un proyecto educativo desarrollado como parte de un examen técnico. Las contribuciones son bienvenidas para mejorar la funcionalidad y agregar nuevas características.

## 📄 Licencia

Este proyecto es de uso educativo y demostrativo. Desarrollado como **Proyecto Final** de evaluación técnica.

## 📞 Soporte

Para soporte técnico o consultas sobre el sistema:
- **Email**: proyectofinal@example.com
- **Documentación**: Incluida en el código fuente
- **Issues**: Reportar problemas en el repositorio

---

**Sistema de Gestión Clínica Odontológica v1.0**  
*Desarrollado con ❤️ usando Jakarta EE y tecnologías modernas*