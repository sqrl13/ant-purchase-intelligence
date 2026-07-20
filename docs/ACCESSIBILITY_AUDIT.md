# Auditoría de accesibilidad Android

## Implementado

- Componentes Material 3 con semántica y objetivos táctiles mínimos proporcionados por la librería.
- Descripciones en botones de navegación, atrás, eliminación, cámara y acciones solo con icono.
- Iconos decorativos excluidos con `contentDescription = null` para evitar ruido.
- Texto en `sp`, layouts desplazables y sin orientación fija.
- Estados expresados también con texto, no únicamente con color.
- Errores accionables y confirmaciones destructivas explícitas.
- Recorrido crítico automatizado mediante el árbol semántico de Compose.

## Matriz manual obligatoria antes de publicar

- TalkBack: onboarding, registro, escáner inteligente de Google Play Services, fallback CameraX/galería, recorte/reordenación, revisión de cobertura y de cada línea, confirmación, evidencia, sync, exportación y borrado.
- Tamaños de fuente 100 %, 150 % y 200 %; Display size grande.
- Contraste claro/oscuro y corrección de color.
- Switch Access, teclado externo y Voice Access.
- Pantallas 320 dp, teléfono estándar, tablet y modo apaisado.
- Animaciones desactivadas/reducidas y haptics opcionales.
- Prueba con personas usuarias de tecnologías de asistencia.

Registrar dispositivo, Android, versión ANT, hallazgo, severidad, evidencia, corrección y retest. No marcar esta auditoría como completa únicamente por pasar lint.
