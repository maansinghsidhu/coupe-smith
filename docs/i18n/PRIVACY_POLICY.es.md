# Política de Privacidad — Coupesmith

**Última actualización:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Paquete:** `com.northfield.coupesmith`

## 1. Privacidad Local Primero
Coupesmith funciona 100% offline para el equilibrio de cócteles, emparejamiento de botellas de bar en casa, escala de lotes y cálculos de super-jugo. Todas las recetas, especificaciones personalizadas y el inventario de botellas se almacenan localmente en su dispositivo mediante Android Room y DataStore. Coupesmith no contiene **ningún SDK de publicidad de terceros** ni **rastreadores de análisis de comportamiento**.

## 2. Sincronización Opcional en la Nube y Escáner de Estante IA (Pro)
- **Inicio de Sesión con Google y Sincronización en Cloud Firestore (Opcional):** Solo se activa si decide iniciar sesión desde el Centro de Sincronización e IA. Su inventario de bar y recetas personalizadas se almacenan en su espacio de trabajo de Firestore aislado (`fleet-04-maani` / `coupe-smith`) únicamente para sincronizarse entre sus dispositivos.
- **Escáner Fotográfico de Estante por IA (Opcional):** Cuando selecciona una foto de estante mediante el selector de fotos de Android (sin permisos) y activa un análisis, la imagen seleccionada se transmite de forma segura a Firebase AI Logic (`gemini-2.5-flash`) únicamente para identificar botellas y devolver recetas de cócteles estructuradas. Las imágenes no se almacenan permanentemente en Coupesmith.
- **Facturación de Google Play:** Las suscripciones y desbloqueos vitalicios son procesados directamente por Google Play. Coupesmith nunca accede ni almacena los datos de su tarjeta de pago.

## 3. Permisos
Coupesmith solicita cero permisos sensibles en tiempo de ejecución (sin acceso a cámara, contactos o ubicación).

## 4. Eliminación de Datos y Contacto
Puede cerrar sesión y borrar los datos locales de la aplicación en cualquier momento desde los Ajustes de Android, o solicitar la eliminación de los registros en la nube sincronizados enviando un correo a `maanindersinghsidhu@gmail.com`.
