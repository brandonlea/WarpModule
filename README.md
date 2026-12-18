# Warps

A warps module for [ShaCore](https://github.com/brandonlea/ShaCore). Set warps where you stand, and players reach them with a command or a paginated menu. Lock warps behind permissions, give each one its own icon, and add a teleport countdown that cancels if the player moves.

## Features

- `/warp <name>` to teleport, `/warp` or `/warps` to open the menu
- A paginated warp menu with each warp's icon, world and coordinates
- Any item as a warp's icon, set from your hand
- Optional permissions for each warp, with locked warps greyed out or hidden
- A teleport delay that cancels on moving or taking damage, with a bypass permission
- Every message, the menu title, item names and lore are editable in `config.yml`
- A `%warp_count%` placeholder for the number of warps a player can see

## Installing

1. Install [ShaCore](https://github.com/brandonlea/ShaCore/releases) 1.0.0 or newer in your `plugins` folder.
2. Put `Warps-1.0.1.jar` in `plugins/ShaCore/modules/`. **Not** in `plugins/`.
3. Restart the server.

## Commands and permissions

| Command | Permission | Description |
|---|---|---|
| `/warp [name]` | `warps.use` | Teleports to a warp, or opens the menu with no name |
| `/warps` | `warps.use` | Opens the warp menu |
| `/setwarp <name>` | `warps.admin` | Creates a warp where you stand, or moves an existing one |
| `/delwarp <name>` | `warps.admin` | Deletes a warp |
| `/setwarpicon <name>` | `warps.admin` | Uses the item in your hand as the warp's menu icon |

| Permission | Default | Description |
|---|---|---|
| `warps.use` | Everyone | Use warps and the warp menu |
| `warps.admin` | Operators | Create, move and delete warps, and use every locked warp |
| `warps.warp.<name>` | Operators | Access to one warp, when `permissions.per-warp` is on |
| `warps.warp.*` | Operators | Access to every warp, when `permissions.per-warp` is on |
| `warps.delay.bypass` | Operators | Teleports instantly, skipping the delay |

Warp names can use letters, numbers, `-` and `_`, up to 32 characters.

## Config

`plugins/ShaCore/modules/Warps/config.yml`:

| Setting | Default | Meaning |
|---|---|---|
| `teleport.delay` | `3` | Seconds before teleporting. `0` teleports instantly |
| `teleport.cancel-on-move` | `true` | Cancels the teleport if the player moves to another block |
| `teleport.cancel-on-damage` | `true` | Cancels the teleport if the player takes damage |
| `teleport.sound` | `entity.enderman.teleport` | The sound played on arrival. Leave empty for none |
| `permissions.per-warp` | `false` | Requires `warps.warp.<name>` for each warp |
| `permissions.hide-locked` | `false` | Hides warps a player can't use, instead of greying them out |
| `menu.title`, `menu.rows` | `&8Warps`, `6` | The menu's title and size, from 2 to 6 rows |
| `menu.default-icon` | `ENDER_PEARL` | The icon for warps without their own |
| `menu.name`, `menu.lore` | | Each warp's name and lore in the menu |

Menu text can use `{warp}`, `{world}`, `{x}`, `{y}` and `{z}`. All messages are under `messages:`. Warps are saved in `warps.yml` in the same folder.

## Building

```bash
mvn package
```

The jar is created in `target/`. To build against a local copy of ShaCore instead of JitPack, run `mvn install` in the ShaCore folder, then `mvn package -Plocal`.

## License

[MIT](LICENSE)
