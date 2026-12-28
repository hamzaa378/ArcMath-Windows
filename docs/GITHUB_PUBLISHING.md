# Publishing ArcMath using GitHub Desktop and File Explorer

This is an owner-only publishing checklist. No terminal commands are required. The prepared release retains the v4.26.23 software version, binaries and calculation engine; the source archive refreshes documentation and public screenshots.

## A. Update the existing source repository (do not create a new Git repository)

1. Download the consolidated publishing ZIP and right-click it in File Explorer → **Extract All**. Open the extracted **GitHub** folder and extract the inner `ArcMathStudio_4.26.23_GitHub_Source.zip` in the same way.
2. Open **GitHub Desktop** and select your existing **ArcMath-Windows** repository. Select the existing `main` branch. Click **Fetch origin**; if the app offers **Pull origin**, pull the latest remote changes first. Check the Changes list. If you have unrelated uncommitted changes, back them up before proceeding.
3. In GitHub Desktop choose **Repository → Show in Explorer**. Keep this existing folder open. Make a safety backup of your project folder outside the repo if needed.
4. In the extracted source, open the folder containing `README.md`, `VERSION`, `.github`, `desktop`, `docs`, and `scripts`. In Explorer, select **all those contents**, copy them, then paste into the existing local repository folder. Choose **Replace the files in the destination**. Do not copy the enclosing folder itself; do not delete the existing `.git` directory or replace it with a new one.
5. Return to GitHub Desktop → **Changes**. Review the changed files: documentation, screenshots and regenerated source checksum manifest are expected. Calculator source, tests, build scripts and original version should be unchanged in this refresh. If you see unrelated work, do not include it in this commit. Type **Finalize v4.26.23 release documentation and screenshots** in Summary, and click **Commit to main**.
6. Click **Push origin**. When finished, click **Repository → View on GitHub** to verify the README, new docs and screenshots are present. Preserve Git history. Do not commit the outer consolidated ZIP, installer files, generated JARs, local calculator data or raw audit logs.

## B. Verify the hosted build

Open the repository's **Actions** tab and click the newest **Desktop build and regression** run. Linux passed in the Dec 28 run; the Windows HF10 headless verification step failed. For that job, sign in to GitHub in your own browser, open the Windows job, expand **HF10 headless verification**, and use the log download option or copy/screenshot the full first failing exception and stack trace. Send it back for targeted diagnosis. Do not change test assertions merely to turn a red check green. The optional **Desktop installers** workflow can be run from its Actions page using **Run workflow** or will trigger from a v-prefixed tag. It is not automatically equivalent to testing on a Windows 10/11 laptop.

## C. Create the actual GitHub Release

The public Releases page was empty when inspected on December 28. A commit with a release-like title is not a GitHub Release.

1. While signed into your account, open [Releases](https://github.com/hamzaa378/ArcMath-Windows/releases), click **Draft a new release** (or **Create a new release**).
2. Under **Choose a tag**, enter `v4.26.23` and create the tag if it does not exist; target the latest intended `main` commit after the documentation refresh. If the tag already exists, verify its commit rather than silently replacing it. Use the title and copyable release body in the outer bundle's `RELEASE_NOTES_COPY_PASTE.md`.
3. Under Attach binaries, drag the **individual files** from the outer ZIP's Windows, Linux and Portable folders and `RELEASE_ASSETS_SHA256SUMS.txt`. Click the file chooser if drag/drop is unavailable. You may additionally attach the updated inner GitHub source ZIP, although GitHub generates its own source archives from the tag. Do not attach the outer consolidated ZIP unless you want the large all-in-one alternative. Do not put those binaries into the Git repository.
4. Before publishing, review the OS compatibility, checksum and third-party notices. Confirm every selected asset displays its full filename and completed upload. For the unsigned Windows installer, state that it is unsigned. The owner must decide whether to license the project and confirm redistribution rights. No license is silently selected here.
5. Because Windows CI is currently failing and consumer-device testing is incomplete, mark the release **pre-release** (or leave as a draft until the Windows failure is resolved). After the relevant tests pass, you may edit the release status. Click **Publish release** when you decide it is ready, then inspect the public release page and Assets list.

**Repository polish:** On the repository's Code page, use the gear beside About to add the description “Desktop calculator for Windows and Linux with five profiles, hardware-inspired workflows, graphing, and reproducible regression tests.” Suggested topics: `java`, `swing`, `calculator`, `scientific-calculator`, `desktop-app`, `windows`, `linux`. No new branch, terminal, paid service or developer tooling is necessary.
