# Sistema de gestión de turnos con priorización por triage

Proyecto de Programación III (ISWZ2102), UDLA. Avance del Progreso 2.

Registra pacientes de un centro de salud, clasifica su nivel de triage según sus signos vitales y ordena la atención por prioridad.

## Módulos
1. Registro de pacientes y clasificación de triage (`HashMap`, validación de cédula módulo 10).
2. Cola de atención (`PriorityQueue`, reclasificación y envejecimiento).

## Integrantes
- Carlos Luis Viteri: estructura base, ventana principal, verificación e integración
- Emily: registro de pacientes
- Isaac Quinapallo: clasificación de triage
- Sebastián: cola de atención
- Germán: interfaz de la cola y UML
- Martín: interfaz de registro y triage

## Requisitos y ejecución
Se necesita JDK 17 o superior. La clase principal es `ec.udla.triage.Main`.

- Windows: `ejecutar.bat`
- Linux o macOS: `sh ejecutar.sh`
- IDE: abrir el proyecto y ejecutar `Main`

La clase `ec.udla.triage.VerificacionFuncional` ejecuta los 17 casos de verificación (VF01–VF17).
