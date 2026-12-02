# TagPlus HD (Fabric 1.21.11)

High-resolution, realistic HD **TagPlus** mod updated for **Minecraft 1.21.11** and **Fabric Loader >=0.18.4** (compatible with 0.18.4 and 0.19.x+).

## What's Updated for 1.21.11
- **Build & Metadata**: Targets `minecraft_version=1.21.11`, `yarn_mappings=1.21.11+build.1`, `fabric_version=0.140.0+1.21.11`, `fabric-loom 1.14-SNAPSHOT`, and `"fabricloader": ">=0.18.4"`.
- **KeyBinding API Fix**: Uses `KeyBinding.Category.create(...)` in `TagPlusClient.onInitializeClient()` to eliminate the `NoSuchMethodError` crash on 1.21.9–1.21.11.
- **1.21.11 Render Queue**: Updated `EntityRendererMixin`, `NametagHudRenderer`, `ShoulderPetFeatureRenderer`, and `ArmorCrackFeatureRenderer` to use `OrderedRenderCommandQueue` and `CameraRenderState`.
- **Model & GUI Fixes**: Switched `ModelTransform.pivot(...)` to `ModelTransform.origin(...)` and removed the duplicate `renderBackground()` call in `TagPlusScreen`.
- **GitHub Actions Included**: `.github/workflows/build.yml` is pre-configured to compile `tagplus-2.0.0-1.21.11-HD.jar` automatically on push or manual workflow dispatch.
