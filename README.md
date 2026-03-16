# Voz a Contactos

Aplicación Android nativa para crear contactos del dispositivo usando voz, con arquitectura limpia, parser local robusto y flujo de validación/duplicados.

## Objetivo
Permitir crear contactos sin escribir manualmente, con vista previa editable antes de guardar y guardado real mediante Contacts Provider.

## Stack
- Kotlin
- Jetpack Compose + Material 3
- MVVM + Clean Architecture
- Coroutines + StateFlow
- Navigation Compose
- Room
- SpeechRecognizer
- ContactsContract
- JUnit + Compose UI Test

## Arquitectura
Capas y responsabilidades:
- `core`: errores, utilidades compartidas, normalización.
- `domain`: modelos, contratos de repositorio, casos de uso.
- `data`: parser, validaciones, Room, repositorios Android (voz/contactos).
- `presentation`: estados UI, viewmodels, pantallas y navegación.
- `app`: composición de dependencias y activity principal.

## Árbol de carpetas
- `app/src/main/java/com/vozacontactos/app`
- `app/src/main/java/com/vozacontactos/core`
- `app/src/main/java/com/vozacontactos/domain`
- `app/src/main/java/com/vozacontactos/data`
- `app/src/main/java/com/vozacontactos/presentation`
- `app/src/main/java/com/vozacontactos/ui`
- `app/src/test`
- `app/src/androidTest`

## Flujo principal
1. Home -> iniciar captura.
2. VoiceCapture escucha y transcribe.
3. Parser convierte texto en `ContactDraft`.
4. Validación de reglas mínimas.
5. Detección de duplicados por teléfono.
6. Vista previa editable.
7. Guardado real en contactos Android.
8. Registro en historial Room.

## Parsing local
`VoiceContactParser` usa regex + heurística:
- extracción de teléfonos con espacios/guiones.
- detección de tipo (`móvil`, `celular`, `casa`, `trabajo`).
- extracción de email.
- reconocimiento de keywords: `empresa`, `cargo`, `dirección`, `nota`.
- limpieza de verbos/palabras de relleno para inferir nombre.

## Guardado de contactos
`AndroidContactRepository` usa `ContentProviderOperation` contra `ContactsContract` para insertar:
- nombre/apellidos
- múltiples teléfonos
- emails
- organización (empresa/cargo)
- nota
- dirección

## SIM: limitación real
No existe API pública estable para guardar en SIM de forma portable entre fabricantes. Esta base lo declara como **no soportado** y aplica fallback de guardado en almacenamiento/cuenta predeterminada del proveedor de contactos.

## Permisos
- `RECORD_AUDIO`
- `READ_CONTACTS`
- `WRITE_CONTACTS`

## Build y ejecución
1. Abrir proyecto en Android Studio Giraffe+.
2. Sincronizar Gradle.
3. Ejecutar en dispositivo real (recomendado para voz/contactos).

## Pruebas
- Unitarias:
  - parser
  - validador
  - normalizador de teléfono
  - deduplicación (caso de uso)
- UI:
  - HomeScreen muestra botón principal

## Checklist manual sugerido
- [ ] Permisos aceptados/denegados/bloqueados.
- [ ] Dictado exitoso y sin resultados.
- [ ] Parseo de frase con múltiples teléfonos.
- [ ] Corrección manual en preview.
- [ ] Detección de duplicados.
- [ ] Guardado y visualización en agenda del dispositivo.
- [ ] Consulta y borrado de historial.

## Mejoras futuras
- Detección difusa de nombres (Levenshtein).
- Update de contacto sin borrar raw contact.
- Onboarding completo con DataStore.
- DI con Hilt/Koin.
- Analytics y Crash reporting.
