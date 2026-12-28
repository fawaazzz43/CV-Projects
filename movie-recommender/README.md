# Movie Recommender — Collaborative Filtering from Scratch

A movie recommender built on the MovieLens ratings matrix, with the similarity measures and both
filtering strategies implemented by hand — no scikit-learn, no surprise, no library shortcuts.

Introduction to Machine Learning assignment, Faculty of Engineering, Alexandria University.

## What it does

The ratings matrix has users as rows, movies as columns, and a rating in each cell — and most cells
are empty. Collaborative filtering recommends an item to a user from patterns in that matrix alone:
people who agreed in the past tend to agree again. This project implements the whole pipeline:

1. **Three similarity measures, written from first principles**
   - Euclidean distance, converted to a similarity with `1 / (1 + d)`
   - Cosine similarity
   - Pearson correlation, which mean-centres each user's ratings before comparing
2. **Both directions of collaborative filtering** — user-based (find similar users) and item-based
   (find similar items), on top of the same similarity functions.
3. **Correct handling of missing data** — similarity is computed only over the items two users both
   rated, never over the zeros of an empty cell.
4. **Quantitative evaluation** — RMSE and MAE on a held-out 20% of ratings, instead of eyeballing
   results.
5. **Top-N recommendations** per user, with a genre check against what that user actually watches.

## Results

Every combination of method × similarity × neighbourhood size (k = 5, 10, 20, 50) was scored on the
same held-out set. The strongest combinations:

| Method | Similarity | k | RMSE | MAE |
|---|---|---|---|---|
| **item-based** | **Euclidean** | **50** | **1.0418** | **0.7799** |
| item-based | Euclidean | 10 | 1.0458 | 0.7852 |
| item-based | Euclidean | 20 | 1.0534 | 0.7868 |
| item-based | Cosine | 50 | 1.1156 | 0.8456 |
| user-based | Cosine | 50 | 1.1563 | 0.8737 |
| user-based | Euclidean | 50 | 1.1635 | 0.8739 |
| user-based | Pearson | 50 | 1.1835 | 0.8976 |
| item-based | Pearson | 50 | 1.2506 | 0.9111 |

**Mean-centering bonus.** Applying the same user-mean centering that Pearson does, but to the
Euclidean and cosine metrics, improved user-based filtering across the board:

| Similarity | RMSE plain | RMSE mean-centred |
|---|---|---|
| Euclidean | 1.1635 | 1.0924 |
| Cosine | 1.1563 | 1.0592 |

## What the numbers showed

- **Item-based beat user-based at every k and every metric.** With far more users than items, item
  similarities are estimated from many more co-ratings and are much more stable.
- **Bigger k helped, but with diminishing returns** — most of the gain is already there at k = 10.
- **Euclidean won here, which contradicts the theory in the assignment.** The assignment argues that
  Pearson should win because it removes each rater's generous-or-harsh offset. The likely reasons it
  did not: Pearson is computed over very few co-rated items in a sparse matrix, and it is unstable
  when a user's ratings barely vary. The honest conclusion is that the best metric is an empirical
  question, not a rule.
- **The winner still could not predict 39% of the test ratings** — no neighbour had rated the item.
  Coverage, not just error, is the real limit of neighbourhood methods on sparse data.

## How to run

```bash
pip install -r requirements.txt
```

The dataset is already in `data/` — `ratings.csv` (100,836 ratings from 610 users) and `movies.csv`
(9,742 movies) from MovieLens **ml-latest-small**. Open `recommender.ipynb` and run all cells.

MovieLens is published by GroupLens Research under a licence that allows free use but **not
redistribution of the raw files**, so the two CSVs are listed in `.gitignore` and should not be
committed to a public repository. Anyone cloning this project can download the same zip from
https://files.grouplens.org/datasets/movielens/ml-latest-small.zip and drop the two files into
`data/`.

If you use this dataset, cite: F. Maxwell Harper and Joseph A. Konstan, "The MovieLens Datasets:
History and Context," ACM Transactions on Interactive Intelligent Systems, 2015.

The full sweep (4 values of k × 2 methods × 3 metrics, plus the mean-centering bonus) takes a few
minutes, since every prediction scans the similarity neighbourhood.

## What I would do next

- Replace the per-prediction neighbour search with a precomputed top-k neighbour table, which is how a
  real system would do it.
- Add a baseline (predict the user's mean, or the item's mean) so the improvement over "no model" is
  visible next to the RMSE.
- Report coverage alongside RMSE: a model that predicts fewer ratings well is not automatically
  better.
- Try matrix factorisation as a comparison point for the neighbourhood methods.
