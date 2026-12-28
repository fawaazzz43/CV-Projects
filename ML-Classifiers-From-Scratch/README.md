# Classical ML Classifiers and Ensembles — From Scratch

Decision trees, Naive Bayes, a PyTorch neural network, and two ensembles (Random Forest and AdaBoost)
built on top of my own tree. Everything except the neural network is implemented from first
principles; libraries are used only for data handling, plotting, splitting, metric cross-checks and
the final comparison against scikit-learn.

Introduction to Machine Learning, Assignment 3, Faculty of Engineering, Alexandria University.

## What is in it

| Part | What was built | Dataset |
|---|---|---|
| **A** | ID3 decision tree with entropy / information gain, multiway categorical splits, depth tuning on validation, and post-pruning | Mushroom (8,124 rows, 22 categorical features) |
| **B** | Naive Bayes for discrete features with Laplace smoothing, written from scratch | Adult Income (48,842 rows, 8 categorical features) |
| **C** | Feedforward network on MNIST with a hand-written PyTorch training loop, 16 hyperparameter runs, plus a CNN bonus | MNIST |
| **D** | Random Forest (bagging + feature subsampling + OOB) and discrete AdaBoost, both built on a weighted version of the Part A tree | Titanic |

The Part A tree is extended once and reused as the base learner for both ensembles: sample weights go
directly into the split criterion (verified to match the unweighted tree when all weights are equal),
plus feature subsampling and a configurable leaf rule.

## Results worth reading

**Naive Bayes beats the baseline but is badly over-confident.** Test accuracy ~80% against a 76.1%
always-`<=50K` baseline, with F1 0.63 on the `>50K` class. But 64% of predictions sit below 0.1 or
above 0.9 while accuracy is only ~80%, and the mean predicted P(>50K) is 0.30 against a true rate of
0.239. That is the independence assumption doing damage: correlated features are multiplied as if
independent, so the same evidence is counted several times.

**Proving that with an experiment.** Copying the `relationship` feature — the worst case of dependence
— drops accuracy from 0.8023 to 0.7701 with one copy and 0.7280 with three, and pushes the share of
extreme probabilities from 64% to 91%. The same effect in reverse: *removing* `relationship` or
`marital-status` improves accuracy to 0.8266 / 0.8256, because the model was double-counting them.

**The Naive Bayes implementation matches scikit-learn exactly** — same accuracy and F1 at every alpha,
and identical predictions on 100% of validation samples — once the features are one-hot encoded, since
`MultinomialNB` needs counts rather than integer codes.

**A forest stops improving after a few dozen trees, and the OOB estimate is systematically
pessimistic.** Validation accuracy goes from 0.809 with one tree to ~0.848 at 100, flattening from
about 25. OOB accuracy (0.804 ± 0.008) is below validation accuracy (0.848 ± 0.008) in all five seeds
— the same sign every time, so it is a systematic gap, not noise: each OOB prediction uses only the
~37% of trees that never saw the sample.

**Decorrelation is the whole point of a random forest, and it is measurable.** Average pairwise vote
correlation between trees falls from 0.70 (plain bagging, m = 7) to 0.66 (m = 2) to 0.57 (m = 1), and
the variance of the averaged forest is `rho·sigma² + (1-rho)·sigma²/B` — more trees only shrink the
second term.

**Boosting is more noise-sensitive than bagging, but only with strong weak learners.** Flipping 10% of
the training labels costs the forest 0.016 validation accuracy, stump-AdaBoost just 0.003 (a stump
cannot memorise an individual flipped label), and depth-3 AdaBoost 0.060 — about four times the
forest's drop.

**AdaBoost spends its rounds where the information is not.** The first stump splits on `Sex`; after
that the weights are rebalanced so the previous stump has weighted error 0.5, and `Sex` is chosen in
only 2 of the 100 rounds. The remaining rounds go to `Parch` (40) and `SibSp` (35) with small alphas.

**Feature importance agrees across three methods.** `Sex` is the top feature in the single tree's MDI,
the forest's MDI (0.35) and permutation importance (0.49), followed by `Pclass` and `Fare`.

**MNIST.** The baseline feedforward network reaches 98.9% train / 97.2% validation; after the 16-run
hyperparameter sweep the best configuration peaks at 97.86% validation (epoch 30) and **97.71% test**.

## How to run

```bash
pip install -r requirements.txt
```

The three data files the notebook reads are included next to it: `adult.data`, `adult.test` (UCI Adult
Income) and `train.csv` (Titanic). The mushroom dataset is fetched automatically with
`sklearn.datasets.fetch_openml("mushroom")` and MNIST is downloaded by `torchvision`, so both need
internet on the first run.

Open `ml_classifiers_from_scratch.ipynb` and run all cells. The notebook is long — Parts A to D are
independent, so any part can be run on its own.

## What I would do next

- Move the tree, Naive Bayes, forest and AdaBoost into a small package with unit tests, so the sanity
  tests for the weighted tree become a permanent test suite rather than cells in a notebook.
- Add cross-validated tuning instead of a single validation split; the Titanic test set is only 134
  passengers, so one passenger moves accuracy by 0.75 points and the standard error is about 3.7.
- Replace the OOB-versus-validation comparison with a learning curve over training-set size to show
  where the pessimistic gap comes from.
- Extend the CNN bonus with augmentation and a proper learning-rate schedule.
