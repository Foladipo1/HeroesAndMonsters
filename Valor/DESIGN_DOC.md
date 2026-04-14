# Legends of Valor - Design Evaluation Document

## Executive Summary

This is a design document that outlines the design chhoices made for the Legends of Valor course assignment for CS 611. Implementation is done by Ian Ding and Mofolaoluwarera Oladipo.
---

## 1. High-Level OOP Overview

### 1.1 Inheritance for Core Game Entities

We used abstract base classes to model shared behavior between objects of similar types/functionality:
- `LivingEntity` is the common parent for all combat units.
- `Hero` and `Monster` extend `LivingEntity`.
- `Warrior`, `Sorcerer`, and `Paladin` specialize `Hero`.
- `Dragon`, `Exoskeleton`, and `Spirit` specialize `Monster`.

This gives us a clean and clear inheritance structure where all of the entities in the game follow a logical path up to the `Living Entity` base class. 

### 1.2 Polymorphism for Gameplay Actions

The design relies on polymorphism so game systems can treat different objects uniformly:
- The game loop can process heroes and monsters through shared entity behavior.
- Different hero classes can level up differently while keeping the same general flow.
- Different item categories (`Weapon`, `Armor`, `Potion`, `Spell`) are handled through the base `Item` model for inventory storage.

This reduced branching logic and made it easier to add new concrete types.

### 1.3 Composition for Board State

We used wrapper/unit objects (for example, hero + position) to separate:
- who an entity is (stats, abilities)
- where an entity is (lane, row, column)

This keeps entity classes focused on internal logic and keeps board state in the game layer.

### 1.4 Encapsulation of Systems

Major systems are encapsulated into their own classes:
- `Inventory` manages item storage and usage.
- `World` and `Space` classes manage map layout and terrain behavior.
- `DataLoader` centralizes file parsing and object creation.

### 1.5 Brief Reflection

Overall, these OOP choices worked well for project scope:
- Inheritance and polymorphism made the codebase easy to extend.
- Composition for position/state reduced coupling between game logic and world logic.
- Some logic (such as spell effects in `Game`) could be further decoupled in future refactoring.

The current structure met our goal of building a playable, extensible turn-based RPG with understandable class responsibilities.