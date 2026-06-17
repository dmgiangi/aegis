# Changelog

## [0.1.4](https://github.com/dmgiangi/aegis/compare/v0.1.3...v0.1.4) (2026-04-20)


### Bug Fixes

* **ci:** build local images before validation ([432e33e](https://github.com/dmgiangi/aegis/commit/432e33ea0688acf593af7612121b53d1d57598dc))
* **ci:** run build validation only on pull requests ([b3c09b8](https://github.com/dmgiangi/aegis/commit/b3c09b84693fcc369b8a64977c75a19005543b1c))
* **ci:** skip validation for release-please pull requests ([723e0ed](https://github.com/dmgiangi/aegis/commit/723e0eda878e38c4d70555cf22a7d8ab2e5165e4))

## [0.1.3](https://github.com/dmgiangi/aegis/compare/v0.1.2...v0.1.3) (2026-04-19)


### Bug Fixes

* **release:** build local images before deploy ([184089f](https://github.com/dmgiangi/aegis/commit/184089f86f279b788e0caa0188df9975994c165a))

## [0.1.2](https://github.com/dmgiangi/aegis/compare/v0.1.1...v0.1.2) (2026-04-19)


### Bug Fixes

* **rules:** realign workflow rules with canonical policy ([3ea4229](https://github.com/dmgiangi/aegis/commit/3ea42298a37fc837fc86ef34453c69a2095dac6c))

## [0.1.1](https://github.com/dmgiangi/aegis/compare/v0.1.0...v0.1.1) (2026-04-19)


### Bug Fixes

* **release:** chain snapshot bump after publish ([f879081](https://github.com/dmgiangi/aegis/commit/f8790812c50d731d7df5d3278d00ea80fee4822e))
* **release:** export github token for maven deploy ([1dade91](https://github.com/dmgiangi/aegis/commit/1dade914ef800bc4416afdf93b2e109cdd55da09))

## 0.1.0 (2026-04-19)


### Features

* **config-server:** add first real service ([9befd07](https://github.com/dmgiangi/aegis/commit/9befd079417981ad03a99b86bed1df6886b075f0))
* **infrastructure:** bootstrap local compose stack ([1fef22f](https://github.com/dmgiangi/aegis/commit/1fef22f7fe78002077ee5c90b407eced2f33b38e))
* integrate release-please for automated changelog and semver ([1370031](https://github.com/dmgiangi/aegis/commit/1370031cd33c8a12b24ae425f736b882dcd926f3))
* **logging:** default to json outside development ([8fe74ad](https://github.com/dmgiangi/aegis/commit/8fe74ad5d84ede328245a7a17992cf5bc7c5a6a8))
* **observability:** add local telemetry stack ([c620fd1](https://github.com/dmgiangi/aegis/commit/c620fd1ef92d8a33f5b0c9a5f9d238937c974b89))
* **observational-domain:** bootstrap canonical model ([ea0c332](https://github.com/dmgiangi/aegis/commit/ea0c33214b7dfeec918b3688422ea2766597836f))
* **platform:** centralize local dev image builds ([51b285f](https://github.com/dmgiangi/aegis/commit/51b285f10e2cfc354ffefd63422425854ca5504c))
* **release:** publish platform and service artifacts ([dc9f04f](https://github.com/dmgiangi/aegis/commit/dc9f04f028616efad813b75532180f88365033c6))
* **workflow:** forbid mixed platform and service prs by default ([78b7260](https://github.com/dmgiangi/aegis/commit/78b7260d430ed6cf6d8f2deb33a0b697807f68d2))
* **workspace:** bootstrap platform and service reactors ([958e4d8](https://github.com/dmgiangi/aegis/commit/958e4d8af8d966ffdc3212a4b251d27139db3e3e))


### Bug Fixes

* **build:** ensure all OCI images are built before running E2E tests ([520cdc9](https://github.com/dmgiangi/aegis/commit/520cdc9b93ee8304ea38813745228a9d39c84578))
* **build:** ensure artifacts are installed for recursive test builds ([c5f3198](https://github.com/dmgiangi/aegis/commit/c5f3198c7706b4de7cc2e4c366e485605eafcdd1))
* **build:** harden jib packaging defaults ([8fbf401](https://github.com/dmgiangi/aegis/commit/8fbf401b3b01c50df4d56259fd0f76ae71ff11fa))
* **build:** skip OCI image generation for testing modules ([c613a18](https://github.com/dmgiangi/aegis/commit/c613a189435ee9832a8418cf04a67ad85c1a4eb0))
* **ci:** align workflow policy and source document ([96797e0](https://github.com/dmgiangi/aegis/commit/96797e0b33b66f3bf4a0f2988d4d93540fdb7b65))
* **ci:** allow package reads in build validation ([1e9a99d](https://github.com/dmgiangi/aegis/commit/1e9a99da143a253d644354d03c8bc32686d17608))
* **ci:** scope workflow doc alignment to policy files ([1e816c6](https://github.com/dmgiangi/aegis/commit/1e816c675cec6a587deb4b1457e7657db5fef988))
* **domain:** prevent internal representation exposure and fix compose paths ([85e5c96](https://github.com/dmgiangi/aegis/commit/85e5c96f15ba86d378415adf502f32426dad69ed))
* **release:** align release-please v4 with maven snapshot flow ([64276d7](https://github.com/dmgiangi/aegis/commit/64276d79d7758ad5b6d40c993f655ecc4b72b90c))
* **release:** consume published platform in services ([0fdc0e3](https://github.com/dmgiangi/aegis/commit/0fdc0e30aa1eefe91770456521f1ee847b9c147c))
* **release:** fix manifest names and opt into Node.js 24 for release-please ([2049548](https://github.com/dmgiangi/aegis/commit/204954803d79e20fb85084dfa5c8fb227c5fbca4))
* **release:** force initial version and use release token ([8adf5ca](https://github.com/dmgiangi/aegis/commit/8adf5cac6c0153987d726ed66ca977ee81b921bf))
* **release:** preserve revision and prepare next snapshot ([510371e](https://github.com/dmgiangi/aegis/commit/510371e797dc092a9c70d77d00e96aab2c985be1))
* **release:** restore leading dot to manifest filename ([e90c4c7](https://github.com/dmgiangi/aegis/commit/e90c4c73897fd353476ef4f61649b67ad6e98d3e))
* **testing:** use centralized local dev image flow ([8274804](https://github.com/dmgiangi/aegis/commit/8274804f5fdf06df5270d7c3083a1ef997564771))
