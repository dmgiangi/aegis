# Changelog

## 1.0.0 (2026-04-19)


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
* **release:** preserve revision and prepare next snapshot ([510371e](https://github.com/dmgiangi/aegis/commit/510371e797dc092a9c70d77d00e96aab2c985be1))
* **release:** restore leading dot to manifest filename ([e90c4c7](https://github.com/dmgiangi/aegis/commit/e90c4c73897fd353476ef4f61649b67ad6e98d3e))
* **testing:** use centralized local dev image flow ([8274804](https://github.com/dmgiangi/aegis/commit/8274804f5fdf06df5270d7c3083a1ef997564771))


### Documentation

* add canonical software architecture contract ([fc47ef7](https://github.com/dmgiangi/aegis/commit/fc47ef7424db80ec747923bedd617b87b74c1b77))
* add Config Server, 6-step DoD, Grafana observability stack and Epic 0 ([25da006](https://github.com/dmgiangi/aegis/commit/25da00688eeec564bb194324dd497ea2681cf1ac))
* add explanatory comments to maven reactor and parents ([821df0c](https://github.com/dmgiangi/aegis/commit/821df0cfd6f61fbf75eba1d727b8da93544e82ee))
* **architecture:** consolidate Event-Driven topography and Tech Radar ([63a7ae7](https://github.com/dmgiangi/aegis/commit/63a7ae7f3da13c22141c0f4d98bcb5f4b2e3978d))
* **architecture:** separate current and target state ([fa9caa9](https://github.com/dmgiangi/aegis/commit/fa9caa9ce13689a4f239d965bb779e1fbaa854b9))
* finalize Aegis-SRE System Design and PRD ([b20fda7](https://github.com/dmgiangi/aegis/commit/b20fda771cc1bdb7097784ebad91f40b9132d224))
* **language:** define repository language policy ([61c554f](https://github.com/dmgiangi/aegis/commit/61c554f6baa79381d97e8123e20515a328de9308))
* **language:** translate canonical strategy documents ([5d48ddf](https://github.com/dmgiangi/aegis/commit/5d48ddf120e953a49e96613ffda34ffb11b37d8c))
* **methodology:** add development methodologies and QA rules ([8bae782](https://github.com/dmgiangi/aegis/commit/8bae782e1a5321bd1e6efa3b55b1767992322f4a))
* **observational:** promote domain document set ([eaef10a](https://github.com/dmgiangi/aegis/commit/eaef10a691841532e24f91e2551e7873aa89022b))
* **observational:** stabilize v1 document set ([3fac1a1](https://github.com/dmgiangi/aegis/commit/3fac1a1f995183c53c437eb8ba3284cb7d85478b))
* **observational:** tighten canonical review findings ([85f829d](https://github.com/dmgiangi/aegis/commit/85f829d6cc0615ec3312b27af6d7578f4dbb8d3e))
* promote observational domain to canonical architecture ([86c6e71](https://github.com/dmgiangi/aegis/commit/86c6e71f8cf634f6bf3f31f5e42b28c57ade7c71))
* record deferred metric-driven project scope ([98ef9b7](https://github.com/dmgiangi/aegis/commit/98ef9b723a7806784f00e3880ee70021484003ba))
* **release:** define versioning policy ([5d7e3c4](https://github.com/dmgiangi/aegis/commit/5d7e3c4f80ccfbc6fa6a60121b10f7cb078b15fc))
* reorganize analytical assets and optimize agent context ([a2225a3](https://github.com/dmgiangi/aegis/commit/a2225a3b6031c5d4c741f5fa30cd41032eb34592))
* **repo:** align canonical repo-state docs ([1d8b0ca](https://github.com/dmgiangi/aegis/commit/1d8b0cad8481d69aa1da94d14f3d834e7e45d8dd))
* **research:** add collaborative deep research wrapper ([f360172](https://github.com/dmgiangi/aegis/commit/f3601723fd9c922837ee937f53e0ce321de42d6c))
* **research:** add observational-domain research artifacts ([cc1cd52](https://github.com/dmgiangi/aegis/commit/cc1cd52c28733d44ac03db8580102105df9177f5))
* restructure Tech Stack document layout ([0729db5](https://github.com/dmgiangi/aegis/commit/0729db575a59ac6758839d2e15f13280f62a3057))
* **rules:** add working memory guidance ([7e88cd4](https://github.com/dmgiangi/aegis/commit/7e88cd4b4123f184a683a98ab0333994fa9889de))
* **rules:** retire legacy agents governance ([b69a2be](https://github.com/dmgiangi/aegis/commit/b69a2be3574c43ff1cdff2a77a7233dfaff5fd3b))
* **rules:** tighten markdown congruency ([fc0d2af](https://github.com/dmgiangi/aegis/commit/fc0d2af3e42437573bc81d09a44d516b33fd3ca4))
* **structure:** refactor documentation ownership ([b29baa9](https://github.com/dmgiangi/aegis/commit/b29baa9fd0b2924938c2ff4e2b03d5c40d0d45f3))
* transition to validated branch development model ([fc8a3f7](https://github.com/dmgiangi/aegis/commit/fc8a3f76eb7ed5e45881c29f7e8d0ea7d8328849))
* **workflow:** align release policy with issue workflow ([65a78b4](https://github.com/dmgiangi/aegis/commit/65a78b4e30e5eb4e3a262da905dbc4e2ab2d3848))
* **workflow:** enforce repository language policy ([0aa12cd](https://github.com/dmgiangi/aegis/commit/0aa12cd0ec045078a860f32279d0189012752577))
* **workflow:** refine issue interpretation and doc minimalism ([57b21d8](https://github.com/dmgiangi/aegis/commit/57b21d839ad8588953fb0b195ba44bc7c62ed0b4))
* **workflow:** require canonical doc review in prs ([11f464e](https://github.com/dmgiangi/aegis/commit/11f464eb2c3126637ca9f9ad6044b2bbc7dc0c7b))
