# Straw Bed Control

Configurable straw bed behaviour: 
break chance and whether to set the respawn point
when waking up.

Server-side & singleplayer.  
Clients do not need the mod.  
Dependencies: Fabric API.

## Config

File: `config/straw-bed-control.json` (created on first launch).

```json
{
  "break_chance": 1.0,
  "set_spawn_point": false
}
```

| Key               | Default | Meaning                                                                                            |
|-------------------|---------|----------------------------------------------------------------------------------------------------|
| `break_chance`    | `1.0`   | Probability the straw bed is destroyed after leaving sleep (`0.0`: never, `1.0`: always / vanilla) |
| `set_spawn_point` | `false` | When `true`, sleeping on a straw bed does update the player's respawn point (unlike in Vanilla)    |

## License

Apache-2.0
