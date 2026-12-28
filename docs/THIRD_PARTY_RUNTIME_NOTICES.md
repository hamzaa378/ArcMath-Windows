# Bundled runtime and installer notices

ArcMath Studio is an independent application inspired by calculator workflows.
It is not produced, approved or certified by CASIO or the Java runtime vendors.
The application source tree and the third-party runtimes have separate origins.

## Linux bundled runtime

The release build uses Eclipse Temurin Java **17.0.21.1+2** (Linux x64),
obtained from the official Adoptium release. The app image is created with
jpackage/jlink; runtime legal notices are retained in its legal directory.

- Official release: https://github.com/adoptium/temurin17-binaries/releases/tag/jdk-17.0.21.1%2B2
- Corresponding vendor source archive: https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jdk-sources_17.0.21.1_2.tar.gz
- Published source archive SHA-256: 8f1f079f28e006318c4f79f0736dbc1300cb4a07f8b7e3ff4d8efc3ef914ea73
- Release source/build metadata: Adoptium jdk17u commit 41b754a57540; temurin-build commit 8d9fd6fa96e5066571a13823b07c2934e5958d8b.
- Vendor license overview: https://adoptium.net/what-we-do

## Windows bundled runtime

The release Windows x64 bundle contains BellSoft Liberica Java desktop JRE
**17.0.21.1+5-LTS**, with its vendor legal directory intact. No runtime files
were patched by ArcMath Studio. The official desktop JRE archive has
SHA-256 2854d14ba6df97750198a9dadaef2b2b3a7f7cc26a18b5d0116b38bf26050793.

- Official release: https://github.com/bell-sw/Liberica/releases/tag/17.0.21.1%2B5
- Corresponding vendor source archive: https://github.com/bell-sw/Liberica/releases/download/17.0.21.1%2B5/bellsoft-jdk17.0.21.1%2B5-src.tar.gz
- Published source archive SHA-256: f0d3809f763999ee2a3315326bd4193908a222e870c5c31cb4054da9613996b3
- Vendor full-source archive: https://github.com/bell-sw/Liberica/releases/download/17.0.21.1%2B5/bellsoft-jdk17.0.21.1%2B5-src-full.tar.gz
- Published full-source archive SHA-256: 31d966fb808f15833056e2e01f9c0178fce7c45a1f501eb852a82757f03971f2
- Vendor license information: https://download.bell-sw.com/documentation/liberica/license-jdk17-liberica.pdf

Both Java distributions use OpenJDK licensing including GPLv2 with the
Classpath Exception. Consult the actual notices shipped in each runtime.
The vendor source archive identities and published hashes above were
verified in their official release asset lists. The archive files themselves
are linked, not included a second time in the application ZIP. For public
redistribution of self-contained bundles, retain the runtime notices and
ensure the exact corresponding runtime source is made available as required
by the applicable licenses. The source-only and system-Java alternatives
do not redistribute a Java runtime.

## Windows NSIS setup engine

The Windows setup was built with NSIS 3.11 from Debian's official package.
See the included Debian NSIS copyright/license inventory and
https://nsis.sourceforge.io/License for installer engine notices.
The NSIS installation script itself is included in the ArcMath source tree.

This document records the build components; it is not a legal determination
of compliance or a new license grant for ArcMath Studio.
