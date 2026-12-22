# MiPlugin - Plugin de Minecraft

Un plugin personalizado para servidores de Minecraft (Paper/Spigot).

## 📋 Requisitos

- **Java 21** o superior
- **Maven 3.8+**
- Servidor: Paper 1.21.x (compatible con Spigot 1.21.x)

## 🔨 Compilar el plugin

```bash
mvn clean package
```

El archivo `.jar` se generará en la carpeta `target/`.

## 📦 Instalación

1. Copia el archivo `MiPlugin-1.0.0.jar` a la carpeta `plugins/` de tu servidor.
2. Reinicia el servidor.
3. ¡Listo!

## 🎮 Comandos

| Comando | Descripción | Permiso |
|---------|-------------|---------|
| `/miplugin` | Muestra un mensaje de bienvenida | `miplugin.use` |
| `/mp` | Alias del comando principal | `miplugin.use` |

## ⚙️ Configuración

Próximamente se agregará un archivo `config.yml` para personalizar el plugin.

## 🛠️ Tecnologías

- Paper API 1.21.4
- Maven
- Java 21
- Adventure API (mensajes con colores)

## 📝 Licencia

Este proyecto es de uso personal/modificación libre.
