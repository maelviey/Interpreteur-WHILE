# Interpréteur du langage WHILE

## 1. Présentation du projet
> Ce projet a été réalisé dans le cadre du cours de **Calculabilité** enseigné par **Gilles Lesventes**, en **L2 ISTN** à l’**ISTIC, l'UFR Informatique et Electronique de Université de Rennes**, par **VIEY Maël** et **VEILLARD Raphaël**.  

Ce projet implémente en **Scala** un interpréteur du langage pédagogique **WHILE**.  
L’objectif est de prendre en entrée un programme écrit dans une représentation abstraite (AST), avec ses variables d’entrée, et de produire les valeurs de sortie après exécution.  

Le projet s’appuie sur deux fichiers principaux :  
- `types.scala` : définitions des types du langage (expressions, commandes, programmes, valeurs).  
- `interpreter.scala` : moteur d’exécution implémentant la sémantique du langage (évaluation des expressions, exécution des commandes, gestion de la mémoire, orchestration des programmes).  

L’exécution respecte fidèlement la sémantique formelle fournie dans la fiche du langage WHILE.   

---

## 2. Le langage WHILE
Le langage **WHILE** est un langage impératif minimaliste utilisé pour illustrer la sémantique des langages de programmation.  
Il repose sur un **domaine de valeurs** constitué de `nil` (vide) et de listes construites avec `cons`. Les booléens sont représentés de façon conventionnelle : `nil` = faux, toute autre valeur = vrai.  

### Principaux éléments :
- **Expressions** :  
  - `nil`, constantes (`cst`), variables (`x`),  
  - `cons(e1,e2)`, `hd(e)`, `tl(e)`,  
  - `eq(e1,e2)` pour tester l’égalité.  

- **Commandes** :  
  - `nop` : ne rien faire,  
  - `x := e` : affectation,  
  - `if e then c1 else c2` : conditionnelle,  
  - `while e do c` : boucle tant que,  
  - `for e do c` : boucle sur liste.  

- **Programme** : une triple `(inVars, body, outVars)` où l’on définit les variables d’entrée, le corps du programme (suite de commandes), et les variables de sortie.  

Ce langage permet donc de manipuler des structures de listes et de contrôler leur traitement avec des boucles et conditions, tout en restant volontairement simple et formel.
