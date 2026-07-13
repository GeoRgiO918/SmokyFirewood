# Smoky Firewood

> Smoky Firewood makes furnaces and campfires emit real smoke — split logs into firewood fuel, build chimney flues to vent it, and smoke food with wood chips.

A Fabric mod for **Minecraft 26.1** that deepens **smelting** and **cooking** with **smoke** and **ventilation**.

> **Beta:** Early development — features and balance may change; **bugs are possible**. Please report issues on [GitHub](https://github.com/GeoRgiO918/SmokyFirewood/issues).

## About

Every **furnace** type produces smoke while burning. You need a proper **flue system** — **chimney blocks** and **pipe caps** — to get smoke out of enclosed rooms, or the air becomes hazardous.

A new fuel: **firewood**. Split **stripped logs** on a **stump** with a **splitting axe** (timing minigame) to get **firewood** and **wood chips**. Stack firewood on the floor or store it in **drying racks**.

### Ventilation & smoke

- All **furnaces**, **campfires**, and the **firewood stove** emit smoke while active
- Route smoke through **brick chimneys** or **metal smoke pipes** to a **chimney cap**
- Blocked or overloaded flues cause **smoke inhalation** and trapped smoke

### Firewood & crafting

- **Splitting axe** — split logs on the **stump**
- **Firewood** — dedicated fuel (all wood types + stripped variants)
- **Wood chips** — by-product for the **smoker**, compost, and crafting
- **Firewood pile** — up to 32 pieces in one block
- **Firewood drying rack** — store and display split logs

### Chimney blocks

- **Furnace block** (brick chimney segment)
- **Furnace chimney cap** (brick outlet)
- **Metal smoke pipe**
- **Metal chimney outlet**

### Cooking & smoking

- **Firewood stove** — outdoor stove fueled with firewood
- **Smoked cod**, **smoked salmon**, **smoked flesh** — smoker recipes with wood chips

### Other

- **Copper bee smoker** — calms beehives
- **Raw / fired furnace brick**, **silica dust**, **wood chips block**
- **Potion of Smoke** & **Potion of Carbon Monoxide**

## Requirements

| | |
|---|---|
| Minecraft | 26.1.2 |
| Loader | Fabric 0.19.2+ |
| Java | 25+ |
| Fabric API | Required |

## Building

```bash
./gradlew jar
```

Release JAR: `build/libs/firewood-<version>.jar`

Run the dev client:

```bash
./gradlew runClient
```

Smoke logic unit tests (no Minecraft):

```bash
./gradlew smokeTest
```

## License

[MIT](LICENSE)
