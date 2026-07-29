# TODO

- [ ] Add CustomNPCs and More Player Models compatibility after verified Fabric 26.2+ releases exist.
  - Confirm the published mod IDs and client APIs from the real JARs; do not ship guessed reflection or stub classes.
  - Implement replacement-entity owner mapping, per-part transforms/scaling, vanity armor, and model-part conceal/restore against those APIs.
  - Verify with `build`, `runGameTest`, and a `runClient` smoke test containing both real mod JARs.
  - Recheck [CustomNPCs-Unofficial](https://modrinth.com/mod/customnpcs-unofficial) and [MorePlayerModels](https://github.com/atleast4IQ/MorePlayerModels); neither provided a Fabric 26.2 artifact as of 2026-07-28.
