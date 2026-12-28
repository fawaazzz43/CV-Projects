# ML Classifiers From Scratch

This project is a Jupyter notebook covering several classification methods and experiments. It includes a decision tree built from scratch, Naive Bayes on the Adult Income data, neural networks on MNIST, and ensemble methods such as Random Forest and AdaBoost. The final part uses the Titanic training data to compare ensemble models.

## Requirements

- Python 3.10 or newer
- Jupyter Notebook or JupyterLab
- The packages listed in `requirements.txt`

## Setup

From this folder, install the dependencies and Jupyter:

```bash
python -m pip install -r requirements.txt
python -m pip install notebook
```

## Run

Start Jupyter from this folder:

```bash
jupyter notebook
```

Open `ml_classifiers_from_scratch.ipynb` and run the cells in order. Running from this folder is important because the notebook reads `train.csv`, `adult.data`, and `adult.test` using relative paths.

## Dataset notes

- `train.csv`, `adult.data`, and `adult.test` are already included in this folder.
- The mushroom section loads its dataset through `fetch_openml`, so it needs an internet connection the first time it runs.
- The MNIST section downloads the dataset through `torchvision` if it is not already available locally. It also needs an internet connection on the first run.

## Runtime

The notebook contains several training and parameter-search experiments. Some sections, especially the neural-network experiments and the ensemble comparisons, can take a while on a CPU. A CUDA-enabled PyTorch installation can help with the neural-network sections. Run the notebook from the beginning so later cells have the variables and models created by earlier cells.
