# SoulKeeper

SoulKeeper is a Paper plugin that introduces a heart-based progression
system built around custom Soul and Keeper items.

By default, players start with 10 hearts and can achieve up to 20 hearts with souls
The core idea of the system:

1 Soul equals 2 hearts.

------------------------------------------------------------------------

## Video Showcase

Full feature overview and live demonstration: https://www.youtube.com/watch?v=w7J9MycNds0

------------------------------------------------------------------------

## Crafting Recipes

Soul Item Recipe\
![Soul Recipe](assets/soul-recipe.png)

Keeper Item Recipe\
![Keeper Recipe](assets/keeper-recipe.png)


------------------------------------------------------------------------

## System Overview

SoulKeeper adds a permanent heart conversion mechanic with built-in
protection logic.

Players start with 10 hearts by default and can go up to 20 maximum hearts.

### Souls

-   1 Soul represents 2 permanent hearts.
-   Souls are created by converting existing health.
-   Souls can be converted back into hearts.
-   Souls are soulbound.
-   Souls never drop on death.
-   Souls cannot be lost through inventory drops.

When a player converts hearts into Souls, the plugin permanently reduces
their maximum health by 2 per Soul created.

When Souls are withdrawn, the maximum health is restored accordingly.

------------------------------------------------------------------------

### Keeper Items

Keeper items act as death protection charges.

-   A Keeper charge prevents the loss of the Inventory on death.
-   When consumed, one charge is removed.
-   Keeper items are soulbound.
-   Keeper items never drop on death.
-   Keeper items remain with the player at all times.

If a player dies and has at least one Keeper charge available, the
plugin intercepts the death penalty logic and consumes one charge
instead of removing items out of the Inventory.

------------------------------------------------------------------------

## Commands

/soul
- status -- shows current heart offset
- convert `<amount>` -- converts Souls into permanent hearts
- withdraw `<amount>` -- converts hearts back into Souls
- give `<player>` `<amount>`-- Creates new Souls (adminonly)

/keeper
- status -- shows remaining Keeper charges
- give `<player>` `<amount>`-- Creates new keeper (adminonly)

------------------------------------------------------------------------

## Configuration

All settings are located in config.yml.

Configurable values include:

-   soul.max-extra-hearts
-   soul.convert-hearts-per-soul
-   keeper.default-charges
-   storage.auto-save-interval
-   settings.debug-mode

Changes require a reload or restart.

------------------------------------------------------------------------

## Architecture

The plugin follows a layered structure.

Commands and listeners handle input and events.\
Services contain the business logic.\
Storage manages persistent player data.\
Item factories generate custom items.\
Utility classes centralize formatting and messaging.

All permanent state changes are routed through service classes.

------------------------------------------------------------------------

## Build

This project uses Maven.

Run:

    mvn clean package

The compiled jar will be located in the target directory.

------------------------------------------------------------------------

## Compatibility

Paper 1.20.5+\
Java 17

------------------------------------------------------------------------

## Notes

This repository is intended as a structured showcase implementation
demonstrating heart-based progression mechanics.
