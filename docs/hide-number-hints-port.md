# Hide Number Hints

Fork-only patch on top of jasonwu1994/Gboard-patches.

- **Hook:** the after-stock chain of the shared `soft_key_bind` target
  (`GboardSoftKeyFamilyComposer`, order 200). Upstream keeps that target up to date
  for each Gboard version, so this patch has no version-specific target of its own.
- **Runtime:** `GboardHideNumberHintsRuntime` looks at the labels visible on the bound
  key. If they are one QWERTY top-row letter and its matching digit, it hides the digit.
  Actions and metadata are untouched, so long-press numbers still work.
- **Why not the old hook:** the first version patched `SoftKeyView.x` and read
  `SoftKeyDef.g` / `h` plus a fixed label view ID. In Gboard 18.8.3 `SoftKeyDef.g` is a
  list instead of an array, and the label view ID has moved.

## Updating from upstream

1. Merge `upstream/main`. Expect conflicts in the product catalog, its SHA-256, and the
   catalog contract test counts.
2. Set `version` in `gradle.properties`, `patches-bundle.json` and `patches-list.json` to
   `<upstream version>-number-hints.<n>`.
3. Run the **Gboard Hide Number Hints CI** workflow, then the release workflow.
