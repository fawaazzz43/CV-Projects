# Player Rating Predictor

Predicting a football player's overall rating from their physical and technical attributes, with an
ensemble of Random Forest and Gradient Boosting, wrapped in a Gradio interface so the model can be
queried from a browser instead of a notebook cell.

## Results

18,159 players, 12 features, an 80/20 train/test split:

| Model | RMSE | MAE | R² |
|---|---|---|---|
| Baseline (predict the training mean) | 6.866 | 5.380 | 0.000 |
| Ensemble, no cluster feature | **2.584** | 1.701 | **0.858** |
| Ensemble + K-Means cluster feature | 2.585 | 1.700 | 0.858 |

Two things worth reading off that table:

- **The model is doing real work.** RMSE drops from 6.87 to 2.58 against a baseline that predicts
  nothing, so the attributes genuinely explain most of the rating.
- **The clustering step does not earn its place.** Adding the K-Means cluster label moves RMSE by
  0.001, which is noise. It is kept in the notebook because the comparison is the point, but the honest
  conclusion is that it can be dropped.

## On market value

An earlier version of this project used market value as an input feature and reported an R² of 0.989.
That number was not a better model, it was a model reading the answer: a player's market value and
their overall rating measure the same thing, so the target was leaking into the features. Removing
value drops the score to 0.86, which is a number that means something.

## What it does

1. **Preparation** - parses height from feet and inches to centimetres, strips the units off weight,
   drops incomplete rows.
2. **Scaling and clustering** - standardises the features, runs K-Means with three clusters, appends
   the cluster label as one extra column.
3. **Modelling** - a Random Forest and a Gradient Boosting regressor (300 estimators each) combined in
   a voting ensemble, trained twice: once with the cluster feature and once without.
4. **Evaluation** - RMSE, MAE and R² against the held-out test set and against a mean baseline.
5. **Interface** - a Gradio app that takes the twelve attributes and returns the predicted rating.

## How to run

```bash
pip install -r requirements.txt
```

`kl.csv` is included, so the notebook runs top to bottom as it is. The last cell starts a Gradio app on
`http://127.0.0.1:7860` (it needs `pip install gradio` first).

Data source: a sofifa/FIFA player export, with the market value column kept in the file but not used as
a feature.

## What I would do next

- Drop the cluster step, since the comparison shows it adds nothing.
- Add cross-validation instead of a single train/test split.
- Compare against a simpler model (plain linear regression) to see how much the ensemble actually buys.
- Deploy the Gradio app to Hugging Face Spaces so the demo has a public link.
