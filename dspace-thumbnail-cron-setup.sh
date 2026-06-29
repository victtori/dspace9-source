#!/bin/bash
# Script de configuración para automatizar la generación de thumbnails en DSpace 9
# Ejecutar este script en el servidor Linux como root

echo "================================================"
echo "Configuración de Generación Automática de Thumbnails"
echo "DSpace 9 - Instalación en /dspace"
echo "================================================"
echo ""

# 1. Dar permisos de ejecución al script
echo "[1/4] Asignando permisos de ejecución al script..."
chmod +x /dspace/bin/generate-thumbnails.sh
if [ $? -eq 0 ]; then
    echo "✓ Permisos asignados correctamente"
else
    echo "✗ Error al asignar permisos"
    exit 1
fi
echo ""

# 2. Verificar que el script existe y es ejecutable
echo "[2/4] Verificando script..."
if [ -x /dspace/bin/generate-thumbnails.sh ]; then
    echo "✓ Script verificado correctamente"
else
    echo "✗ El script no existe o no es ejecutable"
    exit 1
fi
echo ""

# 3. Agregar entrada al crontab
echo "[3/4] Configurando cron job..."
# Verificar si ya existe la entrada
if crontab -l 2>/dev/null | grep -q "generate-thumbnails.sh"; then
    echo "⚠ Ya existe una entrada en crontab para generate-thumbnails.sh"
    echo "Entrada actual:"
    crontab -l | grep "generate-thumbnails.sh"
else
    # Agregar la nueva entrada
    (crontab -l 2>/dev/null; echo "# Generar thumbnails diariamente a medianoche"; echo "0 0 * * * /dspace/bin/generate-thumbnails.sh") | crontab -
    if [ $? -eq 0 ]; then
        echo "✓ Cron job configurado correctamente"
    else
        echo "✗ Error al configurar cron job"
        exit 1
    fi
fi
echo ""

# 4. Mostrar configuración actual del crontab
echo "[4/4] Configuración del crontab:"
echo "----------------------------------------"
crontab -l
echo "----------------------------------------"
echo ""

# 5. Probar ejecución manual
echo "¿Deseas probar la ejecución manual del script? (s/n)"
read -r response
if [[ "$response" =~ ^([sS][iI]?|[yY][eE][sS]?)$ ]]; then
    echo ""
    echo "Ejecutando script manualmente..."
    echo "----------------------------------------"
    /dspace/bin/generate-thumbnails.sh
    echo "----------------------------------------"
    echo ""
    echo "Revisa el log en: /dspace/log/filter-media-$(date +\%Y\%m\%d).log"
fi

echo ""
echo "================================================"
echo "✓ Configuración completada exitosamente"
echo "================================================"
echo ""
echo "Resumen:"
echo "- Script: /dspace/bin/generate-thumbnails.sh"
echo "- Ejecución: Diariamente a las 00:00 hrs"
echo "- Logs: /dspace/log/filter-media-YYYYMMDD.log"
echo "- Procesamiento: Solo items nuevos (últimas 24 horas)"
echo ""
echo "Comandos útiles:"
echo "- Ver crontab: crontab -l"
echo "- Editar crontab: crontab -e"
echo "- Ver logs: tail -f /dspace/log/filter-media-\$(date +\%Y\%m\%d).log"
echo "- Ejecutar manualmente: /dspace/bin/generate-thumbnails.sh"
echo ""

