# AgriDoc — Sous-système IA (Lead IA / ML / TensorFlow Lite)

Espace de travail **exclusivement IA**. Ce dossier ne contient aucun code Android et ne remplace aucune responsabilité des autres membres (UI, caméra, Room, navigation, intégration applicative).

## Périmètre V1

- Cultures V1 : **manioc, tomate, maïs**.
- Catégories : maladies, ravageurs visibles, dégâts visibles, carences nutritionnelles, plante saine, inconnu / non exploitable.
- Contrainte : **100 % hors-ligne**, inférence TFLite sur appareil.
- Règle : jamais de diagnostic affirmatif quand les preuves visuelles sont insuffisantes ; prévoir un mécanisme de rejet.

## Contenu & Documentation

| Chemin | Rôle |
|---|---|
| `ai/docs/PHASE_A_DATA_AUDIT.md` | Inventaire des données, matrice culture × catégorie, classes disponibles/manquantes, qualité/équilibre, besoins de collecte au Cameroun |
| `ai/configs/class_nomenclature_v1_proposal.json` | Nomenclature proposée, lisible par machine — **proposition non validée**, aucune annotation réelle |
| `ai/configs/sources_v1.json` | Registre des sources vérifiées et mapping de classes proposé |
| `ai/docs/PHASE_B_IA_ARCHITECTURE.md` | Architecture hiérarchique retenue, contrat d'entrée/sortie, règles de rejet |
| `ai/pipeline/` | Pipeline de dataset reproductible (manifest, dédup, split anti-fuite, augmentations, labels, validation) |
| `ai/nomenclature/agridoc_v1_classes.json` | Nomenclature proposée et statuts de faisabilité |
| `ai/tools/audit_dataset.py` | Audit non destructif d'un dataset local : inventaire, hashes, doublons, métadonnées, classes, fuites train/validation/test |
| `ai/tools/check_manifest.py` | Validation d'un manifeste CSV ou JSONL |
| `ai/tests/test_audit_dataset.py` | Tests unitaires des outils d'audit |

## Frontière de livraison

Les artefacts binaires finaux (`.tflite`, `labels.txt`, contrat d'entrée/sortie) seront remis **à Balawe** pour intégration dans `app/src/main/assets/` (issue #02). Ils ne seront pas déposés directement dans `app/` par le sous-système IA.

## État d'avancement

- [x] Phase A — audit des données (aucune donnée téléchargée, aucun modèle entraîné)
- [x] Phase B — architecture IA (choix justifiés, contrat proposé)
- [x] Phase C — pipeline de dataset reproductible (scripts vérifiés, non exécutés sur données réelles)
- [ ] Phase D — entraînement et comparaison
- [ ] Phase E — incertitude et rejet
- [ ] Phase F — export TensorFlow Lite : comparaison **Float32 vs INT8** (taille, latence, dégradation) — consigne confirmée, en attente

## Utilisation des outils d'audit

```bash
python -m pip install Pillow
python -m unittest ai.tests.test_audit_dataset
python ai/tools/audit_dataset.py --dataset-root <dataset> --nomenclature ai/nomenclature/agridoc_v1_classes.json
python ai/tools/check_manifest.py --manifest <manifest.csv> --nomenclature ai/nomenclature/agridoc_v1_classes.json
```

## Limites

- Les scripts ne valident pas la qualité agronomique d'une annotation.
- Les labels publics ne sont pas automatiquement considérés comme validés par un agronome.
- Les scripts ne génèrent aucun modèle et n'exécutent aucun entraînement.
- Les dimensions, le type, la normalisation et le seuil d'entrée doivent être extraits du modèle réel.
