 ## Project Overview
  This is a Forge companion mod for the Kimetsu no Yaiba mod that enables custom entity models for specific characters while preserving the
  original models for others. The mod overrides Geckolib renderers to use character-specific geometry files instead of the shared
  `geometry.biped`.

  ## Architecture
  - **Target**: Kimetsu no Yaiba mod entities using Geckolib rendering system
  - **Goal**: Replace shared `geometry.biped` with entity-specific models (e.g., `geometry.kanroji`)
  - **Approach**: Override `getGeoModelResource()` method in entity renderers via mixins or direct renderer replacement

  ## Key Components
  - **Renderer Overrides**: Custom renderers that extend or replace original Geckolib entity renderers
  - **Model Resources**: Entity-specific `.geo.json` files in `assets/kimetsunoyaiba/geo/`
  - **Mixin Integration**: Mixins to inject custom model resource methods into existing entity renderers

  ## Development Commands
  - Build: `./gradlew build`
  - Run client: `./gradlew runClient`
  - Generate sources: `./gradlew genEclipseRuns` or `./gradlew genIntellijRuns`

  ## Dependencies
  - Minecraft Forge 1.20.1
  - Geckolib 4.4.4+
  - Kimetsu no Yaiba mod (runtime dependency)

  ## Target Entities
  Primary focus on humanoid entities that currently use `geometry.biped`:
  - `kimetsunoyaiba:kanroji`
  - `kimetsunoyaiba:uzui`
  - `kimetsunoyaiba:tomioka`
  - `kimetsunoyaiba:rengoku`
  - And other hashira characters

  ## File Structure
  - Renderer overrides: `src/main/java/com/kimetsunoyaibamodels/renderer/`
  - Custom geometry files: `src/main/resources/assets/kimetsunoyaiba/geo/`
  - Mixin configurations: `src/main/resources/kimetsunoyaibamodels.mixins.json`

  ## Implementation Notes
  - Each entity should have its own geometry file (e.g., `kanroji.geo.json`)
  - Preserve original texture system - only override model geometry
  - Ensure compatibility with original mod's animation system
  - Test that non-overridden entities still use original `geometry.biped`