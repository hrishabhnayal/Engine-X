# ML Evaluation API

`HttpPositionEvaluator` sends strict FEN positions to a local HTTP inference service.


## Request

- Method: `POST`
- Headers:
  - `Content-Type: application/json`
  - `Accept: application/json`
- Body:

```json
{
  "apiVersion": "v1",
  "fen": "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
}
```

## Success Response

- Any `2xx` status code is treated as success.
- The body must contain an integer `evaluation` field.

```json
{
  "apiVersion": "v1",
  "modelVersion": "example-model",
  "evaluation": 34
}
```