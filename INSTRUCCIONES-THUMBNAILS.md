# Configuración de Generación Automática de Thumbnails en DSpace 9

## Resumen
Esta configuración permite que DSpace 9 genere automáticamente los thumbnails (portadas) de los artículos, similar a como funcionaba en DSpace 6.

---

## Archivos Creados

### 1. `/dspace/bin/generate-thumbnails.sh`
Script que ejecuta el proceso de generación de thumbnails para items nuevos/modificados en las últimas 24 horas.

### 2. `dspace-thumbnail-cron-setup.sh` 
Script de instalación automática que configura todo el sistema.

---

## Instalación en Servidor Linux

### Opción A: Instalación Automática (Recomendada)

1. **Subir los archivos al servidor Linux:**
   ```bash
   # Copiar generate-thumbnails.sh al servidor
   scp generate-thumbnails.sh root@tu-servidor:/dspace/bin/
   
   # Copiar script de configuración
   scp dspace-thumbnail-cron-setup.sh root@tu-servidor:/tmp/
   ```

2. **Conectarse al servidor como root:**
   ```bash
   ssh root@tu-servidor
   ```

3. **Ejecutar el script de configuración:**
   ```bash
   cd /tmp
   chmod +x dspace-thumbnail-cron-setup.sh
   ./dspace-thumbnail-cron-setup.sh
   ```

4. **Listo!** El sistema está configurado y funcionando.

---

### Opción B: Instalación Manual

Si prefieres hacerlo paso a paso:

1. **Subir el script al servidor:**
   ```bash
   scp generate-thumbnails.sh root@tu-servidor:/dspace/bin/
   ```

2. **Conectarse al servidor:**
   ```bash
   ssh root@tu-servidor
   ```

3. **Dar permisos de ejecución:**
   ```bash
   chmod +x /dspace/bin/generate-thumbnails.sh
   ```

4. **Configurar el cron job:**
   ```bash
   crontab -e
   ```
   
   Agregar esta línea al final del archivo:
   ```
   # Generar thumbnails diariamente a medianoche
   0 0 * * * /dspace/bin/generate-thumbnails.sh
   ```
   
   Guardar y salir (Ctrl+X, luego Y, luego Enter en nano)

5. **Verificar configuración:**
   ```bash
   crontab -l
   ```

6. **Probar ejecución manual:**
   ```bash
   /dspace/bin/generate-thumbnails.sh
   ```

---

## Configuración

### Horario de Ejecución
- **Actual:** Diariamente a las 00:00 hrs (medianoche)
- **Cron expression:** `0 0 * * *`

### Modificar Horario
Si deseas cambiar el horario, edita el crontab:
```bash
crontab -e
```

Ejemplos de horarios:
- `0 2 * * *` - Diariamente a las 2:00 AM
- `0 */6 * * *` - Cada 6 horas
- `0 0 * * 0` - Solo los domingos a medianoche
- `0 0 * * 1-5` - De lunes a viernes a medianoche

---

## Funcionamiento

### ¿Qué hace el script?
1. Identifica items nuevos o modificados en las últimas 24 horas
2. Ejecuta `dspace filter-media` solo para esos items
3. Genera thumbnails automáticamente:
   - Imágenes → JPEG thumbnail
   - PDFs → JPEG thumbnail de la primera página
4. Registra todo en logs
5. Limpia logs antiguos (mantiene últimos 30 días)

### Ventajas
✅ **Eficiente:** Solo procesa items nuevos, no todo el repositorio  
✅ **Automático:** Se ejecuta sin intervención manual  
✅ **Logs:** Registra toda la actividad  
✅ **Mantenimiento:** Limpia logs antiguos automáticamente

---

## Logs

### Ubicación
```
/dspace/log/filter-media-YYYYMMDD.log
```

### Ver logs en tiempo real
```bash
tail -f /dspace/log/filter-media-$(date +\%Y\%m\%d).log
```

### Ver logs de fechas específicas
```bash
# Logs de hoy
cat /dspace/log/filter-media-$(date +\%Y\%m\%d).log

# Logs de ayer
cat /dspace/log/filter-media-$(date -d "yesterday" +\%Y\%m\%d).log

# Listar todos los logs
ls -lh /dspace/log/filter-media-*.log
```

---

## Comandos Útiles

### Ver configuración del cron
```bash
crontab -l
```

### Editar configuración del cron
```bash
crontab -e
```

### Ejecutar manualmente (probar)
```bash
/dspace/bin/generate-thumbnails.sh
```

### Ejecutar para items específicos
```bash
# Procesar solo un item
/dspace/bin/dspace filter-media -i 123456789/12345

# Procesar toda una colección
/dspace/bin/dspace filter-media -i 123456789/67890

# Forzar regeneración de todos los thumbnails
/dspace/bin/dspace filter-media -f
```

### Ver estado del servicio cron
```bash
systemctl status cron
```

---

## Verificación Post-Instalación

### 1. Verificar que el script existe
```bash
ls -lh /dspace/bin/generate-thumbnails.sh
```
Debería mostrar: `-rwxr-xr-x` (permisos de ejecución)

### 2. Verificar cron configurado
```bash
crontab -l | grep generate-thumbnails
```
Debería mostrar: `0 0 * * * /dspace/bin/generate-thumbnails.sh`

### 3. Probar ejecución manual
```bash
/dspace/bin/generate-thumbnails.sh
echo "Código de salida: $?"
```
Código de salida debe ser `0` (éxito)

### 4. Verificar que se creó el log
```bash
ls -lh /dspace/log/filter-media-$(date +\%Y\%m\%d).log
cat /dspace/log/filter-media-$(date +\%Y\%m\%d).log
```

---

## Solución de Problemas

### El script no se ejecuta automáticamente

1. **Verificar que cron está corriendo:**
   ```bash
   systemctl status cron
   # O en algunos sistemas:
   systemctl status crond
   ```

2. **Verificar logs de cron:**
   ```bash
   grep CRON /var/log/syslog
   # O en CentOS/RHEL:
   grep CRON /var/log/cron
   ```

3. **Verificar permisos:**
   ```bash
   ls -l /dspace/bin/generate-thumbnails.sh
   ```

### Los thumbnails no se generan

1. **Verificar que los filtros están habilitados en dspace.cfg:**
   ```bash
   grep "filter.plugins" /dspace/config/dspace.cfg
   ```
   Debe incluir: `JPEG Thumbnail` y `PDFBox JPEG Thumbnail`

2. **Probar ejecución manual con verbose:**
   ```bash
   /dspace/bin/dspace filter-media -v -d $(date -d "yesterday" +\%Y-\%m-\%d)
   ```

3. **Revisar logs de error:**
   ```bash
   tail -100 /dspace/log/filter-media-$(date +\%Y\%m\%d).log
   ```

### Permisos insuficientes

Si hay errores de permisos, verificar:
```bash
# Propietario de archivos DSpace
ls -l /dspace/

# Cambiar propietario si es necesario (ajustar según tu configuración)
chown -R dspace:dspace /dspace/assetstore
chown -R dspace:dspace /dspace/log
```

---

## Desinstalación

Si deseas remover la configuración:

1. **Remover del crontab:**
   ```bash
   crontab -e
   # Eliminar la línea: 0 0 * * * /dspace/bin/generate-thumbnails.sh
   ```

2. **Eliminar script:**
   ```bash
   rm /dspace/bin/generate-thumbnails.sh
   ```

3. **Eliminar logs (opcional):**
   ```bash
   rm /dspace/log/filter-media-*.log
   ```

---

## Notas Importantes

⚠️ **Primera ejecución:** Si tienes items sin thumbnails, ejecuta manualmente una vez con `-f`:
```bash
/dspace/bin/dspace filter-media -f
```

⚠️ **Recursos del servidor:** La generación de thumbnails puede consumir CPU. Si tienes muchos items, considera ejecutar en horarios de baja actividad.

⚠️ **Formatos soportados:**
- **Imágenes:** JPG, PNG, GIF, BMP, TIFF
- **Documentos:** PDF (requiere PDFBox)
- **Videos:** Requiere ImageMagick + ffmpeg (configuración adicional)

---

## Soporte

Para más información sobre media filters en DSpace:
- Documentación oficial: https://wiki.lyrasis.org/display/DSDOC9x/Media+Filters
- Repositorio GitHub: https://github.com/DSpace/DSpace

---

**Fecha de creación:** Diciembre 2025  
**DSpace Version:** 9.x  
**Sistema Operativo:** Linux

