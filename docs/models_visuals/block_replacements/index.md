---
title: Block replacements
lang: en-US
---


# <Environment/> Block replacements

In Catharsis, we allow for retexturing and remodelling of blocks.
This allows you to change the look of the same block in different regions of the game.


## Definition

Definitions can be placed at two locations

Simple:
(not really recommended due to possible conflicts in overlay packs)
`assets/<block namespace>/catharsis/block_replacements/<block id>.json`

Complex:
`assets/<your_name_space>/catharsis/block_replacements/<block namespace>/<block id>.json`

The definition follows the following scheme

<TreeView>
<span><TypeIcon type="object"/> A <b>block replacement</b> object</span>

- <TypeIcon type="string"/> **type**: One of the block replacement definition types defined below
- <TypeIcon/> Additional fields depending on the value of type, see the respective block replacement type documentation for more details.

</TreeView>

## Block Namespaces

Supports both `minecraft` & custom mods namespaces.

<Version type="1.0.0-beta.24">

Also supplies a `skyblock` namespace for the following blocks:

| Block ID           | Description                                                      |
|--------------------|------------------------------------------------------------------|
| `glowing_mushroom` | The glowing mushroom blocks inside of the Glowing Mushroom Cave. |
| `wilted_berberries_harvestable` | The currently harvestable wilted berberrie in the rift. |

</Version>

## Supported Types

### Redirect (`catharsis:redirect`)

A simple redirect, replacing one block state with another one.

<Example>

Always replaces the block with gold.

<<< @/example_packs/block_replacements/assets/minecraft/catharsis/block_replacements/oak_leaves.json{json:line-numbers}
</Example>

<TreeView>
<span><TypeIcon type="object"/> Root <b>redirect</b> object</span>

- <TypeIcon type="string"/> **type**: `catharsis:redirect`
- <TypeIcon type="string"/> **virtual_state**: A virtual [block state](./virtual_block_states) reference
</TreeView>

### Layered (`catharsis:layered`)

Layers multiple block replacements on top of each other, applying the first one that matches.

<TreeView>
<span><TypeIcon type="object"/> Root <b>layered</b> object</span>

- <TypeIcon type="string"/> **type**: `catharsis:layered`
- <TypeIcon type="array"/> **definitions**: A list of [block replacement definition](#definition)s
</TreeView>

### Random (`catharsis:random`)

Allows for random block replacements. <br>
The random is seeded based on the blocks position, meaning, while it's random it is consistent for each block. *Resource pack ordering may affect the result!*

<Example>

Replaces the block based on a random noice with either gold or diamond. <br>
In this example it's roughly a 3/4 ratio.

<<< @/example_packs/block_replacements/assets/minecraft/catharsis/block_replacements/oak_log.json{json:line-numbers}
</Example>

<TreeView>
<span><TypeIcon type="object"/> Root <b>random</b> object</span>

- <TypeIcon type="string"/> **type**: `catharsis:random`
- <TypeIcon type="float"/> **min**: The min value of the random
- <TypeIcon type="float"/> **min**: The max value of the random
- <TypeIcon type="float"/> **threshold**: The min amount to reach to pass the check
- <TypeIcon type="object"/> **definition**: The [block replacement definition](#definition) to use if the check passes.
- <TypeIcon type="object"/> **fallback**: (Optional) The [block replacement definition](#definition) to use if the check fails.
</TreeView>

### Per Area (`catharsis:per_area`)

Allows for having a different block per [area](./areas).

<Example>

Replaces the block with diamond if it is inside the area.

<<< @/example_packs/block_replacements/assets/minecraft/catharsis/block_replacements/dirt.json{json:line-numbers}
</Example>

<TreeView>
<span><TypeIcon type="object"/> Root <b>per area</b> object</span>

- <TypeIcon type="string"/> **type**: `catharsis:per_area`
- <TypeIcon type="object"/> **entries**: An object of area to block replacement definition.
    - <TypeIcon type="array"/> **&lt;area id&gt;**: The area to test
        - <TypeIcon type="object"/> A [block replacement definition](#definition)
</TreeView>

### Conditional (`catharsis:conditional`)

Allows you to change a block based on some conditions, you can find a list of conditions [here](conditions).

<Example>

Replaces the block with gold if the block under it is equal to grass or dirt.

<<< @/example_packs/block_replacements/assets/minecraft/catharsis/block_replacements/cyan_terracotta.json{json:line-numbers}
</Example>

<TreeView>
<span><TypeIcon type="object"/> Root <b>conditional</b> object</span>

- <TypeIcon type="string"/> **type**: `catharsis:conditional`
- <TypeIcon type="object"/> **condition**: The [condition](conditions) that should be checked.
- <TypeIcon type="object"/> **definition**: The [block replacement definition](#definition) to use if the check passes.
- <TypeIcon type="object"/> **fallback**: (Optional) The [block replacement definition](#definition) to use if the check fails.
</TreeView>

### Select (`catharsis:select`)

Allows you to have multiple block replacements for the same block, and uses the first one that replaces the block.

<Example>

Replaces the block with gold if the block under it is netherrack, or replaces it with emerald if its deepslate. 

<<< @/example_packs/block_replacements/assets/minecraft/catharsis/block_replacements/redstone_block.json{json:line-numbers}
</Example>

<TreeView>
<span><TypeIcon type="object"/> Root <b>select</b> object</span>

- <TypeIcon type="string"/> **type**: `catharsis:select`
- <TypeIcon type="array"/> **definitions**: The definitions that will try to replace the block.
    - <TypeIcon type="object"/> **definition**: The [block replacement definition](#definition).
- <TypeIcon type="object"/> **fallback**: (Optional) The [block replacement definition](#definition) to use if all the checks fail.
</TreeView>
