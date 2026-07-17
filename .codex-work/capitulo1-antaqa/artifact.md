# Contrato de edicion de la plantilla

## Referencia

- Archivo: `C:\Users\Acer\Downloads\Formato de Informe de EFSRT IV_Sistemas_Proyecto_Productivo (1).DOCX`
- SHA-256: `e47d8142aa031e70d10bbe8d49626b08cba651d10dd9940d79d7529d081ad453`
- Tamano: 72,105 bytes.
- Render de referencia: 8 paginas, generado con Microsoft Word 2024 en `.codex-work/capitulo1-antaqa/template-reference-render/`.
- Inventario estructural: `.codex-work/capitulo1-antaqa/template-inventory.json`.
- Evidencia de estilos: `.codex-work/capitulo1-antaqa/template-style-evidence.json`.
- Secciones: 1.

## Sistema de pagina

- Formato A4 vertical: 11,907 x 16,840 twips (8.27 x 11.69 pulgadas).
- Margenes: izquierdo 1,134 twips; derecho 1,134 twips; superior 1,701 twips; inferior 1,134 twips.
- Distancia del encabezado: 709 twips. Distancia del pie: 426 twips.
- Una sola seccion, inicio en pagina nueva, sin primera pagina diferente y sin paginas pares/impares diferenciadas.
- El encabezado institucional aparece desde la pagina 2. La portada conserva su composicion propia.

## Tipografia y ritmo

- Fuente base heredada del tema: Calibri; fuente principal 12 pt en el Capitulo 1.
- Cuerpo: 12 pt, negro, alineacion justificada, interlineado 1.5 (360 twips), sin espacio posterior adicional.
- Titulos de capitulo: 14 pt, negrita, mayusculas, centrados, interlineado 1.5.
- Subtitulos 1.1 a 1.8: 12 pt, negrita, mayusculas, justificados, interlineado 1.5; deben mantenerse con el primer parrafo cuando sea posible.
- La plantilla usa formato directo de forma intencional; no se normalizan ni sustituyen sus estilos.
- El texto azul entre corchetes es orientativo y debe desaparecer en los ocho apartados editados.

## Componentes y elementos recurrentes

- Portada con logotipo institucional, nombre del modulo, nombre del sistema, datos del estudiante y lugar/fecha.
- Indice manual dentro de un control de contenido; no es una tabla de contenido automatica.
- Encabezado con logotipo, nombre de la escuela, direccion academica y regla horizontal.
- Pie con nombre del informe, regla horizontal y campo `PAGE`.
- Ocho objetos flotantes y una imagen en linea. Sus anclajes y relaciones son de solo preservacion.
- No existen tablas, notas al pie ni notas finales.
- Existe un campo `PAGE` en `word/footer1.xml`; debe conservarse sin reconstruccion.

## Flujo del contenido

1. Portada.
2. Indice.
3. Introduccion sin completar.
4. Capitulo 1: titulo general y apartados 1.1 a 1.8.
5. Capitulo 2 sin completar.
6. Capitulo 3 sin completar.

El encargo actual comprende la portada solo para sustituir el nombre del sistema y la totalidad del Capitulo 1. La introduccion, los datos personales y los capitulos 2 y 3 se preservan como estan.

## Mapa de espacios editables

- Nombre del sistema en portada: `word/document.xml`, parrafo `/w:document/w:body/w:sdt/w:sdtContent/w:p[16]`. Reemplazar el marcador y conservar sus propiedades de parrafo y de texto.
- 1.1: reemplazar `/w:document/w:body/w:p[40]` con contenido sobre proposito, problema, usuarios, modulos y flujo de Antaqa.
- 1.2: reemplazar `/w:document/w:body/w:p[43]` con herramientas, versiones y preparacion del entorno.
- 1.3: reemplazar `/w:document/w:body/w:p[46]` con estructura, capas y control de versiones, sin inventar historial Git.
- 1.4: reemplazar `/w:document/w:body/w:p[49]` con la logica del backend, reglas de negocio, API y persistencia.
- 1.5: reemplazar `/w:document/w:body/w:p[51]` con vistas, componentes, formularios y experiencia por rol.
- 1.6: reemplazar `/w:document/w:body/w:p[54]` con la integracion entre interfaz, servicios, base de datos y actualizaciones en tiempo real.
- 1.7: reemplazar `/w:document/w:body/w:p[57]` con validaciones, restricciones y mensajes de error.
- 1.8: reemplazar `/w:document/w:body/w:p[60]` con autenticacion, autorizacion, contrasenas, tokens y recomendaciones de despliegue seguro.
- Los parrafos vacios entre los apartados pueden reutilizarse o clonarse para dar continuidad al contenido. Los nuevos parrafos deben derivar del cuerpo original de 12 pt, negro, justificado e interlineado 1.5.
- El indice manual puede actualizarse solo despues del render final, cuando las paginas sean verificables.

## Cobertura e inventario

- Se inspeccionaron todos los parrafos de `word/document.xml`, `word/header1.xml` y `word/footer1.xml`, incluidos los contenidos dentro de controles de contenido.
- Se inspeccionaron las 31 partes del paquete DOCX, sus tamanos y sus SHA-256.
- Partes de solo preservacion: relaciones, estilos, numeracion, tema, configuracion, encabezado, pie, imagenes, `customXml`, propiedades, fuentes, notas y tipos de contenido.
- Parte editable: `word/document.xml`, limitada a los espacios indicados y a nuevos parrafos derivados dentro del Capitulo 1.

## Puertas de fidelidad

- El archivo de referencia debe conservar el SHA-256 registrado.
- Ninguna parte clasificada como solo preservacion puede cambiar o desaparecer.
- Deben conservarse el tamano de pagina, margenes, encabezado, pie, logotipo, campo PAGE y elementos flotantes.
- El resultado debe renderizarse con Word y revisarse pagina por pagina.
- No puede quedar texto azul orientativo dentro del Capitulo 1 ni marcadores del nombre del sistema.
- No debe existir texto recortado, superpuesto, fuera de margenes o separado de su subtitulo de forma incoherente.
