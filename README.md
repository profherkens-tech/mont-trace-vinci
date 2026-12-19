# TracéLab

Application Android de traçage en chaudronnerie : calcul de développés, formules
visibles, export DXF (AC1015) et module pédagogique (Académie).

## Modules

- **`:core`** — moteur géométrique pur Kotlin (testable sans Android) : modèles,
  `GeometryMath`, `NeutralFiber`, `Triangulation`, moteurs par pièce
  (`CylinderEngine`, `ConeFrustumEngine`), `PieceCalculationEngine`.
- **`:export`** — génération et validation de fichiers DXF ASCII AC1015
  (`DxfWriter`, `DxfValidator`, `DxfFactory`), calques `CONTOUR_EXT`,
  `GENERATRICES`, `AXES_REPERES`, `COTATION_INFOS`.
- **`:app`** — application Jetpack Compose (Material 3) : menu des pièces,
  écran de tracé, panneau « Formules en direct », académie, persistance Room.

## Règles d'architecture

1. Le moteur géométrique (`:core`) est la source unique de vérité : le Canvas,
   les formules et le DXF consomment le même `GeometryResult`.
2. L'UI ne recalcule jamais de géométrie.
3. L'export DXF n'utilise que des résultats validés par `DxfValidator`.

## Tests

```
./gradlew :core:test :export:test
```
