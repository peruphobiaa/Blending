# MiPlugin - Plugin de Minecraft 26.3

Un plugin personalizado para servidores de Minecraft Paper 26.3.

## 📋 Requisitos

- **Java 25** o superior
- **Maven 3.8+**
- Servidor: **Paper 26.3** (compatible con Spigot 26.3)

## 🔨 Compilar el plugin

```bash
mvn clean package
```

El archivo `.jar` se generará en la carpeta `target/`.

## 📦 Instalación

1. Descarga el archivo `target/MiPlugin-1.0.0.jar`
2. Copia el `.jar` a la carpeta `plugins/` de tu servidor Paper 26.3
3. Reinicia el servidor
4. ¡Listo!

## 🎮 Comandos

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/miplugin` | Muestra un mensaje de bienvenida | `miplugin.use` |
| `/mp` | Alias del comando principal | `miplugin.use` |

## ⚙️ Configuración

Próximamente se agregará un archivo `config.yml` para personalizar el plugin.

## 🛠️ Tecnologías

- Paper API 26.3
- Maven
- Java 25
- Adventure API (mensajes con colores)

## 📝 Licencia

Este proyecto es de uso personal/modificación libre.
