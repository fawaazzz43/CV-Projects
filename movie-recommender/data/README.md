The two CSV files this project needs are here:

- `ratings.csv` — `userId, movieId, rating, timestamp` (100,836 ratings)
- `movies.csv` — `movieId, title, genres` (9,742 movies)

They come from MovieLens **ml-latest-small**, published by GroupLens Research:
https://files.grouplens.org/datasets/movielens/ml-latest-small.zip

The GroupLens licence allows free use but **not redistribution of the raw files**, so these two CSVs
are listed in the repository's `.gitignore`. To rebuild the project from a fresh clone, download the
zip above and copy `ratings.csv` and `movies.csv` into this folder.

Cite: F. Maxwell Harper and Joseph A. Konstan, "The MovieLens Datasets: History and Context," ACM
Transactions on Interactive Intelligent Systems, 2015.
