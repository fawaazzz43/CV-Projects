# Player Rating Predictor

This notebook predicts a football player's overall rating from physical and technical attributes. It prepares the player data, scales the features, adds a K-Means cluster as an extra feature, and compares regression models. The last section provides a small Gradio interface for trying predictions.

## Requirements

- Python 3.10 or newer
- Jupyter Notebook or JupyterLab
- The packages listed in `requirements.txt`

## Setup

From this folder, run:

```bash
python -m pip install -r requirements.txt
python -m pip install notebook
```

## Run

Start Jupyter from this folder:

```bash
jupyter notebook
```

Open `player_rating_predictor.ipynb` and run the cells from top to bottom. Keep `kl.csv` in this same folder; the notebook reads it using a relative path.

The final cell starts the Gradio demo. When it finishes launching, open the local URL printed in the notebook output. Stop the demo with the interrupt button in Jupyter when you are done.

## Notes

The two ensemble models use 100 estimators each so the notebook can finish training in a reasonable amount of time on a regular computer. The Random Forest uses two worker processes to keep CPU usage predictable. The prediction demo uses the models trained in the earlier cells, so run those cells first.
